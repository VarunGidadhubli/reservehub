package com.reservehub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Organization;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Integer> {

}