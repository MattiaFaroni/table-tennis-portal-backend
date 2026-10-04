package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.user.dto.RatingHistoryEntryResponse;
import com.tabletennis.portal.user.dto.RatingHistoryResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserRatingHistoryService {

	private final UserRepository userRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;

	/**
	 * Retrieves the rating history for the currently authenticated user based on the specified match type and pagination details.
	 * @param username the username of the user whose rating history is to be fetched
	 * @param type the type of match for which the rating history is retrieved
	 * @param page the page number to fetch, starting from 0
	 * @param size the number of records to include per page
	 * @return a RatingHistoryResponse containing the user's rating history entries and pagination details
	 * @throws ResourceNotFoundException if a user with the specified username does not exist
	 */
	@Transactional(readOnly = true)
	public RatingHistoryResponse getMyRatingHistory(String username, MatchType type, Integer page, Integer size) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		return getRatingHistory(user, type, page, size);
	}

	/**
	 * Retrieves the rating history for a specific user based on their user ID, the specified match type, and pagination details.
	 * @param userId the ID of the user whose rating history is to be retrieved
	 * @param type the type of match for which the rating history is retrieved
	 * @param page the page number to fetch, starting from 0
	 * @param size the number of records to include per page
	 * @return a RatingHistoryResponse containing the user's rating history entries and pagination details
	 * @throws ResourceNotFoundException if a user with the specified ID does not exist
	 */
	@Transactional(readOnly = true)
	public RatingHistoryResponse getUserRatingHistory(Long userId, MatchType type, Integer page, Integer size) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		return getRatingHistory(user, type, page, size);
	}

	/**
	 * Retrieves the rating history for the specified user based on the given match type and pagination details.
	 * @param user the user whose rating history is to be fetched
	 * @param type the type of match for which the rating history is retrieved
	 * @param page the page number to fetch, starting from 0; can be null to default to the first page
	 * @param size the number of records to include per page; can be null to use a default value
	 * @return a RatingHistoryResponse containing the user's rating history entries and pagination details
	 * @throws BadRequestException if the page is negative or the size is not within the valid range (1 to 100)
	 */
	private RatingHistoryResponse getRatingHistory(User user, MatchType type, Integer page, Integer size) {
		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		Pageable pageable = PageRequest.of(safePage, safeSize);

		Page<MatchRatingChange> changesPage = matchRatingChangeRepository.findRatingHistoryByUser(user, type, pageable);

		Page<RatingHistoryEntryResponse> mappedPage = changesPage.map(change -> new RatingHistoryEntryResponse(
				change.getMatch().getId(),
				change.getMatchType(),
				change.getMatch().getPlayedAt(),
				change.getRatingBefore(),
				change.getRatingAfter(),
				change.getRatingDelta(),
				change.isWinner()));

		return new RatingHistoryResponse(
				mappedPage.getContent(),
				mappedPage.getNumber(),
				mappedPage.getSize(),
				mappedPage.getTotalElements(),
				mappedPage.getTotalPages(),
				mappedPage.isFirst(),
				mappedPage.isLast());
	}

	/**
	 * Normalizes the provided page number by ensuring it is non-negative or setting a default value if null.
	 * @param page the page number to normalize, which may be null or negative
	 * @return the normalized page number; returns 0 if the input is null or the input value itself if it is non-negative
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
	 * Normalizes the provided size by ensuring it falls within the valid range of 1 to 100.
	 * @param size the size to normalize, which may be null or an invalid value
	 * @return the normalized size; returns 20 if the input is null or the input value itself if it is within the valid range
	 * @throws BadRequestException if the size is not within the valid range of 1 to 100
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
