package com.tabletennis.portal.security.userdetails;

import com.tabletennis.portal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@NullMarked
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	/**
	 * Loads the user details for a given username.
	 * @param username the username used to find the user details
	 * @return the user details for the user with the specified username
	 * @throws UsernameNotFoundException if no user is found with the given username
	 */
	@Override
	public UserDetails loadUserByUsername(String username) {
		return userRepository
				.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
	}
}
