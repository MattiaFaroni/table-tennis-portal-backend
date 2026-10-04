package com.tabletennis.portal.match.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.dto.MatchDetailResponse;
import com.tabletennis.portal.match.dto.MatchListItemResponse;
import com.tabletennis.portal.match.dto.MatchParticipantResponse;
import com.tabletennis.portal.match.dto.MatchRatingChangeResponse;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchParticipant;
import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRepository;
import java.util.Comparator;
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
public class MatchQueryService {

	private final MatchRepository matchRepository;

	/**
	 * Retrieves match details for a specific match by its ID.
	 * @param matchId the unique identifier of the match
	 * @return a {@code MatchDetailResponse} object containing detailed information about the match
	 * @throws ResourceNotFoundException if no match is found with the given {@code matchId}
	 */
	@Transactional(readOnly = true)
	public MatchDetailResponse getMatchById(Long matchId) {
		Match match = matchRepository
				.findById(matchId)
				.orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));

		List<MatchParticipantResponse> participants = match.getParticipants().stream()
				.sorted(Comparator.comparing(MatchParticipant::getTeamSide)
						.thenComparing(MatchParticipant::getTeamPosition))
				.map(participant -> new MatchParticipantResponse(
						participant.getUser().getId(),
						participant.getUser().getUsername(),
						participant.getTeamSide(),
						participant.getTeamPosition()))
				.toList();

		List<MatchRatingChangeResponse> ratingChanges = match.getRatingChanges().stream()
				.sorted(Comparator.comparing(change -> change.getUser().getUsername()))
				.map(change -> new MatchRatingChangeResponse(
						change.getUser().getId(),
						change.getUser().getUsername(),
						change.getRatingBefore(),
						change.getRatingAfter(),
						change.getRatingDelta(),
						change.isWinner()))
				.toList();

		return new MatchDetailResponse(
				match.getId(),
				match.getType(),
				match.getStatus(),
				match.getWinner(),
				match.getPlayedAt(),
				match.getNotes(),
				match.getEloConfig().getSingleKFactor(),
				match.getEloConfig().getDoubleKFactor(),
				match.getTeamAScore(),
				match.getTeamBScore(),
				participants,
				ratingChanges);
	}

	/**
	 * Retrieves a paginated list of matches based on provided filtering criteria.
	 * @param userId the unique identifier of the user participating in the match; may be null to fetch all users
	 * @param opponentId the unique identifier of the opponent in the match; may be null to fetch all opponents
	 * @param type the type of the match, such as single or double; may be null to include all match types
	 * @param winner a boolean indicating if filtering should include matches where the user was the winner; may be null to include matches regardless of result
	 * @param page the zero-based page index for pagination; if null, defaults to 0
	 * @param size the page size for pagination; if null, defaults to 20
	 * @return a {@code Page} of {@code MatchListItemResponse} objects containing summaries of matches
	 * @throws BadRequestException if winner filtering is applied (non-null) without specifying a userId
	 */
	@Transactional(readOnly = true)
	public Page<MatchListItemResponse> listMatches(
			Long userId, Long opponentId, MatchType type, Boolean winner, Integer page, Integer size) {
		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		if (winner != null && userId == null) {
			throw new BadRequestException("A player must be selected when filtering by result");
		}

		Sort sort = Sort.by(Sort.Order.desc("playedAt"), Sort.Order.desc("id"));

		Pageable pageable = PageRequest.of(safePage, safeSize, sort);

		Page<Match> matches =
				matchRepository.findAllActiveMatches(userId, opponentId, type, winner, MatchStatus.CANCELLED, pageable);

		return matches.map(this::toMatchListItemResponse);
	}

	/**
	 * Converts a {@code Match} entity into a {@code MatchListItemResponse} DTO.
	 * @param match the {@code Match} entity to be converted, containing details of a match, its participants, and rating changes
	 * @return a {@code MatchListItemResponse} object that represents a summarized view of the match
	 */
	private MatchListItemResponse toMatchListItemResponse(Match match) {
		List<MatchParticipantResponse> participants = match.getParticipants().stream()
				.map(p -> new MatchParticipantResponse(
						p.getUser().getId(), p.getUser().getUsername(), p.getTeamSide(), p.getTeamPosition()))
				.toList();

		List<MatchRatingChangeResponse> ratingChanges = match.getRatingChanges().stream()
				.map(rc -> new MatchRatingChangeResponse(
						rc.getUser().getId(),
						rc.getUser().getUsername(),
						rc.getRatingBefore(),
						rc.getRatingAfter(),
						rc.getRatingDelta(),
						rc.isWinner()))
				.toList();

		return new MatchListItemResponse(
				match.getId(),
				match.getType(),
				match.getWinner(),
				match.getPlayedAt(),
				match.getTeamAScore(),
				match.getTeamBScore(),
				participants,
				ratingChanges);
	}

	/**
	 * Normalizes the page parameter by ensuring it is non-negative and providing a default value if null.
	 * @param page the page parameter to normalize; can be null or a non-negative integer
	 * @return the normalized page value; defaults to 0 if the input is null
	 * @throws BadRequestException if the page is negative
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
	 * Normalizes the size parameter by ensuring it falls within the valid range and providing a default value if null.
	 * @param size the size parameter to normalize; can be null or an integer within the range of 1 to 100
	 * @return the normalized size value; defaults to 20 if the input is null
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
