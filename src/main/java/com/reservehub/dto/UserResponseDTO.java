package com.reservehub.dto;

import com.reservehub.enums.RoleEnum;

public class UserResponseDTO {

	private Integer id;
	private String name;
	private String email;
	private Integer organizationId;
	private RoleEnum role;

	public UserResponseDTO() {

	}

	public UserResponseDTO(Integer id, String name, String email, Integer organizationId, RoleEnum role) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.organizationId = organizationId;
		this.role = role;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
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

	public Integer getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Integer organizationId) {
		this.organizationId = organizationId;
	}

	public RoleEnum getRole() {
		return role;
	}

	public void setRole(RoleEnum role) {
		this.role = role;
	}

}