package com.tabletennis.portal.user.repository;

import com.tabletennis.portal.user.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

	Page<User> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	List<User> findAllByEnabledTrueOrderBySingleEloDescUsernameAsc(Pageable pageable);

	List<User> findAllByEnabledTrueOrderByDoubleEloDescUsernameAsc(Pageable pageable);

	@Query(value = """
			select
				u.id as userId,
				u.username as username,
				u.avatar as avatar,
				u.singleElo as rating,
				u.weeklySingleRank as weeklySingleRank,
				u.weeklyDoubleRank as weeklyDoubleRank,
				(
					select count(ahead)
					from User ahead
					where ahead.enabled = true
					and (ahead.singleElo > u.singleElo
					or (ahead.singleElo = u.singleElo and ahead.username <= u.username))
				) as currentRank,
				(
					select count(ahead) + 1
					from User ahead
					where ahead.enabled = true
					and ahead.weeklySingleRank is not null
					and ahead.weeklySingleRank < u.weeklySingleRank
				) as previousRank,

				(
					select count(distinct wonMatch.id)
					from MatchParticipant wonParticipant
					join wonParticipant.match wonMatch
					where wonParticipant.user = u
					and wonMatch.type = com.tabletennis.portal.match.entity.MatchType.SINGLE
					and wonMatch.status <> com.tabletennis.portal.match.entity.MatchStatus.CANCELLED
					and wonParticipant.teamSide = wonMatch.winner
				) as matchesWon,

				(
					select count(distinct lostMatch.id)
					from MatchParticipant lostParticipant
					join lostParticipant.match lostMatch
					where lostParticipant.user = u
					and lostMatch.type = com.tabletennis.portal.match.entity.MatchType.SINGLE
					and lostMatch.status <> com.tabletennis.portal.match.entity.MatchStatus.CANCELLED
					and lostParticipant.teamSide <> lostMatch.winner
				) as matchesLost

			from User u
			where u.enabled = true
			order by u.singleElo desc, u.username asc
			""", countQuery = """
			select count(u)
			from User u
			where u.enabled = true
			""")
	Page<LeaderboardUserProjection> findSingleLeaderboard(Pageable pageable);

	@Query(value = """
			select
				u.id as userId,
				u.username as username,
				u.avatar as avatar,
				u.doubleElo as rating,
				u.weeklySingleRank as weeklySingleRank,
				u.weeklyDoubleRank as weeklyDoubleRank,
				(
					select count(ahead)
					from User ahead
					where ahead.enabled = true
					and (ahead.doubleElo > u.doubleElo
					or (ahead.doubleElo = u.doubleElo and ahead.username <= u.username))
				) as currentRank,
				(
					select count(ahead) + 1
					from User ahead
					where ahead.enabled = true
					and ahead.weeklyDoubleRank is not null
					and ahead.weeklyDoubleRank < u.weeklyDoubleRank
				) as previousRank,

				(
					select count(distinct wonMatch.id)
					from MatchParticipant wonParticipant
					join wonParticipant.match wonMatch
					where wonParticipant.user = u
					and wonMatch.type = com.tabletennis.portal.match.entity.MatchType.DOUBLE
					and wonMatch.status <> com.tabletennis.portal.match.entity.MatchStatus.CANCELLED
					and wonParticipant.teamSide = wonMatch.winner
				) as matchesWon,

				(
					select count(distinct lostMatch.id)
					from MatchParticipant lostParticipant
					join lostParticipant.match lostMatch
					where lostParticipant.user = u
					and lostMatch.type = com.tabletennis.portal.match.entity.MatchType.DOUBLE
					and lostMatch.status <> com.tabletennis.portal.match.entity.MatchStatus.CANCELLED
					and lostParticipant.teamSide <> lostMatch.winner
				) as matchesLost

			from User u
			where u.enabled = true
			order by u.doubleElo desc, u.username asc
			""", countQuery = """
			select count(u)
			from User u
			where u.enabled = true
			""")
	Page<LeaderboardUserProjection> findDoubleLeaderboard(Pageable pageable);

	@Modifying(clearAutomatically = true)
	@Query(value = """
			with active_ranks as (
				select id, row_number() over (order by single_elo desc, username) as rank
				from users
				where enabled = true
			), all_ranks as (
				select all_users.id, active_ranks.rank
				from users all_users
				left join active_ranks on active_ranks.id = all_users.id
			)
			update users u
			set weekly_single_rank = all_ranks.rank
			from all_ranks
			where u.id = all_ranks.id
			""", nativeQuery = true)
	void updateWeeklySingleRanks();

	@Modifying(clearAutomatically = true)
	@Query(value = """
			with active_ranks as (
				select id, row_number() over (order by double_elo desc, username) as rank
				from users
				where enabled = true
			), all_ranks as (
				select all_users.id, active_ranks.rank
				from users all_users
				left join active_ranks on active_ranks.id = all_users.id
			)
			update users u
			set weekly_double_rank = all_ranks.rank
			from all_ranks
			where u.id = all_ranks.id
			""", nativeQuery = true)
	void updateWeeklyDoubleRanks();

	@Query("""
			select count(u)
			from User u
			where u.enabled = true
			and (
				u.singleElo > :rating
				or (u.singleElo = :rating and u.username < :username)
			)
			""")
	long countUsersAheadOfUserInSingle(@Param("rating") Double rating, @Param("username") String username);

	@Query("""
			select count(u)
			from User u
			where u.enabled = true
			and (
				u.doubleElo > :rating
				or (u.doubleElo = :rating and u.username < :username)
			)
			""")
	long countUsersAheadOfUserInDouble(@Param("rating") Double rating, @Param("username") String username);

	Page<User> findByEnabledFalse(Pageable pageable);

	Page<User> findByEnabledFalseAndUsernameContainingIgnoreCase(String username, Pageable pageable);

	boolean existsByEnabledTrueAndWeeklySingleRankIsNull();

	boolean existsByEnabledTrueAndWeeklyDoubleRankIsNull();
}
