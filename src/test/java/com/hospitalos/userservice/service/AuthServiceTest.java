package com.hospitalos.userservice.service;

import com.hospitalos.userservice.domain.dto.LoginRequest;
import com.hospitalos.userservice.domain.dto.JwtResponse;
import com.hospitalos.userservice.domain.entity.User;
import com.hospitalos.userservice.domain.entity.Role;
import com.hospitalos.userservice.domain.entity.ERole;
import com.hospitalos.userservice.repository.UserRepository;
import com.hospitalos.userservice.security.jwt.JwtUtils;
import com.hospitalos.userservice.security.service.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private User user;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@test.com");
        user.setPassword("password");
        Role role = new Role();
        role.setName(ERole.ROLE_ADMIN);
        user.setRoles(Collections.singleton(role));

        userDetails = UserDetailsImpl.build(user);
    }

    @Test
    void authenticateUser_Success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@test.com");
        loginRequest.setPassword("password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
        when(jwtUtils.generateTokenFromUsername(userDetails.getUsername())).thenReturn("refresh-token");
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        JwtResponse response = authService.authenticateUser(loginRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("test@test.com", response.getEmail());
    }
}
