package com.reservehub.dto;

import java.util.List;

public class OrganizationLocationCreateResponseDTO {

    private Integer id;
    private String country;
    private String state;
    private String city;
    private String address;
    private String postalCode;
    private Integer floorNo;
    private List<RoomCreateResponseDTO> rooms;

    public OrganizationLocationCreateResponseDTO() {
    }

    public OrganizationLocationCreateResponseDTO(Integer id, String country,
            String state, String city, String address, String postalCode,
            Integer floorNo, List<RoomCreateResponseDTO> rooms) {
        this.id = id;
        this.country = country;
        this.state = state;
        this.city = city;
        this.address = address;
        this.postalCode = postalCode;
        this.floorNo = floorNo;
        this.rooms = rooms;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public Integer getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Integer floorNo) {
        this.floorNo = floorNo;
    }

    public List<RoomCreateResponseDTO> getRooms() {
        return rooms;
    }

    public void setRooms(List<RoomCreateResponseDTO> rooms) {
        this.rooms = rooms;
    }
}