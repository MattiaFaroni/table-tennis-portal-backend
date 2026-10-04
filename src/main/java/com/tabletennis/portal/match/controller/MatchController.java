package com.tabletennis.portal.match.controller;

import com.tabletennis.portal.match.dto.MatchDetailResponse;
import com.tabletennis.portal.match.dto.MatchListItemResponse;
import com.tabletennis.portal.match.dto.MyMatchesResponse;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.match.service.MatchHistoryService;
import com.tabletennis.portal.match.service.MatchQueryService;
import com.tabletennis.portal.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

	private final MatchQueryService matchQueryService;
	private final MatchHistoryService matchHistoryService;

	@GetMapping("/{matchId}")
	public ResponseEntity<MatchDetailResponse> getMatchById(@PathVariable Long matchId) {
		return ResponseEntity.ok(matchQueryService.getMatchById(matchId));
	}

	@GetMapping("/me")
	public ResponseEntity<MyMatchesResponse> getMyMatches(
			@AuthenticationPrincipal User currentUser,
			@RequestParam(required = false) MatchType type,
			@RequestParam(required = false) Boolean winner,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(matchHistoryService.getMyMatches(currentUser.getUsername(), type, winner, page, size));
	}

	@GetMapping
	public ResponseEntity<Page<MatchListItemResponse>> listMatches(
			@RequestParam(required = false) Long userId,
			@RequestParam(required = false) Long opponentId,
			@RequestParam(required = false) MatchType type,
			@RequestParam(required = false) Boolean winner,
			@RequestParam(required = false) Integer page,
			@RequestParam(required = false) Integer size) {
		return ResponseEntity.ok(matchQueryService.listMatches(userId, opponentId, type, winner, page, size));
	}
}
