package com.tabletennis.portal.auth.controller;

import com.tabletennis.portal.auth.dto.AdminResetPasswordRequest;
import com.tabletennis.portal.auth.dto.CreateUserRequest;
import com.tabletennis.portal.auth.dto.UserResponse;
import com.tabletennis.portal.auth.dto.UserStatusResponse;
import com.tabletennis.portal.auth.service.AuthService;
import com.tabletennis.portal.auth.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

	private final UserService userService;
	private final AuthService authService;

	@PostMapping
	public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
		UserResponse response = userService.createUser(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<UserResponse>> getAllUsers() {
		return ResponseEntity.ok(userService.getAllUsers());
	}

	@PatchMapping("/{id}/disable")
	public ResponseEntity<UserStatusResponse> disableUser(@PathVariable Long id) {
		return ResponseEntity.ok(userService.disableUser(id));
	}

	@PatchMapping("/{id}/enable")
	public ResponseEntity<UserStatusResponse> enableUser(@PathVariable Long id) {
		return ResponseEntity.ok(userService.enableUser(id));
	}

	@PostMapping("/{userId}/password")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> resetUserPassword(
			@PathVariable Long userId, @Valid @RequestBody AdminResetPasswordRequest request) {

		authService.resetUserPassword(userId, request);

		return ResponseEntity.noContent().build();
	}
}
