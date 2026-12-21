package com.reservehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.OrganizationLocation;

@Repository
public interface OrganizationLocationRepository extends JpaRepository<OrganizationLocation, Integer> {

	List<OrganizationLocation> findByOrganization_Id(Integer organizationId);
	Optional<OrganizationLocation> findByIdAndOrganization_Id(Integer locationId, Integer organizationId);
}