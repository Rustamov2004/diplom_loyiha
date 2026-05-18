package org.example.diplom_ishi_new.faculty;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<Faculty> findByNameIgnoreCase(String name);
}
