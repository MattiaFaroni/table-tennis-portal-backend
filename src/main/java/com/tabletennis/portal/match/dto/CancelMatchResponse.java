package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchStatus;

public record CancelMatchResponse(Long matchId, MatchStatus status, boolean ratingsRolledBack) {}
