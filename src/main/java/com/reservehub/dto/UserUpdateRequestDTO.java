package com.reservehub.dto;

import com.reservehub.enums.RoleEnum;

public class UserUpdateRequestDTO {

	private String name;
	private String email;
	private String password;
	private RoleEnum role;
	private Integer organizationId;

	public UserUpdateRequestDTO() {
	}

	public UserUpdateRequestDTO(String name, String email, String password, RoleEnum role, Integer organizationId) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.role = role;
		this.organizationId = organizationId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public RoleEnum getRole() {
		return role;
	}

	public void setRole(RoleEnum role) {
		this.role = role;
	}

	public Integer getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Integer organizationId) {
		this.organizationId = organizationId;
	}
}