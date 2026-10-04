package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import java.time.Instant;
import java.util.List;

public record MatchListItemResponse(
		Long id,
		MatchType type,
		TeamSide winner,
		Instant playedAt,
		int teamAScore,
		int teamBScore,
		List<MatchParticipantResponse> participants,
		List<MatchRatingChangeResponse> ratingChanges) {}
