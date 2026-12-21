package com.reservehub.dto;

import java.util.List;

public class OrganizationCreateResponseDTO {

    private Integer id;
    private String name;
    private String email;
    private List<OrganizationLocationCreateResponseDTO> locations;

    public OrganizationCreateResponseDTO() {
    }

    public OrganizationCreateResponseDTO(Integer id, String name, String email,
            List<OrganizationLocationCreateResponseDTO> locations) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.locations = locations;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<OrganizationLocationCreateResponseDTO> getLocations() {
        return locations;
    }

    public void setLocations(List<OrganizationLocationCreateResponseDTO> locations) {
        this.locations = locations;
    }
}