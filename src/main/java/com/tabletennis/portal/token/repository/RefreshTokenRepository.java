package com.tabletennis.portal.token.repository;

import com.tabletennis.portal.token.entity.RefreshToken;
import com.tabletennis.portal.user.entity.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	@EntityGraph(attributePaths = "user")
	Optional<RefreshToken> findByToken(String token);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@EntityGraph(attributePaths = "user")
	@Query("SELECT r FROM RefreshToken r WHERE r.token = :token")
	Optional<RefreshToken> findByTokenForUpdate(@Param("token") String token);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.id = :id AND r.revoked = false")
	int revokeIfActive(@Param("id") Long id);

	@Modifying
	@Query("UPDATE RefreshToken r SET r.revoked = true WHERE r.user = :user AND r.revoked = false")
	void revokeAllByUser(@Param("user") User user);
}
