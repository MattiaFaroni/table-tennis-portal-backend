package com.tabletennis.portal.auth.controller;

import com.tabletennis.portal.auth.dto.AuthResponse;
import com.tabletennis.portal.auth.dto.ChangePasswordRequest;
import com.tabletennis.portal.auth.dto.LoginRequest;
import com.tabletennis.portal.auth.service.AuthService;
import com.tabletennis.portal.common.exception.UnauthorizedException;
import com.tabletennis.portal.config.JwtProperties;
import com.tabletennis.portal.user.entity.User;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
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
	private final JwtProperties jwtProperties;

	@Value("${app.security.refresh-cookie-secure:true}")
	private boolean refreshCookieSecure;

	@Value("${app.security.refresh-cookie-same-site:Lax}")
	private String refreshCookieSameSite;

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
		AuthResponse authResponse = authService.login(request);
		setRefreshTokenCookie(response, authResponse.refreshToken());

		return ResponseEntity.ok(authResponse);
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(
			@CookieValue(value = REFRESH_COOKIE_NAME, required = false) String refreshToken,
			HttpServletResponse response) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new UnauthorizedException("Refresh token is missing");
		}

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
	 * Adds a refresh token cookie to the HTTP response.
	 * @param response the HTTP response to which the Set-Cookie header will be added
	 * @param token the refresh token value to store in the cookie
	 */
	private void setRefreshTokenCookie(HttpServletResponse response, String token) {
		ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, token)
				.httpOnly(true)
				.secure(refreshCookieSecure)
				.path("/api/auth")
				.sameSite(refreshCookieSameSite)
				.maxAge(Duration.ofMillis(jwtProperties.refreshTokenExpirationMs()))
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	/**
	 * Clears the refresh token cookie by adding an expired Set-Cookie header to the HTTP response.
	 * @param response the HTTP response to which the expired refresh token cookie header will be added
	 */
	private void clearRefreshTokenCookie(HttpServletResponse response) {
		ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
				.httpOnly(true)
				.secure(refreshCookieSecure)
				.path("/api/auth")
				.sameSite(refreshCookieSameSite)
				.maxAge(Duration.ZERO)
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}
}
