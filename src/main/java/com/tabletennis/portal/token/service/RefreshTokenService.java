package com.tabletennis.portal.token.service;

import com.tabletennis.portal.common.exception.UnauthorizedException;
import com.tabletennis.portal.config.JwtProperties;
import com.tabletennis.portal.token.entity.RefreshToken;
import com.tabletennis.portal.token.repository.RefreshTokenRepository;
import com.tabletennis.portal.user.entity.User;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	private final RefreshTokenRepository refreshTokenRepository;
	private final JwtProperties jwtProperties;

	/**
	 * Creates a new refresh token for the specified user, assigns an expiration time, and saves it to the repository.
	 * @param user the user for whom the refresh token is being created
	 * @return the newly created and persisted RefreshToken instance
	 */
	public RefreshToken createRefreshToken(User user) {
		RefreshToken refreshToken = RefreshToken.builder()
				.token(UUID.randomUUID().toString())
				.user(user)
				.expiresAt(Instant.now().plusMillis(jwtProperties.refreshTokenExpirationMs()))
				.revoked(false)
				.build();

		return refreshTokenRepository.save(refreshToken);
	}

	/**
	 * Rotates the specified refresh token by revoking it if it is still active and issuing a new refresh token for the same user.
	 * @param oldToken the existing refresh token to revoke and replace
	 * @return the newly created and persisted refresh token for the same user
	 * @throws UnauthorizedException if the existing refresh token has already expired or been revoked
	 */
	@Transactional
	public RefreshToken rotateRefreshToken(RefreshToken oldToken) {
		int revoked = refreshTokenRepository.revokeIfActive(oldToken.getId());
		if (revoked != 1) {
			throw new UnauthorizedException("Refresh token expired or revoked");
		}

		return createRefreshToken(oldToken.getUser());
	}

	/**
	 * Validates the supplied refresh token value by ensuring it is present, exists in the repository, and has not expired or been revoked.
	 * @param token the refresh token value to validate
	 * @return the valid RefreshToken associated with the supplied token value
	 * @throws UnauthorizedException if the token is missing, invalid, expired, or revoked
	 */
	public RefreshToken validateRefreshToken(String token) {
		if (token == null || token.isBlank()) {
			throw new UnauthorizedException("Refresh token is missing");
		}

		RefreshToken refreshToken = refreshTokenRepository
				.findByTokenForUpdate(token)
				.orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

		if (!refreshToken.isValid()) {
			throw new UnauthorizedException("Refresh token expired or revoked");
		}

		return refreshToken;
	}

	/**
	 * Revokes the specified refresh token by marking it as revoked in the repository.
	 * @param tokenValue the value of the refresh token to be revoked
	 */
	@Transactional
	public void revokeToken(String tokenValue) {
		if (tokenValue == null || tokenValue.isBlank()) {
			return;
		}

		refreshTokenRepository.findByToken(tokenValue).ifPresent(token -> {
			token.setRevoked(true);
			refreshTokenRepository.save(token);
		});
	}

	/**
	 * Revokes all active refresh tokens associated with the specified user by marking them as revoked.
	 * @param user the user whose refresh tokens will be revoked
	 */
	@Transactional
	public void revokeAllUserTokens(User user) {
		refreshTokenRepository.revokeAllByUser(user);
	}
}
