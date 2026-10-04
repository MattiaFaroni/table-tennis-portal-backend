package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.TeamSide;

public record MatchParticipantResponse(Long userId, String username, TeamSide teamSide, Integer teamPosition) {}
