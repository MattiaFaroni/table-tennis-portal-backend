package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import com.tabletennis.portal.user.entity.Role;
import java.time.Instant;
import java.util.List;

public record UserProfileResponse(
		Long id,
		String username,
		String avatar,
		int singleElo,
		int doubleElo,
		Role role,
		long totalMatches,
		long totalSingleMatches,
		long totalDoubleMatches,
		long totalWins,
		long totalLosses,
		long singleWins,
		long singleLosses,
		long doubleWins,
		long doubleLosses,
		double overallWinRate,
		double singleWinRate,
		double doubleWinRate,
		LastMatchSummary lastSingleMatch,
		LastMatchSummary lastDoubleMatch,
		StreakType currentStreakType,
		int currentStreakCount,
		List<RecentMatchSummary> recentMatches) {
	public record LastMatchSummary(
			Long id,
			MatchType type,
			Instant playedAt,
			TeamSide winner,
			boolean userWon,
			int ratingBefore,
			int ratingAfter,
			int ratingDelta,
			List<String> teammates,
			List<String> opponents) {}

	public record RecentMatchSummary(
			Long id,
			MatchType type,
			Instant playedAt,
			TeamSide winner,
			boolean userWon,
			int ratingBefore,
			int ratingAfter,
			int ratingDelta) {}
}
