
package com.example.studentms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.studentms.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndCourse_Id(
            Long studentId,
            Long courseId
    );

    List<Enrollment> findByStudent_Id(Long studentId);
}
