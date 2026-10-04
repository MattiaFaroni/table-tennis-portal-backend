package com.tabletennis.portal.user.service;

import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WeeklyRankService {

	private final UserRepository userRepository;

	/**
	 * Initializes weekly ranks for users if they are missing.
	 * @return true if the weekly ranks were initialized, false if no initialization was needed
	 */
	@SuppressWarnings("UnusedReturnValue")
	@Transactional
	public boolean initializeWeeklyRanksIfMissing() {
		boolean hasNullSingle = userRepository.existsByWeeklySingleRankIsNull();
		boolean hasNullDouble = userRepository.existsByWeeklyDoubleRankIsNull();

		if (!hasNullSingle && !hasNullDouble) {
			return false;
		}

		snapshotWeeklyRanks();
		return true;
	}

	/**
	 * Updates the weekly ranks for all users based on their Elo scores.
	 */
	@Transactional
	public void snapshotWeeklyRanks() {
		userRepository.updateWeeklySingleRanks();
		userRepository.updateWeeklyDoubleRanks();
	}
}
