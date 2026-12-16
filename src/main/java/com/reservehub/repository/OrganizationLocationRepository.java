package com.reservehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.OrganizationLocation;

@Repository
public interface OrganizationLocationRepository extends JpaRepository<OrganizationLocation, Integer> {

}