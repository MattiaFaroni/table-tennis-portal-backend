package com.tabletennis.portal.match.repository;

import com.tabletennis.portal.match.entity.Match;
import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.user.entity.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRepository extends JpaRepository<Match, Long> {

	@Override
	@NullMarked
	@EntityGraph(
			attributePaths = {"eloConfig", "participants", "participants.user", "ratingChanges", "ratingChanges.user"})
	Optional<Match> findById(Long id);

	@EntityGraph(attributePaths = {"eloConfig", "participants", "participants.user"})
	@Query("""
			select distinct m
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and (:type is null or m.type = :type)
			and (
					:winner is null
					or (:winner = true and m.winner = p.teamSide)
					or (:winner = false and m.winner <> p.teamSide)
				)
			order by m.playedAt desc, m.id desc
			""")
	Page<Match> findMyMatches(
			@Param("user") User user,
			@Param("type") MatchType type,
			@Param("winner") Boolean winner,
			Pageable pageable);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			""")
	long countMatchesByUser(@Param("user") User user);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.type = :type
			""")
	long countMatchesByUserAndType(@Param("user") User user, @Param("type") MatchType type);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.winner = p.teamSide
			""")
	long countWinsByUser(@Param("user") User user);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.type = :type
			and m.winner = p.teamSide
			""")
	long countWinsByUserAndType(@Param("user") User user, @Param("type") MatchType type);

	@EntityGraph(attributePaths = {"participants", "participants.user"})
	@Query("""
			select distinct m
			from Match m
			join m.participants p
			where p.user = :user
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			order by m.playedAt desc, m.id desc
			""")
	Page<Match> findRecentMatchesByUser(@Param("user") User user, Pageable pageable);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p1
			join m.participants p2
			where p1.user.id = :userId
			and p2.user.id = :opponentId
			and p1.user.id <> p2.user.id
			and p1.teamSide <> p2.teamSide
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			""")
	long countHeadToHeadMatches(@Param("userId") Long userId, @Param("opponentId") Long opponentId);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p1
			join m.participants p2
			where p1.user.id = :userId
			and p2.user.id = :opponentId
			and p1.user.id <> p2.user.id
			and p1.teamSide <> p2.teamSide
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.winner = p1.teamSide
			""")
	long countHeadToHeadWins(@Param("userId") Long userId, @Param("opponentId") Long opponentId);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p1
			join m.participants p2
			where p1.user.id = :userId
			and p2.user.id = :opponentId
			and p1.user.id <> p2.user.id
			and p1.teamSide <> p2.teamSide
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.type = :type
			""")
	long countHeadToHeadMatchesByType(
			@Param("userId") Long userId, @Param("opponentId") Long opponentId, @Param("type") MatchType type);

	@Query("""
			select count(distinct m.id)
			from Match m
			join m.participants p1
			join m.participants p2
			where p1.user.id = :userId
			and p2.user.id = :opponentId
			and p1.user.id <> p2.user.id
			and p1.teamSide <> p2.teamSide
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and m.type = :type
			and m.winner = p1.teamSide
			""")
	long countHeadToHeadWinsByType(
			@Param("userId") Long userId, @Param("opponentId") Long opponentId, @Param("type") MatchType type);

	@EntityGraph(attributePaths = {"participants", "participants.user"})
	@Query("""
			select distinct m
			from Match m
			join m.participants p1
			join m.participants p2
			where p1.user.id = :userId
			and p2.user.id = :opponentId
			and p1.user.id <> p2.user.id
			and p1.teamSide <> p2.teamSide
			and m.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			order by m.playedAt desc, m.id desc
			""")
	Page<Match> findRecentHeadToHeadMatches(
			@Param("userId") Long userId, @Param("opponentId") Long opponentId, Pageable pageable);

	@Query(value = """
		SELECT DISTINCT m
		FROM Match m
		WHERE m.status <> :excludedStatus

		AND (
			:userId IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchParticipant mpUser
				WHERE mpUser.match = m
				AND mpUser.user.id = :userId
			)
		)

		AND (
			:opponentId IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchParticipant mpOpponent
				WHERE mpOpponent.match = m
				AND mpOpponent.user.id = :opponentId
			)
		)

		AND (
			:type IS NULL
			OR m.type = :type
		)

		AND (
			:winner IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchRatingChange rc
				WHERE rc.match = m
				AND rc.user.id = :userId
				AND rc.winner = :winner
			)
		)

		ORDER BY m.playedAt DESC, m.id DESC
		""", countQuery = """
		SELECT COUNT(DISTINCT m)
		FROM Match m
		WHERE m.status <> :excludedStatus

		AND (
			:userId IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchParticipant mpUser
				WHERE mpUser.match = m
				AND mpUser.user.id = :userId
			)
		)

		AND (
			:opponentId IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchParticipant mpOpponent
				WHERE mpOpponent.match = m
				AND mpOpponent.user.id = :opponentId
			)
		)

		AND (
			:type IS NULL
			OR m.type = :type
		)

		AND (
			:winner IS NULL
			OR EXISTS (
				SELECT 1
				FROM MatchRatingChange rc
				WHERE rc.match = m
				AND rc.user.id = :userId
				AND rc.winner = :winner
			)
		)
		""")
	Page<Match> findAllActiveMatches(
			@Param("userId") Long userId,
			@Param("opponentId") Long opponentId,
			@Param("type") MatchType type,
			@Param("winner") Boolean winner,
			@Param("excludedStatus") MatchStatus excludedStatus,
			Pageable pageable);

	@Query("""
				select distinct m
				from Match m
				join fetch m.participants p
				join fetch p.user
				join fetch m.eloConfig
				where m.status = :status
				and m.type = :type
				and (
					m.playedAt > :playedAt
					or (m.playedAt = :playedAt and m.id > :matchId)
				)
				order by m.playedAt asc, m.id asc
			""")
	List<Match> findMatchesAfter(
			@Param("status") MatchStatus status,
			@Param("type") MatchType type,
			@Param("playedAt") Instant playedAt,
			@Param("matchId") Long matchId);
}
