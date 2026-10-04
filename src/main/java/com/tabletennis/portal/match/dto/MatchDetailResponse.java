package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import java.time.Instant;
import java.util.List;

public record MatchDetailResponse(
		Long id,
		MatchType type,
		MatchStatus status,
		TeamSide winner,
		Instant playedAt,
		String notes,
		Integer singleKFactor,
		Integer doubleKFactor,
		int teamAScore,
		int teamBScore,
		List<MatchParticipantResponse> participants,
		List<MatchRatingChangeResponse> ratingChanges) {}
