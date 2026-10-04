package com.tabletennis.portal.ranking.dto;

public record RankingEntryResponse(int position, Long userId, String username, String avatar, double rating) {}
