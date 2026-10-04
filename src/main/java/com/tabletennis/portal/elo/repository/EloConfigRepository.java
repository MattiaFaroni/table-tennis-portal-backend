package com.tabletennis.portal.elo.repository;

import com.tabletennis.portal.elo.entity.EloConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EloConfigRepository extends JpaRepository<EloConfig, Long> {

	Optional<EloConfig> findFirstByOrderByUpdatedAtDesc();
}
