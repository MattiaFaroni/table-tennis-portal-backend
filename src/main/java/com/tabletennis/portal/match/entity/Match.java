package com.tabletennis.portal.match.entity;

import com.tabletennis.portal.elo.entity.EloConfig;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Table(name = "matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "elo_config_id", nullable = false)
	private EloConfig eloConfig;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MatchType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MatchStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TeamSide winner;

	@Column(nullable = false)
	private Instant playedAt;

	@Column(length = 500)
	private String notes;

	@OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	private List<MatchParticipant> participants = new ArrayList<>();

	@OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	private List<MatchRatingChange> ratingChanges = new ArrayList<>();

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "team_a_score", nullable = false)
	private int teamAScore;

	@Column(name = "team_b_score", nullable = false)
	private int teamBScore;

	@PrePersist
	protected void onCreate() {
		this.createdAt = Instant.now();
	}

	public void addParticipant(MatchParticipant participant) {
		participants.add(participant);
		participant.setMatch(this);
	}

	public void addRatingChange(MatchRatingChange ratingChange) {
		ratingChanges.add(ratingChange);
		ratingChange.setMatch(this);
	}
}
