package com.reservehub.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Users;

@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {

	Optional<Users> findByEmail(String username);

	Optional<Users> findByEmailAndOrganization_Id(String email, Integer organizationId);

	Optional<Users> findByIdAndOrganization_Id(Integer userId, Integer organizationId);

	Boolean existsByEmailAndOrganization_Id(String email, Integer organizationId);

	Boolean existsByEmailAndOrganization_IdAndIdNot(String email, Integer organizationId, Integer userId);

	Optional<Users> findByEmailAndOrganizationId(String email, Integer organizationId);
}