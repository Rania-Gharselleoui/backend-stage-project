package com.example.springthree.Repository;

import com.example.springthree.entities.Planning;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanningRepository extends JpaRepository<Planning, Long> {
}
