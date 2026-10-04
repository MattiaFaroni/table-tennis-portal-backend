package com.tabletennis.portal.elo.service;

import com.tabletennis.portal.common.exception.ResourceNotFoundException;
import com.tabletennis.portal.elo.dto.EloConfigResponse;
import com.tabletennis.portal.elo.dto.UpdateEloConfigRequest;
import com.tabletennis.portal.elo.entity.EloConfig;
import com.tabletennis.portal.elo.repository.EloConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EloConfigService {

	private final EloConfigRepository eloConfigRepository;

	/**
	 * Retrieves the most recent Elo configuration.
	 * @return the latest Elo configuration as an {@link EloConfigResponse} object
	 */
	@Transactional(readOnly = true)
	@PreAuthorize("hasRole('ADMIN')")
	public EloConfigResponse getCurrentConfig() {
		EloConfig config = eloConfigRepository
				.findFirstByOrderByUpdatedAtDesc()
				.orElseThrow(() -> new ResourceNotFoundException("Elo configuration not found"));

		return toResponse(config);
	}

	/**
	 * Updates the Elo configuration with the provided values if they differ from the current configuration.
	 * @param request an {@link UpdateEloConfigRequest} containing the new single and double K factors
	 * @return an {@link EloConfigResponse} representing the updated Elo configuration
	 * @throws ResourceNotFoundException if no existing Elo configuration is found
	 */
	@Transactional
	@PreAuthorize("hasRole('ADMIN')")
	public EloConfigResponse updateConfig(UpdateEloConfigRequest request) {
		EloConfig currentConfig = eloConfigRepository
				.findFirstByOrderByUpdatedAtDesc()
				.orElseThrow(() -> new ResourceNotFoundException("Elo configuration not found"));

		boolean unchanged = currentConfig.getSingleKFactor().equals(request.singleKFactor())
				&& currentConfig.getDoubleKFactor().equals(request.doubleKFactor());

		if (unchanged) {
			return toResponse(currentConfig);
		}

		EloConfig newConfig = EloConfig.builder()
				.singleKFactor(request.singleKFactor())
				.doubleKFactor(request.doubleKFactor())
				.build();

		EloConfig saved = eloConfigRepository.save(newConfig);
		return toResponse(saved);
	}

	/**
	 * Converts an {@link EloConfig} entity to an {@link EloConfigResponse} DTO.
	 * @param config the {@link EloConfig} entity to be converted
	 * @return an {@link EloConfigResponse} containing the data from the provided {@link EloConfig} entity
	 */
	private EloConfigResponse toResponse(EloConfig config) {
		return new EloConfigResponse(
				config.getId(),
				config.getSingleKFactor(),
				config.getDoubleKFactor(),
				config.getCreatedAt(),
				config.getUpdatedAt());
	}
}
