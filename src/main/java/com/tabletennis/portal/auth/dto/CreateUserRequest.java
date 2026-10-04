package com.tabletennis.portal.auth.dto;

import com.tabletennis.portal.user.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
		@NotBlank(message = "Username is required")
		@Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
		String username,

		@NotBlank(message = "Temporary password is required")
		@Size(min = 8, max = 100, message = "Temporary password must be between 8 and 100 characters")
		String temporaryPassword,

		@NotNull(message = "Role is required") Role role) {}
