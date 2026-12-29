package com.reservehub.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.reservehub.dto.ReservationCreateRequestDTO;
import com.reservehub.dto.ReservationCreateResponseDTO;
import com.reservehub.dto.ReservationUpdateRequestDTO;
import com.reservehub.service.ReservationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

	private final ReservationService reservationService;

	public ReservationController(ReservationService reservationService) {
		this.reservationService = reservationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReservationCreateResponseDTO createReservation(@Valid @RequestBody ReservationCreateRequestDTO requestDTO) {

		ReservationCreateResponseDTO reservationCreateResponseDTO = reservationService.createResponseDTO(requestDTO);
		return reservationCreateResponseDTO;
	}

	@PutMapping
	public ReservationCreateResponseDTO updateReservation(@Valid @RequestBody ReservationUpdateRequestDTO requestDTO) {

		ReservationCreateResponseDTO reservationCreateResponseDTO = reservationService.updateReservation(requestDTO);
		return reservationCreateResponseDTO;
	}

	@PatchMapping("/{reservationId}/cancel")
	public String cancelReservation(@PathVariable Integer reservationId) {

		return reservationService.cancelReservation(reservationId);
	}
}