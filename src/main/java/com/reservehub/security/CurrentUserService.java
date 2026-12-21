package com.reservehub.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

	public UserPrincipal getCurrentUser() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal)) {
			throw new AuthenticationCredentialsNotFoundException("Authenticated user is required");
		}

		return (UserPrincipal) authentication.getPrincipal();
	}

	public Integer getCurrentUserId() {
		return getCurrentUser().userId();
	}

	public Integer getCurrentOrganizationId() {
		return getCurrentUser().organizationId();
	}
}