package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.user.dto.LeaderboardEntryResponse;
import com.tabletennis.portal.user.dto.LeaderboardResponse;
import com.tabletennis.portal.user.dto.MyLeaderboardPositionResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.LeaderboardUserProjection;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

	private final UserRepository userRepository;

	/**
	 * Retrieves the leaderboard information for a specified match type, with pagination support.
	 * @param type the type of match for which the leaderboard is to be retrieved, either SINGLE or DOUBLE
	 * @param page the current page number to retrieve, must not be negative; defaults to 0 if null
	 * @param size the size of the page to retrieve, must be between 1 and 100; defaults to 20 if null
	 * @return a {@code LeaderboardResponse} containing the leaderboard details, including current page, total items, and user rankings
	 * @throws BadRequestException if the provided page number or size is invalid
	 */
	@Transactional(readOnly = true)
	public LeaderboardResponse getLeaderboard(MatchType type, Integer page, Integer size) {

		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		Pageable pageable = PageRequest.of(safePage, safeSize);

		Page<LeaderboardUserProjection> result =
				switch (type) {
					case SINGLE -> userRepository.findSingleLeaderboard(pageable);
					case DOUBLE -> userRepository.findDoubleLeaderboard(pageable);
				};

		var rows = result.getContent();

		var content = IntStream.range(0, rows.size())
				.mapToObj(i -> {
					LeaderboardUserProjection row = rows.get(i);

					long matchesWon = row.getMatchesWon();
					long matchesLost = row.getMatchesLost();
					long totalMatches = matchesWon + matchesLost;

					double winRate = calculateWinRate(matchesWon, totalMatches);

					int currentRank = Math.toIntExact(row.getCurrentRank());
					int previousRank;

					Integer weeklyRank =
							switch (type) {
								case SINGLE -> row.getWeeklySingleRank();
								case DOUBLE -> row.getWeeklyDoubleRank();
							};

					previousRank = (weeklyRank != null) ? Math.toIntExact(row.getPreviousRank()) : currentRank;

					return new LeaderboardEntryResponse(
							currentRank,
							previousRank,
							row.getUserId(),
							row.getUsername(),
							row.getAvatar(),
							row.getRating(),
							matchesWon,
							matchesLost,
							winRate);
				})
				.toList();

		return new LeaderboardResponse(
				type,
				content,
				result.getNumber(),
				result.getSize(),
				result.getTotalElements(),
				result.getTotalPages(),
				result.isFirst(),
				result.isLast());
	}

	/**
	 * Calculates the win rate as a percentage, rounded to two decimal places.
	 * @param wins the number of matches won by the user, must be non-negative
	 * @param totalMatches the total number of matches played by the user, must be non-negative
	 * @return the win rate as a percentage (0.0 if no matches were played)
	 */
	private double calculateWinRate(long wins, long totalMatches) {
		if (totalMatches == 0) {
			return 0.0;
		}

		return Math.round((wins * 100.0 / totalMatches) * 100.0) / 100.0;
	}

	/**
	 * Retrieves the leaderboard position of a user based on the specified match type.
	 * @param username the username of the user whose leaderboard position is to be retrieved
	 * @param type the match type for which the leaderboard position is being calculated
	 * @return a {@code MyLeaderboardPositionResponse} containing the user's leaderboard position, rank, rating, and other relevant details
	 * @throws ResourceNotFoundException if the user with the specified username is not found
	 * @throws BadRequestException if the match type provided is unsupported
	 */
	@Transactional(readOnly = true)
	public MyLeaderboardPositionResponse getMyLeaderboardPosition(String username, MatchType type) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		double rating;
		long usersAhead;

		switch (type) {
			case SINGLE -> {
				rating = user.getSingleElo();
				usersAhead = userRepository.countUsersAheadOfUserInSingle(rating, user.getUsername());
			}
			case DOUBLE -> {
				rating = user.getDoubleElo();
				usersAhead = userRepository.countUsersAheadOfUserInDouble(rating, user.getUsername());
			}
			default -> throw new BadRequestException("Unsupported match type: " + type);
		}

		int rank = Math.toIntExact(usersAhead + 1);

		return new MyLeaderboardPositionResponse(
				type, rank, user.getId(), user.getUsername(), user.getAvatar(), rating);
	}

	/**
	 * Normalizes the provided page value, ensuring it is not null or negative.
	 * @param page the page value to normalize, can be null
	 * @return the normalized page value, with a default of 0 if the input is null
	 * @throws BadRequestException if the page value is negative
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
	 * Normalizes the provided size value, ensuring it falls within the valid range.
	 * @param size the size value to normalize, can be null
	 * @return the normalized size value, defaulting to 20 if the input is null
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
