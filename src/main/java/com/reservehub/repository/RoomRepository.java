package com.reservehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Room;

import jakarta.persistence.LockModeType;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

	Optional<Room> findByIdAndOrganization_Id(Integer roomId, Integer organizationId);

	List<Room> findByOrganization_IdAndOrganizationLocation_IdIn(Integer organizationId, List<Integer> locationIds);

	Optional<Room> findByIdAndOrganization_IdAndOrganizationLocation_Id(Integer roomId, Integer organizationId, Integer locationId);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT r FROM Room r WHERE r.id = :roomId AND r.organization.id = :organizationId")
	Optional<Room> findByIdAndOrganizationIdForUpdate(Integer roomId, Integer organizationId);
}