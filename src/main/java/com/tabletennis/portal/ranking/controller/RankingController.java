package com.tabletennis.portal.ranking.controller;

import com.tabletennis.portal.ranking.dto.RankingEntryResponse;
import com.tabletennis.portal.ranking.service.RankingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
public class RankingController {

	private final RankingService rankingService;

	@GetMapping("/single")
	public ResponseEntity<List<RankingEntryResponse>> getSingleRanking(@RequestParam(required = false) Integer limit) {
		return ResponseEntity.ok(rankingService.getSingleRanking(limit));
	}

	@GetMapping("/double")
	public ResponseEntity<List<RankingEntryResponse>> getDoubleRanking(@RequestParam(required = false) Integer limit) {
		return ResponseEntity.ok(rankingService.getDoubleRanking(limit));
	}
}
