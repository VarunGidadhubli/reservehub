package com.reservehub.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JWTUtil {

	private final long EXPIRATION_TIME = 1000 * 60 * 60;
	private final SecretKey secretKey;

	public JWTUtil(@Value("${JWT_SECRET}") String key) {
		this.secretKey = Keys.hmacShaKeyFor(key.getBytes());
	}

	public String generateToken(Integer userId, Integer organizationId, String role) {

		Date date = new Date(System.currentTimeMillis());

		return Jwts.builder().subject(organizationId + ":" + userId).claim("organizationId", organizationId)
				.claim("role", role).issuedAt(date).expiration(new Date(date.getTime() + EXPIRATION_TIME))
				.signWith(secretKey).compact();
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);

			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	public Integer extractUserId(String token) {

		String subject = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getSubject();
		return Integer.parseInt(subject.split(":")[1]);
	}

	public Integer extractOrganizationId(String token) {

		return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("organizationId",
				Integer.class);

	}

	public String extractRole(String token) {

		return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().get("role",
				String.class);
	}
}