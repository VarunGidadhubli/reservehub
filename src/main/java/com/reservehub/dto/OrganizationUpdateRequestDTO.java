package com.reservehub.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public class OrganizationUpdateRequestDTO {

	@NotBlank
	private String name;

	@NotBlank
	@Email
	private String email;

	@NotEmpty
	@Valid
	private List<OrganizationLocationUpdateRequestDTO> locations;

	public OrganizationUpdateRequestDTO() {

	}

	public OrganizationUpdateRequestDTO(String name, String email,
			List<OrganizationLocationUpdateRequestDTO> locations) {
		this.name = name;
		this.email = email;
		this.locations = locations;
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

	public List<OrganizationLocationUpdateRequestDTO> getLocations() {
		return locations;
	}

	public void setLocations(List<OrganizationLocationUpdateRequestDTO> locations) {
		this.locations = locations;
	}

}