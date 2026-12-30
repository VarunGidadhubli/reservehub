package com.reservehub.scheduler;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.reservehub.repository.ReservationRepository;

@Component
public class ReservationExpiryScheduler {

	private final ReservationRepository reservationRepository;

	public ReservationExpiryScheduler(ReservationRepository reservationRepository) {
		this.reservationRepository = reservationRepository;
	}

	@Scheduled(fixedRate = 60000)
	@Transactional
	public void expireReservations() {

		int expiredCount = reservationRepository.expirePendingReservations(LocalDateTime.now());

		if (expiredCount > 0) {
			System.out.println(expiredCount + " reservations expired");
		}
	}
}