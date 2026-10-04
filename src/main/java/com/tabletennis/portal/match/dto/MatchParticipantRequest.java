package com.tabletennis.portal.match.dto;

import com.tabletennis.portal.match.entity.TeamSide;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MatchParticipantRequest(
		@NotNull(message = "User id is required") @Positive(message = "User id must be positive")
		Long userId,

		@NotNull(message = "Team side is required") TeamSide teamSide,

		@NotNull(message = "Team position is required") @Positive(message = "Team position must be positive")
		Integer teamPosition) {}
