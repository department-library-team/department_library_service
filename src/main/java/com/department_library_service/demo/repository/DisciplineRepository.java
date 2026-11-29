package com.department_library_service.demo.repository;

import com.department_library_service.demo.domain.Discipline;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisciplineRepository extends JpaRepository<Discipline, UUID> {

    Optional<Discipline> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}