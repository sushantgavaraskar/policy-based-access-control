package com.example.pbac.role.dto;

import jakarta.validation.constraints.NotBlank;

public class RoleRequest {

    @NotBlank
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
