package com.tabletennis.portal.auth.dto;

import com.tabletennis.portal.user.entity.Role;

public record UserResponse(
		Long id,
		String username,
		Role role,
		String avatar,
		boolean firstLogin,
		boolean enabled,
		double singleElo,
		double doubleElo) {}
