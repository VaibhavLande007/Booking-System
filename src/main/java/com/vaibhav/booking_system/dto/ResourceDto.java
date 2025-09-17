package com.vaibhav.booking_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResourceDto {
    private Long id;

    @NotBlank(message = "Resource name is required")
    private String name;

    private String type;
    private String description;
    private Integer capacity;
    private Boolean active = true;
}
