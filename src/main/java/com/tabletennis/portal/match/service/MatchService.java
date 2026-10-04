package com.tabletennis.portal.match.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.elo.entity.EloConfig;
import com.tabletennis.portal.elo.repository.EloConfigRepository;
import com.tabletennis.portal.elo.service.EloComputationResult;
import com.tabletennis.portal.elo.service.EloRatingChangeCalc;
import com.tabletennis.portal.elo.service.EloService;
import com.tabletennis.portal.match.dto.CreateMatchRequest;
import com.tabletennis.portal.match.dto.MatchParticipantRequest;
import com.tabletennis.portal.match.dto.MatchParticipantResponse;
import com.tabletennis.portal.match.dto.MatchResponse;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchParticipant;
import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import com.tabletennis.portal.match.repository.MatchRepository;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MatchService {

	private final MatchRepository matchRepository;
	private final UserRepository userRepository;
	private final EloService eloService;
	private final EloConfigRepository eloConfigRepository;

	/**
	 * Creates a new match record based on the provided request.
	 * @param request the data required to create a new match
	 * @return the response object containing information about the created match
	 * @throws ResourceNotFoundException if the Elo configuration or any user specified in the participant list is not found
	 */
	@Transactional
	@PreAuthorize("hasRole('ADMIN')")
	public MatchResponse createMatch(CreateMatchRequest request) {
		validateMatchRequest(request);

		EloConfig eloConfig = eloConfigRepository
				.findFirstByOrderByUpdatedAtDesc()
				.orElseThrow(() -> new ResourceNotFoundException("Elo configuration not found"));

		Match match = Match.builder()
				.type(request.type())
				.status(request.status())
				.winner(request.winner())
				.playedAt(request.playedAt())
				.notes(request.notes())
				.teamAScore(request.teamAScore())
				.teamBScore(request.teamBScore())
				.eloConfig(eloConfig)
				.build();

		for (MatchParticipantRequest participantRequest : request.participants()) {
			User user = userRepository
					.findById(participantRequest.userId())
					.orElseThrow(() ->
							new ResourceNotFoundException("User not found with id: " + participantRequest.userId()));

			MatchParticipant participant = MatchParticipant.builder()
					.user(user)
					.teamSide(participantRequest.teamSide())
					.teamPosition(participantRequest.teamPosition())
					.build();

			match.addParticipant(participant);
		}

		EloComputationResult computationResult = eloService.applyEloChanges(match, eloConfig);

		for (EloRatingChangeCalc change : computationResult.changes()) {
			MatchRatingChange ratingChange = MatchRatingChange.builder()
					.user(change.user())
					.matchType(match.getType())
					.ratingBefore(change.ratingBefore())
					.ratingAfter(change.ratingAfter())
					.ratingDelta(change.ratingDelta())
					.winner(change.winner())
					.build();

			match.addRatingChange(ratingChange);
		}

		Match savedMatch = matchRepository.save(match);
		return toResponse(savedMatch);
	}

	/**
	 * Validates the input match request to ensure it adheres to required business rules.
	 * @param request the match request object to validate, containing information about match status, participants, type, winner, and scores
	 * @throws BadRequestException if the match status is not completed
	 */
	private void validateMatchRequest(CreateMatchRequest request) {
		if (request.status() != MatchStatus.COMPLETED) {
			throw new BadRequestException("Only completed matches can be created at this stage");
		}

		validateUniqueUsers(request.participants());
		validateTeamStructure(request.type(), request.participants());
		validateWinnerConsistency(request.participants(), request.winner());
		validateScores(request);
	}

	/**
	 * Validates that all users in the provided list of match participants are unique.
	 * @param participants the list of match participants to be validated
	 * @throws BadRequestException if a user appears more than once in the list
	 */
	private void validateUniqueUsers(List<MatchParticipantRequest> participants) {
		Set<Long> userIds = new HashSet<>();

		for (MatchParticipantRequest participant : participants) {
			if (!userIds.add(participant.userId())) {
				throw new BadRequestException("A user cannot appear more than once in the same match");
			}
		}
	}

	/**
	 * Validates the team structure for a match based on the match type and the list of participants.
	 * @param type The type of the match that determines the required team structure.
	 * @param participants The list of match participants, each containing information about their team assignment.
	 * @throws BadRequestException If the team structure does not meet the expected requirements for the given match type.
	 */
	private void validateTeamStructure(MatchType type, List<MatchParticipantRequest> participants) {
		long teamACount = participants.stream()
				.filter(participant -> participant.teamSide() == TeamSide.TEAM_A)
				.count();

		long teamBCount = participants.stream()
				.filter(participant -> participant.teamSide() == TeamSide.TEAM_B)
				.count();

		if (type == MatchType.SINGLE) {
			if (participants.size() != 2 || teamACount != 1 || teamBCount != 1) {
				throw new BadRequestException(
						"Single match must have exactly 1 player in TEAM_A and 1 player in TEAM_B");
			}
		}

		if (type == MatchType.DOUBLE) {
			if (participants.size() != 4 || teamACount != 2 || teamBCount != 2) {
				throw new BadRequestException(
						"Double match must have exactly 2 players in TEAM_A and 2 players in TEAM_B");
			}
		}

		validateTeamPositions(participants);
	}

	/**
	 * Validates the team positions for both sides of the participants in the match.
	 * @param participants a list of {@code MatchParticipantRequest} objects representing the participants in the match whose team positions need to be validated.
	 */
	private void validateTeamPositions(List<MatchParticipantRequest> participants) {
		validateTeamPositionsForSide(participants, TeamSide.TEAM_A);
		validateTeamPositionsForSide(participants, TeamSide.TEAM_B);
	}

	/**
	 * Validates that the team positions for a given side are sequential starting from 1.
	 * @param participants the list of match participant requests containing team details and positions
	 * @param teamSide the specific side whose team positions need validation
	 */
	private void validateTeamPositionsForSide(List<MatchParticipantRequest> participants, TeamSide teamSide) {
		List<Integer> positions = participants.stream()
				.filter(participant -> participant.teamSide() == teamSide)
				.map(MatchParticipantRequest::teamPosition)
				.sorted()
				.toList();

		for (int i = 0; i < positions.size(); i++) {
			int expected = i + 1;
			if (!positions.get(i).equals(expected)) {
				throw new BadRequestException("Team positions for " + teamSide + " must be sequential starting from 1");
			}
		}
	}

	/**
	 * Validates that the provided winner exists among the list of match participants.
	 * @param participants The list of participants in the match. Each participant includes details such as the team side.
	 * @param winner The team side declared as the winner of the match.
	 */
	private void validateWinnerConsistency(List<MatchParticipantRequest> participants, TeamSide winner) {
		boolean winnerExists = participants.stream().anyMatch(participant -> participant.teamSide() == winner);

		if (!winnerExists) {
			throw new BadRequestException("Winner team must exist among participants");
		}
	}

	/**
	 * Validates the scores provided in the given match request.
	 * @param request the match request containing the scores for both teams and the declared winner of the match.
	 * @throws BadRequestException if the scores are invalid or inconsistent with the declared winner.
	 */
	private void validateScores(CreateMatchRequest request) {
		int teamAScore = request.teamAScore();
		int teamBScore = request.teamBScore();

		if (teamAScore == teamBScore) {
			throw new BadRequestException("Scores cannot be equal");
		}

		int maxScore = Math.max(teamAScore, teamBScore);
		int minScore = Math.min(teamAScore, teamBScore);
		int diff = maxScore - minScore;

		if (maxScore < 11) {
			throw new BadRequestException("Winning score must be at least 11");
		}

		if (diff < 2) {
			throw new BadRequestException("A match must be won by at least 2 points");
		}

		if (request.winner() == TeamSide.TEAM_A && teamAScore <= teamBScore) {
			throw new BadRequestException("Winner TEAM_A is inconsistent with scores");
		}

		if (request.winner() == TeamSide.TEAM_B && teamBScore <= teamAScore) {
			throw new BadRequestException("Winner TEAM_B is inconsistent with scores");
		}
	}

	/**
	 * Converts a Match object into a MatchResponse object.
	 * @param match the Match object to be converted
	 * @return a MatchResponse object containing the data from the provided Match
	 */
	private MatchResponse toResponse(Match match) {
		List<MatchParticipantResponse> participants = match.getParticipants().stream()
				.map(participant -> new MatchParticipantResponse(
						participant.getUser().getId(),
						participant.getUser().getUsername(),
						participant.getTeamSide(),
						participant.getTeamPosition()))
				.toList();

		return new MatchResponse(
				match.getId(),
				match.getType(),
				match.getStatus(),
				match.getWinner(),
				match.getPlayedAt(),
				match.getNotes(),
				match.getTeamAScore(),
				match.getTeamBScore(),
				participants);
	}
}
