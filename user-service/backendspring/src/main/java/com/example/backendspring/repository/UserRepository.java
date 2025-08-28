package com.example.backendspring.repository;

import com.example.backendspring.entities.Role;
import com.example.backendspring.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    User findByRole(Role role);


    boolean existsByEmail(String email);

}
