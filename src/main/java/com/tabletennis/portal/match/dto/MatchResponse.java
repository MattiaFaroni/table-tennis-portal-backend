package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import java.time.Instant;
import java.util.List;

public record MatchResponse(
		Long id,
		MatchType type,
		MatchStatus status,
		TeamSide winner,
		Instant playedAt,
		String notes,
		int teamAScore,
		int teamBScore,
		List<MatchParticipantResponse> participants) {}
