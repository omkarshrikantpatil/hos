package com.hospitalos.userservice.domain.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Data
@Getter
@Setter
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String refreshToken;
    private UUID id;
    private String email;
    private List<String> roles;
    private String department;

    public JwtResponse(String accessToken, String refreshToken, UUID id, String email, List<String> roles,
            String department) {
        this.token = accessToken;
        this.refreshToken = refreshToken;
        this.id = id;
        this.email = email;
        this.roles = roles;
        this.department = department;
    }
}
