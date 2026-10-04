package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRepository;
import com.tabletennis.portal.user.dto.HeadToHeadResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserHeadToHeadService {

	private final UserRepository userRepository;
	private final MatchRepository matchRepository;

	/**
	 * Retrieves the head-to-head statistics between two users, including match counts, wins, and recent matches.
	 * @param userId the unique identifier of the first user
	 * @param opponentId the unique identifier of the opponent user
	 * @return a {@code HeadToHeadResponse} object containing details about the head-to-head statistics for the two users
	 * @throws BadRequestException if the user and opponent IDs are the same
	 * @throws ResourceNotFoundException if either userId or opponentId does not correspond to an existing user
	 */
	@Transactional(readOnly = true)
	public HeadToHeadResponse getHeadToHead(Long userId, Long opponentId) {
		if (userId.equals(opponentId)) {
			throw new BadRequestException("User and opponent must be different");
		}

		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		User opponent = userRepository
				.findById(opponentId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + opponentId));

		long totalMatches = matchRepository.countHeadToHeadMatches(userId, opponentId);
		long playerWins = matchRepository.countHeadToHeadWins(userId, opponentId);
		long opponentWins = totalMatches - playerWins;

		long singleMatches = matchRepository.countHeadToHeadMatchesByType(userId, opponentId, MatchType.SINGLE);
		long doubleMatches = matchRepository.countHeadToHeadMatchesByType(userId, opponentId, MatchType.DOUBLE);

		long singlePlayerWins = matchRepository.countHeadToHeadWinsByType(userId, opponentId, MatchType.SINGLE);
		long doublePlayerWins = matchRepository.countHeadToHeadWinsByType(userId, opponentId, MatchType.DOUBLE);

		long singleOpponentWins = singleMatches - singlePlayerWins;
		long doubleOpponentWins = doubleMatches - doublePlayerWins;

		List<HeadToHeadResponse.HeadToHeadMatchSummary> recentMatches =
				matchRepository
						.findRecentHeadToHeadMatches(userId, opponentId, PageRequest.of(0, 5))
						.getContent()
						.stream()
						.map(match -> new HeadToHeadResponse.HeadToHeadMatchSummary(
								match.getId(),
								match.getType(),
								match.getPlayedAt(),
								match.getWinner(),
								didUserWin(match, userId)))
						.toList();

		return new HeadToHeadResponse(
				new HeadToHeadResponse.PlayerSummary(user.getId(), user.getUsername(), user.getAvatar()),
				new HeadToHeadResponse.PlayerSummary(opponent.getId(), opponent.getUsername(), opponent.getAvatar()),
				totalMatches,
				playerWins,
				opponentWins,
				singleMatches,
				doubleMatches,
				singlePlayerWins,
				singleOpponentWins,
				doublePlayerWins,
				doubleOpponentWins,
				recentMatches);
	}

	/**
	 * Determines if the specified user won the match.
	 * @param match the match object containing details about the game and participants
	 * @param userId the unique identifier of the user whose win status needs to be verified
	 * @return {@code true} if the user was on the winning team; {@code false} otherwise
	 * @throws IllegalStateException if the user is not a participant of the match
	 */
	private boolean didUserWin(Match match, Long userId) {
		return match.getParticipants().stream()
				.filter(participant -> participant.getUser().getId().equals(userId))
				.findFirst()
				.map(participant -> participant.getTeamSide() == match.getWinner())
				.orElseThrow(() -> new IllegalStateException("User is not a participant of the match"));
	}
}
