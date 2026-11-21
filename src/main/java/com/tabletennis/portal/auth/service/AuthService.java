package com.tabletennis.portal.auth.service;

import com.tabletennis.portal.auth.dto.AdminResetPasswordRequest;
import com.tabletennis.portal.auth.dto.AuthResponse;
import com.tabletennis.portal.auth.dto.ChangePasswordRequest;
import com.tabletennis.portal.auth.dto.LoginRequest;
import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.security.jwt.JwtService;
import com.tabletennis.portal.token.entity.RefreshToken;
import com.tabletennis.portal.token.service.RefreshTokenService;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Authenticates a user based on the provided login request, retrieves the user details, generates an access token and a refresh token, and returns authentication information.
	 * @param request the login request containing the username and password of the user
	 * @return an {@code AuthResponse} object containing the access token, refresh token, and a flag indicating if this is the user's first login
	 * @throws ResourceNotFoundException if the user with the provided username is not found
	 */
	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		User user = userRepository
				.findByUsername(request.username())
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		String accessToken = jwtService.generateAccessToken(user);

		RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

		return new AuthResponse(accessToken, refreshToken.getToken(), user.isFirstLogin());
	}

	/**
	 * Refreshes the authentication tokens by validating the provided refresh token, generating a new access token and refresh token, and returning them along with a flag indicating whether it is the user's first login.
	 * @param refreshTokenValue the value of the refresh token to validate and refresh
	 * @return an {@code AuthResponse} object containing the new access token, the refreshed refresh token, and a flag indicating if it's the user's first login
	 */
	@Transactional
	public AuthResponse refresh(String refreshTokenValue) {
		RefreshToken validToken = refreshTokenService.validateRefreshToken(refreshTokenValue);

		User user = validToken.getUser();

		RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(validToken);

		String newAccessToken = jwtService.generateAccessToken(user);

		return new AuthResponse(newAccessToken, newRefreshToken.getToken(), user.isFirstLogin());
	}

	/**
	 * Revokes the provided refresh token, preventing it from being used for future authentication requests.
	 * @param refreshTokenValue the value of the refresh token to revoke
	 */
	public void logout(String refreshTokenValue) {
		refreshTokenService.revokeToken(refreshTokenValue);
	}

	/**
	 * Changes the password for the specified user, ensuring that the current password provided matches the user's existing password. Updates the user's password, sets the first login flag to false, and revokes all active refresh tokens for the user.
	 * @param user the user whose password is to be changed
	 * @param request an object containing the current password and the new password for the user
	 * @throws BadRequestException if the provided current password does not match the user's stored password
	 */
	@Transactional
	public void changePassword(User user, ChangePasswordRequest request) {

		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {

			throw new BadRequestException("Current password is incorrect");
		}

		user.setPassword(passwordEncoder.encode(request.newPassword()));

		user.setFirstLogin(false);
		userRepository.save(user);

		refreshTokenService.revokeAllUserTokens(user);
	}

	/**
	 * Resets the password for the specified user and marks the user as requiring a password change upon their next login.
	 * @param userId the unique identifier of the user whose password is to be reset
	 * @param request an object containing the new password to assign to the user
	 * @throws ResourceNotFoundException if no user is found with the provided user ID
	 */
	@Transactional
	public void resetUserPassword(Long userId, AdminResetPasswordRequest request) {

		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		user.setPassword(passwordEncoder.encode(request.newPassword()));

		user.setFirstLogin(true);

		userRepository.save(user);

		refreshTokenService.revokeAllUserTokens(user);
	}
}
