package com.tabletennis.portal.user.dto;

import java.util.List;

public record RatingHistoryResponse(
		List<RatingHistoryEntryResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {}
