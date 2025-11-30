package com.hospitalos.userservice.repository;

import com.hospitalos.userservice.domain.entity.ERole;
import com.hospitalos.userservice.domain.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(ERole name);
}
