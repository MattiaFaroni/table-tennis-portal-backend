package com.tabletennis.portal.match.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.elo.service.EloComputationResult;
import com.tabletennis.portal.elo.service.EloRatingChangeCalc;
import com.tabletennis.portal.elo.service.EloService;
import com.tabletennis.portal.match.dto.CancelMatchResponse;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.match.repository.MatchRepository;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchAdminService {

	private final MatchRepository matchRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;
	private final UserRepository userRepository;
	private final EloService eloService;

	/**
	 * Cancels a match based on the given match ID and updates the Elo ratings of all affected users.
	 * @param matchId The unique identifier of the match to be cancelled.
	 * @return A {@code CancelMatchResponse} containing details of the cancelled match.
	 * @throws ResourceNotFoundException If the match with the specified ID does not exist.
	 * @throws BadRequestException If the match is already cancelled.
	 */
	@Transactional
	@PreAuthorize("hasRole('ADMIN')")
	public CancelMatchResponse cancelMatch(Long matchId) {
		Match match = matchRepository
				.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));

		if (match.getStatus() == MatchStatus.CANCELLED) {
			throw new BadRequestException("Match is already cancelled");
		}

		Set<Long> userIds =
				match.getParticipants().stream().map(p -> p.getUser().getId()).collect(Collectors.toSet());

		List<Match> matchesToRecalculate = matchRepository.findMatchesAfter(
				MatchStatus.COMPLETED, match.getType(), match.getPlayedAt(), match.getId());

		userIds.addAll(matchesToRecalculate.stream()
				.flatMap(m -> m.getParticipants().stream())
				.map(p -> p.getUser().getId())
				.collect(Collectors.toSet()));

		Map<Long, User> usersById = userRepository.findAllById(userIds).stream()
				.collect(Collectors.toMap(User::getId, Function.identity()));

		Map<Long, Integer> currentElos = new HashMap<>();

		for (Long userId : userIds) {
			List<MatchRatingChange> previousChanges = matchRatingChangeRepository.findLastBefore(
					userId, match.getType(), MatchStatus.COMPLETED, match.getPlayedAt(), match.getId());

			MatchRatingChange previousChange = previousChanges.isEmpty() ? null : previousChanges.getFirst();

			int startingElo = previousChange == null ? 1000 : previousChange.getRatingAfter();

			currentElos.put(userId, startingElo);
		}

		matchRatingChangeRepository.deleteByMatchId(match.getId());

		for (Match subsequentMatch : matchesToRecalculate) {
			recalculateEloForMatch(subsequentMatch, currentElos, usersById);
		}

		for (Map.Entry<Long, Integer> entry : currentElos.entrySet()) {
			User user = usersById.get(entry.getKey());

			if (match.getType() == MatchType.SINGLE) {
				user.setSingleElo(entry.getValue());
			} else {
				user.setDoubleElo(entry.getValue());
			}
		}

		userRepository.saveAll(usersById.values());

		match.setStatus(MatchStatus.CANCELLED);

		return new CancelMatchResponse(match.getId(), match.getStatus(), true);
	}

	/**
	 * Recalculates and updates the Elo ratings of all users involved in a given match, and stores the corresponding rating changes in the database.
	 * @param match The match for which Elo scores need to be recalculated.
	 * @param currentElos A mapping of user IDs to their current Elo ratings.
	 * @param usersById A mapping of user IDs to user entities.
	 */
	private void recalculateEloForMatch(Match match, Map<Long, Integer> currentElos, Map<Long, User> usersById) {
		matchRatingChangeRepository.deleteByMatchId(match.getId());

		EloComputationResult computationResult = eloService.computeAndApplyElo(
				match,
				match.getEloConfig(),
				user -> currentElos.getOrDefault(user.getId(), 1000),
				(user, newElo) -> currentElos.put(user.getId(), newElo));

		List<MatchRatingChange> changes = new ArrayList<>();

		for (EloRatingChangeCalc calc : computationResult.changes()) {
			changes.add(MatchRatingChange.builder()
					.match(match)
					.user(usersById.get(calc.user().getId()))
					.matchType(match.getType())
					.ratingBefore(calc.ratingBefore())
					.ratingAfter(calc.ratingAfter())
					.ratingDelta(calc.ratingDelta())
					.winner(calc.winner())
					.build());
		}

		matchRatingChangeRepository.saveAll(changes);
	}
}
