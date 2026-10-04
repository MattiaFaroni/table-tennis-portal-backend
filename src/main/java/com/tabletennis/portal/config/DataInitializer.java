package com.tabletennis.portal.config;

import com.tabletennis.portal.user.entity.Role;
import com.tabletennis.portal.user.entity.User;
import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AdminProperties adminProperties;

	@EventListener(ApplicationReadyEvent.class)
	public void seedAdminUser() {
		if (userRepository.existsByUsername(adminProperties.username())) {
			return;
		}

		User admin = User.builder()
				.username(adminProperties.username())
				.password(passwordEncoder.encode(adminProperties.password()))
				.role(Role.ADMIN)
				.firstLogin(true)
				.build();

		userRepository.save(admin);
	}
}
