package com.reservehub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.reservehub.dto.OrganizationCreateRequestDTO;
import com.reservehub.dto.OrganizationCreateResponseDTO;
import com.reservehub.dto.OrganizationUpdateRequestDTO;
import com.reservehub.service.OrganizationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/organization/")
public class OrganizationController {

	private OrganizationService organizationService;

	public OrganizationController(OrganizationService organizationService) {
		this.organizationService = organizationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrganizationCreateResponseDTO createOrganization(
			@Valid @RequestBody OrganizationCreateRequestDTO organizationCreateRequestDTO) {

		return organizationService.createOrganization(organizationCreateRequestDTO);
	}

	@GetMapping("/{id}")
	public OrganizationCreateResponseDTO getOrganizationById(@PathVariable Integer id) {
		return organizationService.getOrganizationById(id);
	}

	@PutMapping("/{id}")
	public OrganizationCreateResponseDTO updateOrganization(@PathVariable Integer id,
			@Valid @RequestBody OrganizationUpdateRequestDTO organizationUpdateRequestDTO) {

		return organizationService.updateOrganization(id, organizationUpdateRequestDTO);
	}
}