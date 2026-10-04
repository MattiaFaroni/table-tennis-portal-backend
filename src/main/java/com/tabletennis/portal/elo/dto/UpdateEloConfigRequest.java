package com.tabletennis.portal.elo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateEloConfigRequest(
		@NotNull(message = "Single K factor is required")
		@Min(value = 1, message = "Single K factor must be at least 1")
		@Max(value = 100, message = "Single K factor must be at most 100")
		Integer singleKFactor,

		@NotNull(message = "Double K factor is required")
		@Min(value = 1, message = "Double K factor must be at least 1")
		@Max(value = 100, message = "Double K factor must be at most 100")
		Integer doubleKFactor) {}
