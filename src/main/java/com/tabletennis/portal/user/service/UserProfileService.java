package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.repository.MatchRatingChangeRepository;
import com.tabletennis.portal.match.repository.MatchRepository;
import com.tabletennis.portal.user.dto.StreakType;
import com.tabletennis.portal.user.dto.UserProfileResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserProfileService {

	private final UserRepository userRepository;
	private final MatchRepository matchRepository;
	private final MatchRatingChangeRepository matchRatingChangeRepository;
	private final AvatarStorageService avatarStorageService;

	/**
	 * Handles the process of uploading and saving a new avatar file for a user.
	 * @param username the username of the user whose avatar is being updated
	 * @param file the file representing the new avatar to be uploaded
	 * @return an instance of UserProfileResponse containing the updated user profile data
	 * @throws ResourceNotFoundException if the user with the specified username cannot be found
	 */
	@Transactional
	public UserProfileResponse uploadAvatarFile(String username, MultipartFile file) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		String previousAvatar = user.getAvatar();

		String avatar = avatarStorageService.saveAvatar(file, user.getId());

		user.setAvatar(avatar);

		avatarStorageService.deleteAvatar(previousAvatar, avatar);

		return buildProfile(user);
	}

	/**
	 * Retrieves the profile information of the user associated with the given username.
	 * @param username the username of the user whose profile is to be retrieved
	 * @return a UserProfileResponse object containing the profile details of the user
	 * @throws ResourceNotFoundException if no user is found with the provided username
	 */
	@Transactional(readOnly = true)
	public UserProfileResponse getMyProfile(String username) {
		User user = userRepository
				.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

		return buildProfile(user);
	}

	/**
	 * Retrieves the user profile information for a specified user.
	 * @param userId the unique identifier of the user whose profile is to be retrieved
	 * @return a UserProfileResponse object containing the user's profile details
	 * @throws ResourceNotFoundException if no user is found with the given userId
	 */
	@Transactional(readOnly = true)
	public UserProfileResponse getUserProfile(Long userId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		return buildProfile(user);
	}

	/**
	 * Builds the profile information for a given user by aggregating their match statistics, win/loss records, and recent activity.
	 * @param user The user for whom the profile is being built. Must not be null.
	 * @return A {@code UserProfileResponse} object containing the aggregated profile details
	 * such as total matches, win rates, last match summary, current streak, and recent matches.
	 */
	private UserProfileResponse buildProfile(User user) {
		long totalMatches = matchRepository.countMatchesByUser(user);
		long totalSingleMatches = matchRepository.countMatchesByUserAndType(user, MatchType.SINGLE);
		long totalDoubleMatches = matchRepository.countMatchesByUserAndType(user, MatchType.DOUBLE);

		long totalWins = matchRepository.countWinsByUser(user);
		long singleWins = matchRepository.countWinsByUserAndType(user, MatchType.SINGLE);
		long doubleWins = matchRepository.countWinsByUserAndType(user, MatchType.DOUBLE);

		long totalLosses = totalMatches - totalWins;
		long singleLosses = totalSingleMatches - singleWins;
		long doubleLosses = totalDoubleMatches - doubleWins;

		double overallWinRate = calculateWinRate(totalWins, totalMatches);
		double singleWinRate = calculateWinRate(singleWins, totalSingleMatches);
		double doubleWinRate = calculateWinRate(doubleWins, totalDoubleMatches);

		List<Match> recentMatchEntities = matchRepository
				.findRecentMatchesByUser(user, PageRequest.of(0, 50))
				.getContent();

		UserProfileResponse.LastMatchSummary lastSingleMatch = getLatestMatchSummary(user, MatchType.SINGLE);
		UserProfileResponse.LastMatchSummary lastDoubleMatch = getLatestMatchSummary(user, MatchType.DOUBLE);

		StreakResult streakResult = calculateCurrentStreak(recentMatchEntities, user.getId());

		List<Match> streakWindow = matchRepository
				.findRecentMatchesByUser(user, PageRequest.of(0, 50))
				.getContent();

		List<UserProfileResponse.RecentMatchSummary> recentMatches = streakWindow.stream()
				.limit(5)
				.map(match -> toRecentMatchSummary(match, user.getId()))
				.toList();

		return new UserProfileResponse(
				user.getId(),
				user.getUsername(),
				user.getAvatar(),
				user.getSingleElo(),
				user.getDoubleElo(),
				user.getRole(),
				totalMatches,
				totalSingleMatches,
				totalDoubleMatches,
				totalWins,
				totalLosses,
				singleWins,
				singleLosses,
				doubleWins,
				doubleLosses,
				overallWinRate,
				singleWinRate,
				doubleWinRate,
				lastSingleMatch,
				lastDoubleMatch,
				streakResult.type(),
				streakResult.count(),
				recentMatches);
	}

	/**
	 * Retrieves the summary of the latest match for the given user and match type.
	 * @param user the user for whom the latest match summary is to be retrieved
	 * @param type the type of matches to filter when searching for the latest match
	 * @return the summary of the latest match as a LastMatchSummary object, or null if no matches are found
	 */
	private UserProfileResponse.LastMatchSummary getLatestMatchSummary(User user, MatchType type) {
		List<Match> matches = matchRepository
				.findMyMatches(user, type, null, PageRequest.of(0, 1))
				.getContent();

		return matches.isEmpty() ? null : toLastMatchSummary(matches.getFirst(), user.getId());
	}

	/**
	 * Converts a Match object and user ID into a LastMatchSummary object, containing key details about the match and the user's rating changes.
	 * @param match the match object containing details about the match
	 * @param userId the ID of the user for whom the last match summary is being created
	 * @return a LastMatchSummary object containing match details and the user's rating changes
	 * @throws IllegalStateException if a rating change record for the specified match ID and user ID is not found
	 */
	private UserProfileResponse.LastMatchSummary toLastMatchSummary(Match match, Long userId) {
		MatchRatingChange ratingChange = matchRatingChangeRepository
				.findByMatchIdAndUserId(match.getId(), userId)
				.orElseThrow(() -> new IllegalStateException("Rating change not found for match " + match.getId()));
		var userTeamSide = match.getParticipants().stream()
				.filter(participant -> participant.getUser().getId().equals(userId))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("User is not a participant of the match"))
				.getTeamSide();
		List<String> teammates = match.getParticipants().stream()
				.filter(participant -> participant.getTeamSide() == userTeamSide)
				.filter(participant -> !participant.getUser().getId().equals(userId))
				.map(participant -> participant.getUser().getUsername())
				.toList();
		List<String> opponents = match.getParticipants().stream()
				.filter(participant -> participant.getTeamSide() != userTeamSide)
				.map(participant -> participant.getUser().getUsername())
				.toList();

		return new UserProfileResponse.LastMatchSummary(
				match.getId(),
				match.getType(),
				match.getPlayedAt(),
				match.getWinner(),
				ratingChange.isWinner(),
				ratingChange.getRatingBefore(),
				ratingChange.getRatingAfter(),
				ratingChange.getRatingDelta(),
				teammates,
				opponents);
	}

	/**
	 * Converts a match and user information into a RecentMatchSummary object.
	 * @param match the Match object containing details of the match
	 * @param userId the ID of the user for whom the recent match summary is generated
	 * @return a RecentMatchSummary object containing summarized details of the match for the specified user
	 * @throws IllegalStateException if a rating change record for the match and user ID could not be found
	 */
	private UserProfileResponse.RecentMatchSummary toRecentMatchSummary(Match match, Long userId) {
		MatchRatingChange ratingChange = matchRatingChangeRepository
				.findByMatchIdAndUserId(match.getId(), userId)
				.orElseThrow(() -> new IllegalStateException("Rating change not found for match " + match.getId()));

		return new UserProfileResponse.RecentMatchSummary(
				match.getId(),
				match.getType(),
				match.getPlayedAt(),
				match.getWinner(),
				ratingChange.isWinner(),
				ratingChange.getRatingBefore(),
				ratingChange.getRatingAfter(),
				ratingChange.getRatingDelta());
	}

	/**
	 * Calculates the current streak of a user based on their recent matches.
	 * @param recentMatches a list of recent matches, ordered from most recent to least recent
	 * @param userId the identifier of the user for whom the streak is calculated
	 * @return a StreakResult object containing the type of streak and the count of consecutive matches in the streak
	 */
	private StreakResult calculateCurrentStreak(List<Match> recentMatches, Long userId) {
		if (recentMatches.isEmpty()) {
			return new StreakResult(StreakType.NONE, 0);
		}

		boolean firstResultWasWin = didUserWin(recentMatches.getFirst(), userId);
		StreakType streakType = firstResultWasWin ? StreakType.WIN : StreakType.LOSS;

		int count = 0;
		for (Match match : recentMatches) {
			boolean userWon = didUserWin(match, userId);
			if (userWon == firstResultWasWin) {
				count++;
			} else {
				break;
			}
		}

		return new StreakResult(streakType, count);
	}

	/**
	 * Calculates the win rate as a percentage based on the number of wins and the total number of matches played.
	 * @param wins the number of matches won
	 * @param totalMatches the total number of matches played
	 * @return the win rate as a percentage, rounded to two decimal places; returns 0.0 if totalMatches is 0
	 */
	private double calculateWinRate(long wins, long totalMatches) {
		if (totalMatches == 0) {
			return 0.0;
		}
		double value = (wins * 100.0) / totalMatches;
		return Math.round(value * 100.0) / 100.0;
	}

	/**
	 * Determines if the specified user won the match.
	 * @param match the match to evaluate
	 * @param userId the ID of the user whose result is being checked
	 * @return true if the user won the match, false otherwise
	 * @throws IllegalStateException if the user is not a participant in the match
	 */
	private boolean didUserWin(Match match, Long userId) {
		return match.getParticipants().stream()
				.filter(participant -> participant.getUser().getId().equals(userId))
				.findFirst()
				.map(participant -> participant.getTeamSide() == match.getWinner())
				.orElseThrow(() -> new IllegalStateException("User is not a participant of the match"));
	}

	/**
	 * Represents the result of a streak with its type and count.
	 * @param type  The type of the streak, represented by {@code StreakType}.
	 * @param count The number of occurrences in the streak.
	 */
	private record StreakResult(StreakType type, int count) {}
}
