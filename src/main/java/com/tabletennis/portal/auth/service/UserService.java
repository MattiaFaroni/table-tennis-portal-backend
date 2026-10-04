package com.tabletennis.portal.auth.service;

import com.tabletennis.portal.auth.dto.CreateUserRequest;
import com.tabletennis.portal.auth.dto.UserResponse;
import com.tabletennis.portal.auth.dto.UserStatusResponse;
import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Creates a new user in the system based on the provided request.
	 * @param request the request containing the username, temporary password, and role to initialize the new user
	 * @return a {@link UserResponse} containing the details of the newly created user
	 * @throws BadRequestException if the username provided in the request already exists
	 */
	public UserResponse createUser(CreateUserRequest request) {
		if (userRepository.existsByUsername(request.username())) {
			throw new BadRequestException("Username already taken");
		}

		User user = User.builder()
				.username(request.username())
				.password(passwordEncoder.encode(request.temporaryPassword()))
				.role(request.role())
				.firstLogin(true)
				.build();

		User saved = userRepository.save(user);
		return toResponse(saved);
	}

	/**
	 * Retrieves all users from the repository and maps them to response objects.
	 * @return a list of {@link UserResponse} containing details of all users
	 */
	public List<UserResponse> getAllUsers() {
		return userRepository.findAll().stream().map(this::toResponse).toList();
	}

	/**
	 * Converts a {@link User} entity into a {@link UserResponse} DTO.
	 * @param user the {@link User} entity to be converted
	 * @return a {@link UserResponse} containing the user's data
	 */
	private UserResponse toResponse(User user) {
		return new UserResponse(
				user.getId(),
				user.getUsername(),
				user.getRole(),
				user.getAvatar(),
				user.isFirstLogin(),
				user.isEnabled(),
				user.getSingleElo(),
				user.getDoubleElo());
	}

	/**
	 * Disables a user by setting their 'enabled' status to false.
	 * @param id the unique identifier of the user to be disabled
	 * @return a {@link UserStatusResponse} containing the updated status of the user after disabling
	 * @throws BadRequestException if the user is already disabled
	 * @throws ResourceNotFoundException if no user is found with the given id
	 */
	@Transactional
	public UserStatusResponse disableUser(Long id) {
		User user = getUserByIdOrThrow(id);

		if (!user.isEnabled()) {
			throw new BadRequestException("User is already disabled");
		}

		user.setEnabled(false);

		return new UserStatusResponse(user.getId(), user.getUsername(), user.isEnabled());
	}

	/**
	 * Enables a user by setting their 'enabled' status to true.
	 * @param id the unique identifier of the user to be enabled
	 * @return a {@link UserStatusResponse} containing the updated status of the user after enabling
	 * @throws BadRequestException if the user is already enabled
	 * @throws ResourceNotFoundException if no user is found with the given id
	 */
	@Transactional
	public UserStatusResponse enableUser(Long id) {
		User user = getUserByIdOrThrow(id);

		if (user.isEnabled()) {
			throw new BadRequestException("User is already enabled");
		}

		user.setEnabled(true);

		return new UserStatusResponse(user.getId(), user.getUsername(), user.isEnabled());
	}

	/**
	 * Retrieves a user by their unique identifier. If no user is found, throws a {@link ResourceNotFoundException}.
	 * @param id the unique identifier of the user to be retrieved
	 * @return the {@link User} entity corresponding to the given id
	 * @throws ResourceNotFoundException if no user is found with the specified id
	 */
	private User getUserByIdOrThrow(Long id) {
		return userRepository
				.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	}
}
