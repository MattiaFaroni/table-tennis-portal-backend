package com.tabletennis.portal.match.dto;

import java.util.List;

public record MyMatchesResponse(
		List<MatchSummaryResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {}
