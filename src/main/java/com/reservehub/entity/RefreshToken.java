package com.reservehub.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private Users user;

	@Column
	private String token;

	@Column(name = "expires_at")
	private LocalDateTime expiresAt;

	@Column
	private boolean revoked;

	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	public RefreshToken() {
	}

	public RefreshToken(Integer id, Users user, String token, LocalDateTime expiresAt, boolean revoked,
			LocalDateTime createdAt) {
		this.id = id;
		this.user = user;
		this.token = token;
		this.expiresAt = expiresAt;
		this.revoked = revoked;
		this.createdAt = createdAt;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Users getUser() {
		return user;
	}

	public void setUser(Users user) {
		this.user = user;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}

	public boolean isRevoked() {
		return revoked;
	}

	public void setRevoked(boolean revoked) {
		this.revoked = revoked;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

}