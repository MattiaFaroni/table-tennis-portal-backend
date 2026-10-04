package com.tabletennis.portal.match.entity;

import com.tabletennis.portal.user.entity.User;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Entity
@Table(
		name = "match_rating_changes",
		uniqueConstraints = {
			@UniqueConstraint(
					name = "uk_match_rating_change_match_user",
					columnNames = {"match_id", "user_id"})
		})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchRatingChange {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_id", nullable = false)
	private Match match;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MatchType matchType;

	@Column(nullable = false)
	private int ratingBefore;

	@Column(nullable = false)
	private int ratingAfter;

	@Column(nullable = false)
	private int ratingDelta;

	@Column(nullable = false)
	private boolean winner;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@PrePersist
	protected void onCreate() {
		this.createdAt = Instant.now();
	}
}
