package com.reservehub.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

	@Query("""
		    SELECT COUNT(r) > 0
		    FROM Reservation r
		    WHERE r.room.id = :roomId
		      AND r.organization.id = :organizationId
		      AND r.startTime < :endTime
		      AND r.endTime > :startTime
		      AND (r.status = 'CONFIRMED'
		           OR (r.status = 'PENDING' AND r.expiresAt > :now))
		""")
		boolean existsOverlappingReservation(
		    Integer roomId,
		    Integer organizationId,
		    LocalDateTime startTime,
		    LocalDateTime endTime,
		    LocalDateTime now
		);
}