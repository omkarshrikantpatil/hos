package com.hospitalos.userservice.domain.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import jakarta.annotation.Generated;

@Data
@Getter
@Setter
public class UserDTO {
    private UUID id;
    private String fullName;
    private String email;
    private String phone;
    private Boolean isActive;
    private Set<String> roles;
    private String department;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
