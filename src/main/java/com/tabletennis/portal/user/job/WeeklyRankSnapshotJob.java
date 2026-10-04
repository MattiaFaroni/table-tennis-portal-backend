package com.tabletennis.portal.user.job;

import com.tabletennis.portal.user.service.WeeklyRankService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WeeklyRankSnapshotJob {

	private final WeeklyRankService weeklyRankService;

	/**
	 * Initializes weekly ranks for users during application startup if they are missing.
	 */
	@EventListener(ApplicationReadyEvent.class)
	public void initWeeklyRanksOnStartup() {
		weeklyRankService.initializeWeeklyRanksIfMissing();
	}

	/**
	 * Scheduled task that creates a snapshot of weekly rankings for users.
	 */
	@Scheduled(cron = "0 0 0 * * MON")
	public void scheduleWeeklySnapshot() {
		weeklyRankService.snapshotWeeklyRanks();
	}
}
