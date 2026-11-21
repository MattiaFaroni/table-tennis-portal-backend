package com.tabletennis.portal.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record AuthResponse(String accessToken, @JsonIgnore String refreshToken, boolean firstLogin) {}
