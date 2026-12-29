package com.reservehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class LoginRequestDTO {

	@NotBlank
	@Email
	private String email;

	@NotBlank
	private String password;

	@NotNull
	private Integer organizationId;

	public LoginRequestDTO() {

	}

	public LoginRequestDTO(String email, String password, Integer organizationId) {
		this.email = email;
		this.password = password;
		this.organizationId = organizationId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Integer getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Integer organizationId) {
		this.organizationId = organizationId;
	}

}