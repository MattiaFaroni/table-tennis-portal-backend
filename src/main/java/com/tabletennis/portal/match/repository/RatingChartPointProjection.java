package com.tabletennis.portal.match.repository;

import java.time.Instant;

public interface RatingChartPointProjection {
	Long getMatchId();

	Instant getPlayedAt();

	Double getRatingAfter();
}
