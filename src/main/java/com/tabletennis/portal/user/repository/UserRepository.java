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

	List<User> findAllByOrderBySingleEloDescUsernameAsc(Pageable pageable);

	List<User> findAllByOrderByDoubleEloDescUsernameAsc(Pageable pageable);

	@Query(value = """
			select
				u.id as userId,
				u.username as username,
				u.avatar as avatar,
				u.singleElo as rating,
				u.weeklySingleRank as weeklySingleRank,
				u.weeklyDoubleRank as weeklyDoubleRank,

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
			update users u
			set weekly_single_rank = ranked.rank
			from (
				select id, row_number() over (order by single_elo desc, username) as rank
				from users
			) ranked
			where u.id = ranked.id
			""", nativeQuery = true)
	void updateWeeklySingleRanks();

	@Modifying(clearAutomatically = true)
	@Query(value = """
			update users u
			set weekly_double_rank = ranked.rank
			from (
				select id, row_number() over (order by double_elo desc, username) as rank
				from users
			) ranked
			where u.id = ranked.id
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

	boolean existsByWeeklySingleRankIsNull();

	boolean existsByWeeklyDoubleRankIsNull();
}
