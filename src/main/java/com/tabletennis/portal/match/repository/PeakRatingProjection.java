package com.tabletennis.portal.match.repository;

import java.time.Instant;

public interface PeakRatingProjection {
	int getPeakRating();

	Long getMatchId();

	Instant getPlayedAt();
}
