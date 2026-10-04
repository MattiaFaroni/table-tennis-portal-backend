package com.tabletennis.portal.match.dto;

public record MatchRatingChangeResponse(
		Long userId, String username, double ratingBefore, double ratingAfter, double ratingDelta, boolean winner) {}
