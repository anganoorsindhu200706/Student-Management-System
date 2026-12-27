
package com.example.studentms.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.studentms.entity.Course;
import com.example.studentms.entity.Enrollment;
import com.example.studentms.entity.Student;
import com.example.studentms.repository.CourseRepository;
import com.example.studentms.repository.EnrollmentRepository;
import com.example.studentms.repository.StudentRepository;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentController(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository) {

        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    // Student enrolls in a course
    @PostMapping
    public ResponseEntity<?> enrollStudent(
            @RequestBody EnrollmentRequest request) {

        Long studentId = request.studentId();
        Long courseId = request.courseId();

        if (studentId == null || courseId == null) {
            return ResponseEntity.badRequest()
                    .body("Student ID and Course ID are required");
        }

        if (!studentRepository.existsById(studentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student not found");
        }

        if (!courseRepository.existsById(courseId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Course not found");
        }

        if (enrollmentRepository
                .existsByStudent_IdAndCourse_Id(studentId, courseId)) {

            return ResponseEntity.badRequest()
                    .body("Student is already enrolled in this course");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow();

        Course course = courseRepository.findById(courseId)
                .orElseThrow();

        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledOn(LocalDate.now());
        enrollment.setGrade(null);

        Enrollment saved = enrollmentRepository.save(enrollment);

        EnrollmentResponse response = new EnrollmentResponse(
                saved.getId(),
                studentId,
                courseId,
                saved.getEnrolledOn(),
                saved.getGrade()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all courses enrolled by a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments(
            @PathVariable Long studentId) {

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent_Id(studentId);

        List<EnrollmentResponse> response = enrollments.stream()
                .map(enrollment -> new EnrollmentResponse(
                        enrollment.getId(),
                        studentId,
                        enrollment.getCourse().getId(),
                        enrollment.getEnrolledOn(),
                        enrollment.getGrade()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    // Request DTO
    public record EnrollmentRequest(
            Long studentId,
            Long courseId
    ) {}

    // Response DTO
    public record EnrollmentResponse(
            Long id,
            Long studentId,
            Long courseId,
            LocalDate enrolledOn,
            String grade
    ) {}
}
