
package com.example.studentms.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.studentms.dto.EnrollmentRequest;
import com.example.studentms.dto.EnrollmentResponse;
import com.example.studentms.dto.ProfileRequest;
import com.example.studentms.dto.StudentRequest;
import com.example.studentms.dto.StudentResponse;
import com.example.studentms.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Create Student
    @PostMapping
    public ResponseEntity<StudentResponse> create(
            @Valid @RequestBody StudentRequest request) {

        StudentResponse response = studentService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get All Students
    @GetMapping
    public ResponseEntity<Page<StudentResponse>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                studentService.findAll(name, page, size, sortBy, direction));
    }

    // Get Student by ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(studentService.findById(id));
    }

    // Update Student
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request) {

        return ResponseEntity.ok(studentService.update(id, request));
    }

    // Delete Student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        studentService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // Save or Update Student Profile
    @PutMapping("/{studentId}/profile")
    public ResponseEntity<StudentResponse> saveProfile(
            @PathVariable Long studentId,
            @Valid @RequestBody ProfileRequest request) {

        return ResponseEntity.ok(
                studentService.saveProfile(studentId, request));
    }

    // Get Student Enrollments
    @GetMapping("/{studentId}/enrollments")
    public ResponseEntity<List<EnrollmentResponse>> findEnrollments(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                studentService.findEnrollments(studentId));
    }

    // Enroll Student in Course
    @PostMapping("/{studentId}/enrollments/{courseId}")
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable Long studentId,
            @PathVariable Long courseId,
            @Valid @RequestBody EnrollmentRequest request) {

        EnrollmentResponse response =
                studentService.enroll(studentId, courseId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
