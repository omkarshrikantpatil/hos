package com.hospitalos.userservice.service;

import com.hospitalos.userservice.domain.dto.UserDTO;
import com.hospitalos.userservice.domain.entity.Department;
import com.hospitalos.userservice.domain.entity.ERole;
import com.hospitalos.userservice.domain.entity.Role;
import com.hospitalos.userservice.domain.entity.User;
import com.hospitalos.userservice.repository.DepartmentRepository;
import com.hospitalos.userservice.repository.RoleRepository;
import com.hospitalos.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final ModelMapper modelMapper;

    public UserDTO getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return convertToDTO(user);
    }

    public Page<UserDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::convertToDTO);
    }

    public List<UserDTO> getUsersByRole(String roleName) {
        ERole eRole;
        try {
            eRole = ERole.valueOf(roleName.toUpperCase());
        } catch (IllegalArgumentException e) {
             // Try prepending ROLE_
            try {
                eRole = ERole.valueOf("ROLE_" + roleName.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new RuntimeException("Invalid role: " + roleName);
            }
        }
        
        return userRepository.findByRole(eRole).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getUsersByDepartment(String departmentName) {
        return userRepository.findByDepartmentName(departmentName).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO updateUser(UUID id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setFullName(userDTO.getFullName());
        user.setPhone(userDTO.getPhone());
        
        if (userDTO.getDepartment() != null) {
            Department department = departmentRepository.findByName(userDTO.getDepartment())
                    .orElseThrow(() -> new RuntimeException("Department not found: " + userDTO.getDepartment()));
            user.setDepartment(department);
        }
        
        // Role update logic can be complex, skipping for basic update unless requested
        
        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }

    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = modelMapper.map(user, UserDTO.class);
        // Manually map roles and department names if ModelMapper doesn't handle deep mapping automatically or if we want specific format
        dto.setRoles(user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet()));
        if (user.getDepartment() != null) {
            dto.setDepartment(user.getDepartment().getName());
        }
        return dto;
    }
}
