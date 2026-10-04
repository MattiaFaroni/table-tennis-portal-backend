package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import java.util.List;

public record RatingChartResponse(
		Long userId,
		String username,
		MatchType type,
		int currentRating,
		int peakRating,
		List<RatingChartPointResponse> points) {}
