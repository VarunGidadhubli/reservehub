package com.reservehub.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.dto.LoginRequestDTO;
import com.reservehub.dto.LoginResponseDTO;
import com.reservehub.entity.Users;
import com.reservehub.repository.UserRepository;
import com.reservehub.security.JWTUtil;

@Service
public class LoginService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JWTUtil jwtUtil;
	private final RefreshTokenService refreshTokenService;

	public LoginService(AuthenticationManager authenticationManager, UserRepository userRepository, JWTUtil jwtUtil,
			RefreshTokenService refreshTokenService) {

		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.jwtUtil = jwtUtil;
		this.refreshTokenService = refreshTokenService;
	}

	public LoginResponseDTO login(LoginRequestDTO requestDTO) {

		String username = requestDTO.getEmail() + "|" + requestDTO.getOrganizationId();

		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, requestDTO.getPassword()));

		Users user = userRepository.findByEmailAndOrganizationId(requestDTO.getEmail(), requestDTO.getOrganizationId())
				.orElseThrow(() -> new RuntimeException("User not found"));

		String accessToken = jwtUtil.generateToken(user.getId(), user.getOrganization().getId(), user.getRole().name());

		String refreshToken = refreshTokenService.createRefreshToken(user);

		return new LoginResponseDTO(accessToken, refreshToken, "Bearer");
	}

	@Transactional
	public LoginResponseDTO refreshToken(String rawToken) {

		// Validate old token and generate a replacement
		RefreshTokenRotationResult result = refreshTokenService.rotateRefreshToken(rawToken);

		// Retrieve user associated with the validated token
		Users user = result.user();

		// Generate a new access token
		String accessToken = jwtUtil.generateToken(user.getId(), user.getOrganization().getId(), user.getRole().name());

		// Return both new tokens
		return new LoginResponseDTO(accessToken, result.refreshToken(), "Bearer");
	}
	
	@Transactional
	public void logout(String rawToken) {
	    refreshTokenService.revokeRefreshToken(rawToken);
	}

}