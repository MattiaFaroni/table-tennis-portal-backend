package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.entity.TeamSide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public record CreateMatchRequest(
		@NotNull(message = "Match type is required") MatchType type,

		@NotNull(message = "Match status is required") MatchStatus status,

		@NotNull(message = "Winner is required") TeamSide winner,

		@NotNull(message = "Played at is required") Instant playedAt,

		@Size(max = 500, message = "Notes must be at most 500 characters")
		String notes,

		@NotNull(message = "Team A score is required") Integer teamAScore,

		@NotNull(message = "Team B score is required") Integer teamBScore,

		@NotEmpty(message = "Participants are required") @Valid
		List<MatchParticipantRequest> participants) {}
