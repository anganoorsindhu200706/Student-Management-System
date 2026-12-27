package com.example.studentms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.studentms.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
