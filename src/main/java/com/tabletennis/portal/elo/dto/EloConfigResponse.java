package com.tabletennis.portal.elo.dto;

import java.time.Instant;

public record EloConfigResponse(
		Long id, Integer singleKFactor, Integer doubleKFactor, Instant createdAt, Instant updatedAt) {}
