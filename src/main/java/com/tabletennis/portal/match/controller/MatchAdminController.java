package com.tabletennis.portal.match.controller;

import com.tabletennis.portal.match.dto.CancelMatchResponse;
import com.tabletennis.portal.match.dto.CreateMatchRequest;
import com.tabletennis.portal.match.dto.MatchResponse;
import com.tabletennis.portal.match.service.MatchAdminService;
import com.tabletennis.portal.match.service.MatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/matches")
@RequiredArgsConstructor
public class MatchAdminController {

	private final MatchService matchService;
	private final MatchAdminService matchAdminService;

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<MatchResponse> createMatch(@Valid @RequestBody CreateMatchRequest request) {
		MatchResponse response = matchService.createMatch(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/{matchId}/cancel")
	public ResponseEntity<CancelMatchResponse> cancelMatch(@PathVariable Long matchId) {
		return ResponseEntity.ok(matchAdminService.cancelMatch(matchId));
	}
}
