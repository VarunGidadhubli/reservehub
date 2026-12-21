package com.reservehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

	Optional<Room> findByIdAndOrganizationId(Integer roomId, Integer organizationId);

	List<Room> findByOrganization_IdAndOrganizationLocation_IdIn(Integer organizationId, List<Integer> locationIds);

	Optional<Room> findByIdAndOrganization_IdAndOrganizationLocation_Id(Integer roomId, Integer organizationId, Integer locationId);
}