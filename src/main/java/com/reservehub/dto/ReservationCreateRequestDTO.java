package com.reservehub.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public class ReservationCreateRequestDTO {

	@NotNull
	private Integer organizationId;

	@NotNull
	private Integer roomId;

	@NotNull
	private LocalDateTime startTime;

	@NotNull
	private LocalDateTime endTime;

	public ReservationCreateRequestDTO() {

	}

	public ReservationCreateRequestDTO(Integer organizationId, Integer roomId, LocalDateTime startTime,
			LocalDateTime endTime) {
		this.organizationId = organizationId;
		this.roomId = roomId;
		this.startTime = startTime;
		this.endTime = endTime;
	}

	public Integer getRoomId() {
		return roomId;
	}

	public void setRoomId(Integer roomId) {
		this.roomId = roomId;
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

	public Integer getOrganizationId() {
		return organizationId;
	}

	public void setOrganizationId(Integer organizationId) {
		this.organizationId = organizationId;
	}

}