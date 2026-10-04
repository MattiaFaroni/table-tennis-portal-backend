package com.tabletennis.portal.user.dto;

public record LeaderboardEntryResponse(
		int rank,
		Integer previousRank,
		Long userId,
		String username,
		String avatar,
		Double rating,
		long matchesWon,
		long matchesLost,
		double winRate) {}
