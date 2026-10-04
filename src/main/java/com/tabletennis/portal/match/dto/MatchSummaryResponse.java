package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import java.time.Instant;
import java.util.List;

public record MatchSummaryResponse(
		Long id,
		MatchType type,
		Instant playedAt,
		TeamSide winner,
		boolean currentUserWon,
		Integer singleKFactor,
		Integer doubleKFactor,
		int teamAScore,
		int teamBScore,
		List<MatchParticipantResponse> participants,
		int ratingBefore,
		int ratingAfter,
		int ratingDelta) {}
