package com.reservehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class RoomCreateRequestDTO {

	@NotBlank
	private String name;

	@NotNull
	@Positive
	private Integer capacity;

	public RoomCreateRequestDTO() {

	}

	public RoomCreateRequestDTO(String name, Integer capacity) {
		this.name = name;
		this.capacity = capacity;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Integer getCapacity() {
		return capacity;
	}

	public void setCapacity(Integer capacity) {
		this.capacity = capacity;
	}

}