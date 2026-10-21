package com.tabletennis.portal.ranking.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.ranking.dto.RankingEntryResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RankingService {

	private static final int DEFAULT_LIMIT = 50;
	private final UserRepository userRepository;

	/**
	 * Retrieves the single-player ranking data sorted by single Elo rating in descending order and username in ascending order, up to a specified limit.
	 * @param limit the maximum number of ranking entries to retrieve; if null, a default limit is used.
	 * @return a list of RankingEntryResponse objects representing the ranking entries.
	 */
	@Transactional(readOnly = true)
	public List<RankingEntryResponse> getSingleRanking(Integer limit) {
		int safeLimit = normalizeLimit(limit);
		Pageable pageable = PageRequest.of(0, safeLimit);
		List<User> users = userRepository.findAllByEnabledTrueOrderBySingleEloDescUsernameAsc(pageable);
		return toRankingResponse(users, User::getSingleElo);
	}

	/**
	 * Retrieves the double-player ranking data sorted by double Elo rating in descending order and username in ascending order, up to a specified limit.
	 * @param limit the maximum number of ranking entries to retrieve; if null, a default limit is used.
	 * @return a list of RankingEntryResponse objects representing the ranking entries.
	 */
	@Transactional(readOnly = true)
	public List<RankingEntryResponse> getDoubleRanking(Integer limit) {
		int safeLimit = normalizeLimit(limit);
		Pageable pageable = PageRequest.of(0, safeLimit);
		List<User> users = userRepository.findAllByEnabledTrueOrderByDoubleEloDescUsernameAsc(pageable);
		return toRankingResponse(users, User::getDoubleElo);
	}

	/**
	 * Normalizes the provided limit value by ensuring it lies within a valid range and returns a default value if the input is null.
	 * @param limit the input limit value, which may be null or outside the valid range of 1 to 200.
	 * @return the normalized limit value. If the input value is null, a default value is returned.
	 * @throws BadRequestException if the input limit is outside the range of 1 to 200.
	 */
	private int normalizeLimit(Integer limit) {
		if (limit == null) {
			return DEFAULT_LIMIT;
		}

		if (limit < 1 || limit > 200) {
			throw new BadRequestException("Limit must be between 1 and 200");
		}

		return limit;
	}

	/**
	 * Converts a list of users into a list of ranking response entries.
	 * @param users the list of User objects to be converted into ranking response entries.
	 * @param ratingExtractor a function that extracts the rating from a User object.
	 * @return a list of RankingEntryResponse objects representing the ranking entries.
	 */
	private List<RankingEntryResponse> toRankingResponse(List<User> users, ToDoubleFunction<User> ratingExtractor) {
		return IntStream.range(0, users.size())
				.mapToObj(index -> {
					User user = users.get(index);
					return new RankingEntryResponse(
							index + 1,
							user.getId(),
							user.getUsername(),
							user.getAvatar(),
							ratingExtractor.applyAsDouble(user));
				})
				.toList();
	}
}
