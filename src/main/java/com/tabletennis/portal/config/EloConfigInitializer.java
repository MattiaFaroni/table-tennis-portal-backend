package com.tabletennis.portal.config;

import com.tabletennis.portal.elo.entity.EloConfig;
import com.tabletennis.portal.elo.repository.EloConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EloConfigInitializer {

	private final EloConfigRepository eloConfigRepository;

	@EventListener(ApplicationReadyEvent.class)
	public void seedDefaultEloConfig() {
		if (eloConfigRepository.findFirstByOrderByUpdatedAtDesc().isPresent()) {
			return;
		}

		EloConfig config =
				EloConfig.builder().singleKFactor(32).doubleKFactor(24).build();

		eloConfigRepository.save(config);
	}
}
