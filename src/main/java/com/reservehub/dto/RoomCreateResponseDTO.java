package com.reservehub.dto;

public class RoomCreateResponseDTO {

    private Integer id;
    private String name;
    private Integer capacity;

    public RoomCreateResponseDTO() {
    }

    public RoomCreateResponseDTO(Integer id, String name, Integer capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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