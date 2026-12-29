package com.reservehub.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.reservehub.entity.Users;
import com.reservehub.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) {

		String[] details = username.split("\\|", 2);

		String email = details[0];
		Integer organizationId = Integer.parseInt(details[1]);

		Users user = userRepository.findByEmailAndOrganizationId(email, organizationId)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return org.springframework.security.core.userdetails.User.withUsername(username).password(user.getPassword())
				.authorities("ROLE_" + user.getRole().name()).disabled(!user.getIsActive()).build();
	}

}