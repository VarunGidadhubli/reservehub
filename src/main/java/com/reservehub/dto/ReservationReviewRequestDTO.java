package com.reservehub.dto;

import com.reservehub.enums.ReservationStatus;

import jakarta.validation.constraints.NotNull;

public class ReservationReviewRequestDTO {

    @NotNull
    private Integer reservationId;

    @NotNull
    private ReservationStatus status;

}