package com.tabletennis.portal.token.service;

import com.tabletennis.portal.common.exception.BadRequestException;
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
	 * Revokes the provided refresh token and generates a new refresh token for the same user.
	 * @param oldToken the refresh token to be rotated; it will be marked as revoked
	 * @return a new refresh token created for the user associated with the old token
	 */
	@Transactional
	public RefreshToken rotateRefreshToken(RefreshToken oldToken) {
		oldToken.setRevoked(true);
		refreshTokenRepository.save(oldToken);

		return createRefreshToken(oldToken.getUser());
	}

	/**
	 * Validates the given refresh token by checking whether it exists in the repository and ensuring it has not been revoked or expired.
	 * @param token the refresh token string to be validated
	 * @return the corresponding RefreshToken entity if valid
	 * @throws BadRequestException if the token does not exist in the repository
	 * @throws IllegalArgumentException if the token is expired or revoked
	 */
	public RefreshToken validateRefreshToken(String token) {
		RefreshToken refreshToken = refreshTokenRepository
				.findByToken(token)
				.orElseThrow(() -> new BadRequestException("Invalid refresh token"));

		if (!refreshToken.isValid()) {
			throw new IllegalArgumentException("Refresh token expired or revoked");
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
