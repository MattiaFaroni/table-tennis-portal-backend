package com.tabletennis.portal.user.controller;

import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.user.dto.LeaderboardResponse;
import com.tabletennis.portal.user.dto.MyLeaderboardPositionResponse;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

	private final LeaderboardService leaderboardService;

	@GetMapping
	public ResponseEntity<LeaderboardResponse> getLeaderboard(
			@RequestParam MatchType type,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(leaderboardService.getLeaderboard(type, page, size));
	}

	@GetMapping("/me")
	public ResponseEntity<MyLeaderboardPositionResponse> getMyLeaderboardPosition(
			@AuthenticationPrincipal User currentUser, @RequestParam MatchType type) {
		return ResponseEntity.ok(leaderboardService.getMyLeaderboardPosition(currentUser.getUsername(), type));
	}
}
