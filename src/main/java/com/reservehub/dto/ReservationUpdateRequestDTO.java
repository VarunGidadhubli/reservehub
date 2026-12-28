package com.reservehub.dto;

import com.reservehub.enums.ReservationStatus;

import jakarta.validation.constraints.NotNull;

public class ReservationUpdateRequestDTO {

	@NotNull
	private Integer reservationId;

	@NotNull
	private ReservationStatus status;

	public Integer getReservationId() {
		return reservationId;
	}

	public ReservationUpdateRequestDTO() {

	}

	public ReservationUpdateRequestDTO(@NotNull Integer reservationId, @NotNull ReservationStatus status) {
		this.reservationId = reservationId;
		this.status = status;
	}

	public void setReservationId(Integer reservationId) {
		this.reservationId = reservationId;
	}

	public ReservationStatus getStatus() {
		return status;
	}

	public void setStatus(ReservationStatus status) {
		this.status = status;
	}
}