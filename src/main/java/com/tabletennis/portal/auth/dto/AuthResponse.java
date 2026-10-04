package com.tabletennis.portal.auth.dto;

public record AuthResponse(String accessToken, String refreshToken, boolean firstLogin) {}
