package com.hospitalos.userservice.service;

import com.hospitalos.userservice.domain.dto.JwtResponse;
import com.hospitalos.userservice.domain.dto.LoginRequest;
import com.hospitalos.userservice.domain.dto.SignupRequest;
import com.hospitalos.userservice.domain.dto.TokenRefreshResponse;
import com.hospitalos.userservice.domain.entity.Department;
import com.hospitalos.userservice.domain.entity.ERole;
import com.hospitalos.userservice.domain.entity.Role;
import com.hospitalos.userservice.domain.entity.User;
import com.hospitalos.userservice.repository.DepartmentRepository;
import com.hospitalos.userservice.repository.RoleRepository;
import com.hospitalos.userservice.repository.UserRepository;
import com.hospitalos.userservice.security.jwt.JwtUtils;
import com.hospitalos.userservice.security.service.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        // Refresh token logic can be added here (store in DB or just generate)
        // For now returning same JWT as refresh token for simplicity unless we implement RefreshToken entity
        String refreshToken = jwtUtils.generateTokenFromUsername(userDetails.getUsername()); 

        // Fetch department name
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        String department = user.getDepartment() != null ? user.getDepartment().getName() : null;

        return new JwtResponse(jwt,
                refreshToken,
                userDetails.getId(),
                userDetails.getEmail(),
                roles,
                department);
    }

    @Transactional
    public void registerUser(SignupRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User();
        user.setFullName(signUpRequest.getFullName());
        user.setEmail(signUpRequest.getEmail());
        user.setPhone(signUpRequest.getPhone());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));

        Set<String> strRoles = signUpRequest.getRole();
        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role userRole = roleRepository.findByName(ERole.ROLE_STAFF)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    case "doctor":
                        Role modRole = roleRepository.findByName(ERole.ROLE_DOCTOR)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(modRole);
                        break;
                    case "nurse":
                        Role nurseRole = roleRepository.findByName(ERole.ROLE_NURSE)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(nurseRole);
                        break;
                    case "pharmacy":
                        Role pharmRole = roleRepository.findByName(ERole.ROLE_PHARMACY)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(pharmRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByName(ERole.ROLE_STAFF)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                }
            });
        }

        user.setRoles(roles);

        // Set Department
        Department department = departmentRepository.findByName(signUpRequest.getDepartment())
                .orElseThrow(() -> new RuntimeException("Error: Department not found: " + signUpRequest.getDepartment()));
        user.setDepartment(department);

        userRepository.save(user);
    }

    public TokenRefreshResponse refreshToken(String requestRefreshToken) {
        // Validate refresh token
        if (jwtUtils.validateJwtToken(requestRefreshToken)) {
             String username = jwtUtils.getUserNameFromJwtToken(requestRefreshToken);
             String newAccessToken = jwtUtils.generateTokenFromUsername(username);
             return new TokenRefreshResponse(newAccessToken, requestRefreshToken);
        } else {
            throw new RuntimeException("Refresh token is invalid!");
        }
    }
}
