package com.reservehub.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Reservation;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

	@Query(value = """
		    SELECT COUNT(*) > 0
		    FROM reservations
		    WHERE room_id = :roomId
		      AND organization_id = :organizationId
		      AND start_time < :endTime
		      AND end_time > :startTime
		      AND (
		          status = 'CONFIRMED'
		          OR (status = 'PENDING' AND expires_at > :now)
		      )
		    """, nativeQuery = true)
		boolean existsOverlappingReservation(
		    Integer roomId,
		    Integer organizationId,
		    LocalDateTime startTime,
		    LocalDateTime endTime,
		    LocalDateTime now
		);
}