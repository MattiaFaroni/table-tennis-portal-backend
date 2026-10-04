package com.tabletennis.portal.user.service;

import com.tabletennis.portal.common.exception.BadRequestException;
import com.tabletennis.portal.user.dto.UserListItemResponse;
import com.tabletennis.portal.user.dto.UserListResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserQueryService {

	private final UserRepository userRepository;

	/**
	 * Retrieves a paginated and optionally filtered list of users based on the provided query, page number, and page size.
	 * @param q the query string to filter users by username; if null or empty, all users are retrieved
	 * @param page the page number to retrieve; must be greater than or equal to 0; defaults to 0 if null
	 * @param size the number of users to include per page; must be between 1 and 100; defaults to 20 if null
	 * @return a UserListResponse containing the list of users and associated pagination metadata
	 */
	@Transactional(readOnly = true)
	public UserListResponse getUsers(String q, Integer page, Integer size) {
		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "username"));

		Page<User> result = hasText(q)
				? userRepository.findByUsernameContainingIgnoreCase(q.trim(), pageable)
				: userRepository.findAll(pageable);

		return new UserListResponse(
				result.getContent().stream().map(this::toResponse).toList(),
				result.getNumber(),
				result.getSize(),
				result.getTotalElements(),
				result.getTotalPages(),
				result.isFirst(),
				result.isLast());
	}

	/**
	 * Converts a {@link User} entity to a {@link UserListItemResponse} DTO.
	 * @param user the User entity to convert; must not be null
	 * @return a UserListItemResponse instance containing the user's ID, username, avatar, single Elo, and double Elo ratings
	 */
	private UserListItemResponse toResponse(User user) {
		return new UserListItemResponse(
				user.getId(), user.getUsername(), user.getAvatar(), user.getSingleElo(), user.getDoubleElo());
	}

	/**
	 * Normalizes the given page number. If the page number is null, it defaults to 0.
	 * @param page the page number to normalize; can be null
	 * @return the normalized page number, which is 0 if the input is null
	 * @throws BadRequestException if the page number is less than 0
	 */
	private int normalizePage(Integer page) {
		if (page == null) {
			return 0;
		}
		if (page < 0) {
			throw new BadRequestException("Page must be greater than or equal to 0");
		}
		return page;
	}

	/**
	 * Normalizes the provided size parameter by ensuring it falls within a valid range.
	 * @param size the size to normalize; can be null
	 * @return the normalized size, which is 20 if the input is null
	 * @throws BadRequestException if the size is less than 1 or greater than 100
	 */
	private int normalizeSize(Integer size) {
		if (size == null) {
			return 20;
		}
		if (size < 1 || size > 100) {
			throw new BadRequestException("Size must be between 1 and 100");
		}
		return size;
	}

	/**
	 * Checks whether the given string has meaningful text by verifying that it is not null, not empty, and not composed solely of whitespace characters.
	 * @param value the string to check; may be null
	 * @return true if the string contains non-whitespace characters, false otherwise
	 */
	private boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}

	/**
	 * Retrieves a paginated list of disabled users, optionally filtered by the provided search query.
	 * @param query the query string to filter disabled users by username; if null or empty, all disabled users are retrieved
	 * @param page the page number to retrieve; must be greater than or equal to 0; defaults to 0 if null
	 * @param size the number of users to include per page; must be between 1 and 100; defaults to 20 if null
	 * @return a UserListResponse containing the list of disabled users and associated pagination metadata
	 */
	@Transactional(readOnly = true)
	public UserListResponse getDisabledUsers(String query, Integer page, Integer size) {

		int safePage = normalizePage(page);
		int safeSize = normalizeSize(size);

		Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "username"));

		Page<User> usersPage = hasText(query)
				? userRepository.findByEnabledFalseAndUsernameContainingIgnoreCase(query.trim(), pageable)
				: userRepository.findByEnabledFalse(pageable);

		return new UserListResponse(
				usersPage.getContent().stream().map(this::toResponse).toList(),
				usersPage.getNumber(),
				usersPage.getSize(),
				usersPage.getTotalElements(),
				usersPage.getTotalPages(),
				usersPage.isFirst(),
				usersPage.isLast());
	}
}
