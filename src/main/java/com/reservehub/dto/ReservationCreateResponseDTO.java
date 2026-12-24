package com.reservehub.dto;

import java.time.LocalDateTime;

import com.reservehub.enums.ReservationStatus;

public class ReservationCreateResponseDTO {

	private Integer reservationId;

	private Integer organizationId;

	private Integer roomId;

	private Integer userId;

	private LocalDateTime startTime;

	private LocalDateTime endTime;

	private ReservationStatus status;

	public ReservationCreateResponseDTO() {

	}

	public ReservationCreateResponseDTO(Integer reservationId, Integer organizationId, Integer roomId, Integer userId,
			LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status) {
		this.reservationId = reservationId;
		this.organizationId = organizationId;
		this.roomId = roomId;
		this.userId = userId;
		this.startTime = startTime;
		this.endTime = endTime;
		this.status = status;
	}

	public Integer getReservationId() {
		return reservationId;
	}

	public void setReservationId(Integer reservationId) {
		this.reservationId = reservationId;
	}

	public Integer getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Integer organizationId) {
		this.organizationId = organizationId;
	}

	public Integer getRoomId() {
		return roomId;
	}

	public void setRoomId(Integer roomId) {
		this.roomId = roomId;
	}

	public Integer getUserId() {
		return userId;
	}

	public void setUserId(Integer userId) {
		this.userId = userId;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	public ReservationStatus getStatus() {
		return status;
	}

	public void setStatus(ReservationStatus status) {
		this.status = status;
	}

}