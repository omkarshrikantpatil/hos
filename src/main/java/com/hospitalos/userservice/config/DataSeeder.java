package com.hospitalos.userservice.config;

import com.hospitalos.userservice.domain.entity.Department;
import com.hospitalos.userservice.domain.entity.ERole;
import com.hospitalos.userservice.domain.entity.Role;
import com.hospitalos.userservice.repository.DepartmentRepository;
import com.hospitalos.userservice.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    public void run(String... args) throws Exception {
        seedRoles();
        seedDepartments();
    }

    private void seedRoles() {
        Arrays.stream(ERole.values()).forEach(roleName -> {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
                log.info("Seeded role: {}", roleName);
            }
        });
    }

    private void seedDepartments() {
        seedDepartment("IT", "Information Technology");
        seedDepartment("OPD", "Out Patient Department");
        seedDepartment("HR", "Human Resources");
        seedDepartment("ADMIN", "Administration");
    }

    private void seedDepartment(String name, String description) {
        if (!departmentRepository.existsByName(name)) {
            Department department = new Department();
            department.setName(name);
            department.setDescription(description);
            departmentRepository.save(department);
            log.info("Seeded department: {}", name);
        }
    }
}
