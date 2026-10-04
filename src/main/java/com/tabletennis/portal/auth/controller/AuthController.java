package com.tabletennis.portal.auth.controller;

import com.tabletennis.portal.auth.dto.AuthResponse;
import com.tabletennis.portal.auth.dto.ChangePasswordRequest;
import com.tabletennis.portal.auth.dto.LoginRequest;
import com.tabletennis.portal.auth.service.AuthService;
import com.tabletennis.portal.user.entity.User;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private static final String REFRESH_COOKIE_NAME = "refreshToken";

	private final AuthService authService;

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
		AuthResponse authResponse = authService.login(request);
		setRefreshTokenCookie(response, authResponse.refreshToken());

		return ResponseEntity.ok(authResponse);
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(
			@CookieValue(REFRESH_COOKIE_NAME) String refreshToken, HttpServletResponse response) {
		AuthResponse authResponse = authService.refresh(refreshToken);
		setRefreshTokenCookie(response, authResponse.refreshToken());

		return ResponseEntity.ok(authResponse);
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(
			@CookieValue(value = REFRESH_COOKIE_NAME, required = false) String refreshToken,
			HttpServletResponse response) {

		if (refreshToken != null && !refreshToken.isBlank()) {
			authService.logout(refreshToken);
		}

		clearRefreshTokenCookie(response);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/change-password")
	public ResponseEntity<Void> changePassword(
			@AuthenticationPrincipal User user, @Valid @RequestBody ChangePasswordRequest request) {
		authService.changePassword(user, request);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Sets a refresh token as an HTTP-only cookie in the response.
	 * @param response the HTTP response where the cookie will be added
	 * @param token the refresh token value to be stored in the cookie
	 */
	private void setRefreshTokenCookie(HttpServletResponse response, String token) {
		Cookie cookie = new Cookie(REFRESH_COOKIE_NAME, token);
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/api/auth");
		cookie.setMaxAge(60 * 30);
		response.addCookie(cookie);
	}

	/**
	 * Clears the refresh token cookie by setting its value to an empty string.
	 * @param response the HTTP response where the cookie will be cleared
	 */
	private void clearRefreshTokenCookie(HttpServletResponse response) {
		Cookie cookie = new Cookie(REFRESH_COOKIE_NAME, "");
		cookie.setHttpOnly(true);
		cookie.setSecure(true);
		cookie.setPath("/api/auth");
		cookie.setMaxAge(0);
		response.addCookie(cookie);
	}
}
