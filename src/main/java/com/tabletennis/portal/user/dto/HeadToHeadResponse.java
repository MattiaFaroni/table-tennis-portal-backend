package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import java.time.Instant;
import java.util.List;

public record HeadToHeadResponse(
		PlayerSummary player,
		PlayerSummary opponent,
		long totalMatches,
		long playerWins,
		long opponentWins,
		long singleMatches,
		long doubleMatches,
		long singlePlayerWins,
		long singleOpponentWins,
		long doublePlayerWins,
		long doubleOpponentWins,
		List<HeadToHeadMatchSummary> recentMatches) {
	public record PlayerSummary(Long id, String username, String avatar) {}

	public record HeadToHeadMatchSummary(
			Long id, MatchType type, Instant playedAt, TeamSide winner, boolean playerWon) {}
}
