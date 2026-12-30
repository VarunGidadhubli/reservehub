package com.reservehub.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.reservehub.entity.Reservation;

import jakarta.persistence.LockModeType;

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
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query(value = """
	    SELECT *
	    FROM reservations
	    WHERE id = :reservationId
	      AND organization_id = :organizationId
	    FOR UPDATE
	    """, nativeQuery = true)
	Optional<Reservation> findByIdAndOrganizationIdForUpdate(
	    @Param("reservationId") Integer reservationId,
	    @Param("organizationId") Integer organizationId
	);
	
	@Modifying
	@Query(value = """
	        UPDATE reservations
	        SET status = 'EXPIRED'
	        WHERE status = 'PENDING'
	          AND expires_at <= :now
	        """, nativeQuery = true)
	int expirePendingReservations(@Param("now") LocalDateTime now);
}