package com.tabletennis.portal.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class IndexInitializer {

	private final JdbcTemplate jdbcTemplate;

	@EventListener(ApplicationReadyEvent.class)
	public void createIndexes() {
		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_revoked
					ON refresh_tokens(user_id, revoked)
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_users_single_leaderboard
					ON users(single_elo DESC, username ASC)
					WHERE enabled = true
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_users_double_leaderboard
					ON users(double_elo DESC, username ASC)
					WHERE enabled = true
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_match_participants_user_match_team
					ON match_participants(user_id, match_id, team_side)
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_matches_status_played_at_id
					ON matches(status, played_at, id)
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_matches_status_type_played_at_id
					ON matches(status, type, played_at, id)
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_match_rating_changes_user_match
					ON match_rating_changes(user_id, match_id)
				""");

		jdbcTemplate.execute("""
					CREATE INDEX IF NOT EXISTS idx_match_rating_changes_user_type_peak
					ON match_rating_changes(user_id, match_type, rating_after DESC)
				""");
	}
}
