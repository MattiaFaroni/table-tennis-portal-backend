package com.tabletennis.portal.user.dto;

import java.util.List;

public record UserListResponse(
		List<UserListItemResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {}
