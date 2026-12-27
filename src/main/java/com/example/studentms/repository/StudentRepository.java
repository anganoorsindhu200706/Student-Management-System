
package com.example.studentms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.studentms.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    @Override
    @EntityGraph(attributePaths = {"profile"})
    Page<Student> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"profile"})
    Page<Student> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );
}

