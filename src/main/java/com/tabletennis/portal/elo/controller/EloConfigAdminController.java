package com.tabletennis.portal.elo.controller;

import com.tabletennis.portal.elo.dto.EloConfigResponse;
import com.tabletennis.portal.elo.dto.UpdateEloConfigRequest;
import com.tabletennis.portal.elo.service.EloConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/elo-config")
@RequiredArgsConstructor
public class EloConfigAdminController {

	private final EloConfigService eloConfigService;

	@GetMapping
	public ResponseEntity<EloConfigResponse> getCurrentConfig() {
		return ResponseEntity.ok(eloConfigService.getCurrentConfig());
	}

	@PutMapping
	public ResponseEntity<EloConfigResponse> updateConfig(@Valid @RequestBody UpdateEloConfigRequest request) {
		return ResponseEntity.ok(eloConfigService.updateConfig(request));
	}
}
