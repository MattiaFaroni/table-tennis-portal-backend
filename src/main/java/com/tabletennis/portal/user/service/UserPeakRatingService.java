package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.match.repository.PeakRatingProjection;
import com.tabletennis.portal.user.dto.PeakRatingResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserPeakRatingService {

	private final UserRepository userRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;

	/**
	 * Retrieves the peak rating information for the currently authenticated user based on their username.
	 * @param username the username of the user whose peak rating is to be retrieved
	 * @return a PeakRatingResponse object containing the user's peak ratings for single and double match types
	 * @throws ResourceNotFoundException if a user with the given username does not exist
	 */
	@Transactional(readOnly = true)
	public PeakRatingResponse getMyPeakRating(String username) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		return buildResponse(user);
	}

	/**
	 * Retrieves the peak rating information for a user based on their unique identifier.
	 * @param userId the unique identifier of the user whose peak rating is to be retrieved
	 * @return a PeakRatingResponse object containing the user's peak ratings for single and double match types
	 * @throws ResourceNotFoundException if a user with the given userId does not exist
	 */
	@Transactional(readOnly = true)
	public PeakRatingResponse getUserPeakRating(Long userId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		return buildResponse(user);
	}

	/**
	 * Constructs a PeakRatingResponse object containing the peak ratings for both single and double match types for the specified user.
	 * @param user the User entity for whom the peak ratings are to be constructed
	 * @return a PeakRatingResponse object containing the user's peak ratings for single and double match types
	 */
	private PeakRatingResponse buildResponse(User user) {
		PeakRatingResponse.PeakRating single = resolvePeak(user, MatchType.SINGLE, user.getSingleElo());
		PeakRatingResponse.PeakRating doubleRating = resolvePeak(user, MatchType.DOUBLE, user.getDoubleElo());

		return new PeakRatingResponse(single, doubleRating);
	}

	/**
	 * Resolves the peak rating for a user based on the specified match type.
	 * @param user the User entity for whom the peak rating is to be resolved
	 * @param type the MatchType for which the peak rating is to be determined
	 * @param fallbackCurrentRating the fallback current rating to be used if no peak rating exists
	 * @return a PeakRatingResponse.PeakRating object containing details about the resolved peak rating
	 */
	private PeakRatingResponse.PeakRating resolvePeak(User user, MatchType type, int fallbackCurrentRating) {
		PeakRatingProjection peak =
				matchRatingChangeRepository.findPeakRatingByUserAndType(user, type, PageRequest.of(0, 1)).stream()
						.findFirst()
						.orElse(null);

		if (peak == null) {
			return new PeakRatingResponse.PeakRating(type, fallbackCurrentRating, null, null);
		}

		return new PeakRatingResponse.PeakRating(type, peak.getPeakRating(), peak.getMatchId(), peak.getPlayedAt());
	}
}
