package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.match.repository.PeakRatingProjection;
import com.tabletennis.portal.match.repository.RatingChartPointProjection;
import com.tabletennis.portal.user.dto.RatingChartPointResponse;
import com.tabletennis.portal.user.dto.RatingChartResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserRatingChartService {

	private final UserRepository userRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;

	/**
	 * Retrieves a rating chart for the currently authenticated user based on their username and match type.
	 * @param username the username of the user whose rating chart is to be retrieved
	 * @param type the match type for which the rating chart is requested
	 * @return a RatingChartResponse containing the user's rating chart, including current rating, peak rating, and a list of rating changes over time
	 * @throws ResourceNotFoundException if a user with the specified username is not found
	 */
	@Transactional(readOnly = true)
	public RatingChartResponse getMyRatingChart(String username, MatchType type) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		return buildChart(user, type);
	}

	/**
	 * Retrieves the rating chart for a specified user based on their user ID and the match type.
	 * @param userId the ID of the user whose rating chart is to be retrieved
	 * @param type the match type for which the rating chart is requested
	 * @return a RatingChartResponse containing the user's rating chart, including current rating, peak rating, and a list of rating changes over time
	 * @throws ResourceNotFoundException if a user with the specified ID is not found
	 */
	@Transactional(readOnly = true)
	public RatingChartResponse getUserRatingChart(Long userId, MatchType type) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		return buildChart(user, type);
	}

	/**
	 * Constructs a RatingChartResponse for the specified user and match type.
	 * @param user the user for whom the rating chart is to be built
	 * @param type the match type for which the rating chart is requested
	 * @return a RatingChartResponse containing the user's current rating, peak rating, and a list of rating change points
	 */
	private RatingChartResponse buildChart(User user, MatchType type) {
		var points = matchRatingChangeRepository.findRatingChartPointsByUserAndType(user, type).stream()
				.map(this::toPointResponse)
				.toList();

		PeakRatingProjection peak =
				matchRatingChangeRepository.findPeakRatingByUserAndType(user, type, PageRequest.of(0, 1)).stream()
						.findFirst()
						.orElse(null);

		int currentRating = type == MatchType.SINGLE ? user.getSingleElo() : user.getDoubleElo();

		int peakRating = peak != null ? peak.getPeakRating() : currentRating;

		return new RatingChartResponse(user.getId(), user.getUsername(), type, currentRating, peakRating, points);
	}

	/**
	 * Converts a RatingChartPointProjection entity into a RatingChartPointResponse DTO.
	 * @param projection the RatingChartPointProjection containing match details such as match ID, play timestamp, and rating after the match
	 * @return a RatingChartPointResponse containing the match ID, play timestamp, and rating after the match
	 */
	private RatingChartPointResponse toPointResponse(RatingChartPointProjection projection) {
		return new RatingChartPointResponse(
				projection.getMatchId(), projection.getPlayedAt(), projection.getRatingAfter());
	}
}
