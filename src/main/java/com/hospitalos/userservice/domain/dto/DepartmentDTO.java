package com.hospitalos.userservice.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class DepartmentDTO {
    private Long id;

    @NotBlank
    private String name;

    private String description;
}
