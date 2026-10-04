package com.tabletennis.portal.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank(message = "Username is required") @Size(max = 50, message = "Username must be at most 50 characters")
		String username,

		@NotBlank(message = "Password is required")
		@Size(max = 255, message = "Password must be at most 255 characters")
		String password) {}
