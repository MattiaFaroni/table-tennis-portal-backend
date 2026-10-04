package com.tabletennis.portal.match.entity;

import com.tabletennis.portal.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
		name = "match_participants",
		uniqueConstraints = {
			@UniqueConstraint(
					name = "uk_match_user",
					columnNames = {"match_id", "user_id"})
		})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchParticipant {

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
	private TeamSide teamSide;

	@Column(nullable = false)
	private Integer teamPosition;
}
