package com.tabletennis.portal.user.dto;

import com.tabletennis.portal.match.entity.MatchType;
import java.util.List;

public record LeaderboardResponse(
		MatchType type,
		List<LeaderboardEntryResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages,
		boolean first,
		boolean last) {}
