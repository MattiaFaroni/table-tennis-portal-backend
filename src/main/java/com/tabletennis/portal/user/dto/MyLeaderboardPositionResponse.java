package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;

public record MyLeaderboardPositionResponse(
		MatchType type, int rank, Long userId, String username, String avatar, Double rating) {}
