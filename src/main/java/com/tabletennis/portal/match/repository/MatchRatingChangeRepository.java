package com.tabletennis.portal.match.repository;

import com.tabletennis.portal.match.entity.MatchRatingChange;
import com.tabletennis.portal.match.entity.MatchStatus;
import com.tabletennis.portal.match.entity.MatchType;
import com.tabletennis.portal.user.entity.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRatingChangeRepository extends JpaRepository<MatchRatingChange, Long> {

	@Query("""
			select rc
			from MatchRatingChange rc
			where rc.user = :user
			and rc.match.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			and (:type is null or rc.matchType = :type)
			order by rc.match.playedAt desc, rc.match.id desc
			""")
	Page<MatchRatingChange> findRatingHistoryByUser(
			@Param("user") User user, @Param("type") MatchType type, Pageable pageable);

	@Query("""
			select
				rc.ratingAfter as peakRating,
				rc.match.id as matchId,
				rc.match.playedAt as playedAt
			from MatchRatingChange rc
			where rc.user = :user
			and rc.matchType = :type
			and rc.match.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			order by rc.ratingAfter desc, rc.match.playedAt asc, rc.match.id asc
			""")
	Page<PeakRatingProjection> findPeakRatingByUserAndType(
			@Param("user") User user, @Param("type") MatchType type, Pageable pageable);

	@Query("""
			select
				rc.match.id as matchId,
				rc.match.playedAt as playedAt,
				rc.ratingAfter as ratingAfter
			from MatchRatingChange rc
			where rc.user = :user
			and rc.matchType = :type
			and rc.match.status = com.tabletennis.portal.match.entity.MatchStatus.COMPLETED
			order by rc.match.playedAt asc, rc.match.id asc
			""")
	List<RatingChartPointProjection> findRatingChartPointsByUserAndType(
			@Param("user") User user, @Param("type") MatchType type);

	Optional<MatchRatingChange> findByMatchIdAndUserId(Long matchId, Long userId);

	@SuppressWarnings("UnusedReturnValue")
	@Modifying
	@Query("""
		delete from MatchRatingChange mrc
		where mrc.match.id = :matchId
	""")
	int deleteByMatchId(@Param("matchId") Long matchId);

	@Query("""
	select mrc
	from MatchRatingChange mrc
	join mrc.match m
	where mrc.user.id = :userId
	and m.type = :matchType
	and m.status = :status
	and (
		m.playedAt < :playedAt
		or (m.playedAt = :playedAt and m.id < :matchId)
	)
	order by m.playedAt desc, m.id desc, mrc.id desc
""")
	List<MatchRatingChange> findLastBefore(
			@Param("userId") Long userId,
			@Param("matchType") MatchType matchType,
			@Param("status") MatchStatus status,
			@Param("playedAt") Instant playedAt,
			@Param("matchId") Long matchId);
}
