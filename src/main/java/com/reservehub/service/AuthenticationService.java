package com.reservehub.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

	private final AuthenticationManager authenticationManager;

	public AuthenticationService(AuthenticationManager authenticationManager) {
		this.authenticationManager = authenticationManager;
	}

	public Authentication authenticateRequest(String email, String password) {
		Authentication authenticatedObject = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(email, password));
		return authenticatedObject;
	}
}