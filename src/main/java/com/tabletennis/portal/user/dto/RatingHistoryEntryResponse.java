package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import java.time.Instant;

public record RatingHistoryEntryResponse(
		Long matchId,
		MatchType matchType,
		Instant playedAt,
		int ratingBefore,
		int ratingAfter,
		int ratingDelta,
		boolean winner) {}
