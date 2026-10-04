package com.tabletennis.portal.user.controller;

import com.tabletennis.portal.user.dto.UserListResponse;
import com.tabletennis.portal.user.service.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserQueryService userQueryService;

	@GetMapping
	public ResponseEntity<UserListResponse> getUsers(
			@RequestParam(required = false) String q,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(userQueryService.getUsers(q, page, size));
	}

	@GetMapping("/disabled")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<UserListResponse> getDisabledUsers(
			@RequestParam(required = false) String q,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {

		return ResponseEntity.ok(userQueryService.getDisabledUsers(q, page, size));
	}
}
