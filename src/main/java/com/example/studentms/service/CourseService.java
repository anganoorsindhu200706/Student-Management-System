
package com.example.studentms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.studentms.dto.CourseRequest;
import com.example.studentms.dto.CourseResponse;
import com.example.studentms.entity.Course;
import com.example.studentms.repository.CourseRepository;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        Course course = courseRepository.save(
                new Course(request.title(), request.fee())
        );
        return toResponse(course);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> findAll() {
        return courseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        courseRepository.deleteById(id);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getFee()
        );
    }
}
