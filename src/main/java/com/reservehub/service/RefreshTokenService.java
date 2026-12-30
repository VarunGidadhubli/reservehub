package com.reservehub.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.entity.RefreshToken;
import com.reservehub.entity.Users;
import com.reservehub.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

	private static final long REFRESH_TOKEN_EXPIRY_DAYS = 7;

	private final RefreshTokenRepository refreshTokenRepository;
	private final SecureRandom secureRandom = new SecureRandom();

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
		this.refreshTokenRepository = refreshTokenRepository;
	}

	@Transactional
	public String createRefreshToken(Users user) {

		// Generate original refresh token
		byte[] randomBytes = new byte[32];
		secureRandom.nextBytes(randomBytes);

		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

		// Hash the refresh token
		String tokenHash = hashToken(rawToken);

		// Create database entity
		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setUser(user);
		refreshToken.setToken(tokenHash);
		refreshToken.setExpiresAt(LocalDateTime.now().plusDays(REFRESH_TOKEN_EXPIRY_DAYS));
		refreshToken.setRevoked(false);

		refreshTokenRepository.save(refreshToken);

		// Return original token, not the hash
		return rawToken;
	}

	@Transactional
	public RefreshTokenRotationResult rotateRefreshToken(String rawToken) {

		String tokenHash = hashToken(rawToken);

		RefreshToken existingToken = refreshTokenRepository.findByToken(tokenHash)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

		// Validate token
		if (existingToken.isRevoked() || !existingToken.getExpiresAt().isAfter(LocalDateTime.now())
				|| !existingToken.getUser().getIsActive()) {

			throw new BadCredentialsException("Invalid refresh token");
		}

		// Get the user associated with the old token
		Users user = existingToken.getUser();

		// Revoke the old token
		existingToken.setRevoked(true);

		// Generate a replacement token
		String newRefreshToken = createRefreshToken(user);

		return new RefreshTokenRotationResult(user, newRefreshToken);
	}

	@Transactional
	public void revokeRefreshToken(String rawToken) {

		String tokenHash = hashToken(rawToken);

		RefreshToken refreshToken = refreshTokenRepository.findByToken(tokenHash)
				.orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

		refreshToken.setRevoked(true);

		refreshTokenRepository.save(refreshToken);
	}

	private String hashToken(String token) {

		try {
			MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

			byte[] hash = messageDigest.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (Exception e) {
			throw new IllegalStateException("Unable to hash refresh token", e);
		}
	}
}