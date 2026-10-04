package com.tabletennis.portal.user.dto;

import java.time.Instant;

public record RatingChartPointResponse(Long matchId, Instant playedAt, Double ratingAfter) {}
