package com.tabletennis.portal.user.dto;

public record UserListItemResponse(Long id, String username, String avatar, int singleElo, int doubleElo) {}
