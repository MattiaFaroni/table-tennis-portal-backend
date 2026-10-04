package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import java.time.Instant;

public record PeakRatingResponse(PeakRating single, PeakRating doubleRating) {
	public record PeakRating(MatchType type, int peakRating, Long matchId, Instant achievedAt) {}
}
