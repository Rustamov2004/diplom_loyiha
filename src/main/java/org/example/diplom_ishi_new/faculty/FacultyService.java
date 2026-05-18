package org.example.diplom_ishi_new.faculty;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
    }

    public List<Faculty> getAll() {
        return facultyRepository.findAll().stream()
                .sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName()))
                .toList();
    }

    @Transactional
    public Faculty create(String name) {
        String normalized = normalize(name);
        if (facultyRepository.existsByNameIgnoreCase(normalized)) {
            throw new IllegalArgumentException("Bu fakultet allaqachon mavjud");
        }
        return facultyRepository.save(new Faculty(normalized));
    }

    @Transactional
    public Faculty update(Long id, String name) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fakultet topilmadi"));
        String normalized = normalize(name);
        facultyRepository.findByNameIgnoreCase(normalized)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Bu fakultet allaqachon mavjud");
                });
        faculty.setName(normalized);
        return facultyRepository.save(faculty);
    }

    public boolean exists(String name) {
        return name != null && !name.isBlank() && facultyRepository.existsByNameIgnoreCase(name.trim());
    }

    private String normalize(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Fakultet nomini kiriting");
        }
        return name.trim();
    }
}
