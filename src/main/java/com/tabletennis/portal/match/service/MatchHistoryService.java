package com.tabletennis.portal.match.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.dto.MatchParticipantResponse;
import com.tabletennis.portal.match.dto.MatchSummaryResponse;
import com.tabletennis.portal.match.dto.MyMatchesResponse;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchParticipant;
import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.match.repository.MatchRepository;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchHistoryService {

	private final MatchRepository matchRepository;
	private final UserRepository userRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;

	/**
	 * Retrieves a paginated list of matches associated with a specific user, filtered by match type and winner status, if provided.
	 * @param username the username of the user whose matches are being retrieved
	 * @param type the type of matches to filter by; can be null to include all types
	 * @param winner a flag indicating whether to filter matches based on whether the user won; can be null to include all matches
	 * @param page the page number for pagination; can be null, defaults to 0
	 * @param size the number of matches per page; can be null, defaults to 20
	 * @return a {@code MyMatchesResponse} containing a paginated list of matches, along with metadata about the pagination
	 * @throws ResourceNotFoundException if the user with the specified username is not found
	 * @throws BadRequestException if the provided page or size is invalid
	 */
	@Transactional(readOnly = true)
	public MyMatchesResponse getMyMatches(String username, MatchType type, Boolean winner, Integer page, Integer size) {
		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		Sort sort = Sort.by(Sort.Order.desc("playedAt"), Sort.Order.desc("id"));

		Pageable pageable = PageRequest.of(safePage, safeSize, sort);

		Page<Match> matchesPage = matchRepository.findMyMatches(user, type, winner, pageable);

		Page<MatchSummaryResponse> mappedPage = matchesPage.map(match -> toMatchSummaryResponse(match, user.getId()));

		return new MyMatchesResponse(
				mappedPage.getContent(),
				mappedPage.getNumber(),
				mappedPage.getSize(),
				mappedPage.getTotalElements(),
				mappedPage.getTotalPages(),
				mappedPage.isFirst(),
				mappedPage.isLast());
	}

	/**
	 * Converts a {@link Match} entity and a user ID to a {@link MatchSummaryResponse} object.
	 * @param match the match entity containing details of the game and its participants
	 * @param userId the ID of the user for whom the match summary is being generated
	 * @return a {@link MatchSummaryResponse} object containing the summary of the match
	 * @throws IllegalStateException if the user is not a participant in the match or if no rating change information is available for the specified user in the given match
	 */
	private MatchSummaryResponse toMatchSummaryResponse(Match match, Long userId) {
		List<MatchParticipantResponse> participants = match.getParticipants().stream()
				.map(participant -> new MatchParticipantResponse(
						participant.getUser().getId(),
						participant.getUser().getUsername(),
						participant.getTeamSide(),
						participant.getTeamPosition()))
				.toList();

		TeamSide currentUserTeam = match.getParticipants().stream()
				.filter(participant -> participant.getUser().getId().equals(userId))
				.map(MatchParticipant::getTeamSide)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("User is not a participant of the match"));

		boolean currentUserWon = currentUserTeam == match.getWinner();

		MatchRatingChange ratingChange = matchRatingChangeRepository
				.findByMatchIdAndUserId(match.getId(), userId)
				.orElseThrow(() -> new IllegalStateException("Rating change not found for match " + match.getId()));

		return new MatchSummaryResponse(
				match.getId(),
				match.getType(),
				match.getPlayedAt(),
				match.getWinner(),
				currentUserWon,
				match.getEloConfig().getSingleKFactor(),
				match.getEloConfig().getDoubleKFactor(),
				match.getTeamAScore(),
				match.getTeamBScore(),
				participants,
				ratingChange.getRatingBefore(),
				ratingChange.getRatingAfter(),
				ratingChange.getRatingDelta());
	}

	/**
	 * Normalizes the input page number to ensure it is within a valid range.
	 * @param page the page number provided by the user; can be null
	 * @return the normalized page number, which will be 0 if the input is null
	 * @throws BadRequestException if the page number is negative
	 */
	private int normalizePage(Integer page) {
		if (page == null) {
			return 0;
		}
		if (page < 0) {
			throw new BadRequestException("Page must be greater than or equal to 0");
		}
		return page;
	}

	/**
	 * Normalizes the input size to ensure it is within a valid range.
	 * @param size the size provided by the user; can be null
	 * @return the normalized size, which will be 20 if the input is null
	 * @throws BadRequestException if the size is less than 1 or greater than 100
	 */
	private int normalizeSize(Integer size) {
		if (size == null) {
			return 20;
		}
		if (size < 1 || size > 100) {
			throw new BadRequestException("Size must be between 1 and 100");
		}
		return size;
	}
}
