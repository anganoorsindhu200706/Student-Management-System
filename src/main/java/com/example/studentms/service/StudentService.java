
package com.example.studentms.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.studentms.dto.EnrollmentRequest;
import com.example.studentms.dto.EnrollmentResponse;
import com.example.studentms.dto.ProfileRequest;
import com.example.studentms.dto.StudentRequest;
import com.example.studentms.dto.StudentResponse;
import com.example.studentms.entity.Course;
import com.example.studentms.entity.Enrollment;
import com.example.studentms.entity.Student;
import com.example.studentms.entity.StudentProfile;
import com.example.studentms.repository.CourseRepository;
import com.example.studentms.repository.EnrollmentRepository;
import com.example.studentms.repository.StudentRepository;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public StudentService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {

        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // Create Student
    public StudentResponse create(StudentRequest request) {

        if (studentRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists");
        }

        Student student = new Student(
                request.name(),
                request.email()
        );

        Student savedStudent = studentRepository.save(student);

        return toStudentResponse(savedStudent);
    }

    // Get All Students
    @Transactional(readOnly = true)
    public Page<StudentResponse> findAll(
            String name,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Student> students;

        if (name == null || name.isBlank()) {
            students = studentRepository.findAll(pageable);
        } else {
            students = studentRepository
                    .findByNameContainingIgnoreCase(name, pageable);
        }

        return students.map(this::toStudentResponse);
    }

    // Get Student by ID
    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return toStudentResponse(student);
    }

    // Update Student
    public StudentResponse update(
            Long id,
            StudentRequest request) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        if (!student.getEmail().equals(request.email())
                && studentRepository.existsByEmail(request.email())) {

            throw new RuntimeException("Email already exists");
        }

        student.setName(request.name());
        student.setEmail(request.email());

        Student updatedStudent = studentRepository.save(student);

        return toStudentResponse(updatedStudent);
    }

    // Delete Student
    public void delete(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        studentRepository.delete(student);
    }

    // Save or Update Student Profile
    public StudentResponse saveProfile(
            Long studentId,
            ProfileRequest request) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        StudentProfile profile = student.getProfile();

        if (profile == null) {
            profile = new StudentProfile(
                    request.address(),
                    request.phoneNumber()
            );

            student.setProfile(profile);
        } else {
            profile.setAddress(request.address());
            profile.setPhoneNumber(request.phoneNumber());
        }

        Student savedStudent = studentRepository.save(student);

        return toStudentResponse(savedStudent);
    }

    // Get Enrolled Courses
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findEnrollments(Long studentId) {

        studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return enrollmentRepository.findByStudent_Id(studentId)
                .stream()
                .map(this::toEnrollmentResponse)
                .toList();
    }

    // Enroll Student in Course
    public EnrollmentResponse enroll(
            Long studentId,
            Long courseId,
            EnrollmentRequest request) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        if (enrollmentRepository
                .existsByStudent_IdAndCourse_Id(studentId, courseId)) {

            throw new RuntimeException(
                    "Student already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setCourse(course);

        enrollment.setEnrolledOn(
                request.enrolledOn() != null
                        ? request.enrolledOn()
                        : LocalDate.now()
        );

        enrollment.setGrade(request.grade());

        Enrollment savedEnrollment =
                enrollmentRepository.save(enrollment);

        return toEnrollmentResponse(savedEnrollment);
    }

    // Convert Student Entity to Response
    private StudentResponse toStudentResponse(Student student) {

        String profileAddress = null;
        String profilePhone = null;

        StudentProfile profile = student.getProfile();

        if (profile != null) {
            profileAddress = profile.getAddress();
            profilePhone = profile.getPhoneNumber();
        }

        int enrolledCourseCount =
                student.getEnrollments() == null
                        ? 0
                        : student.getEnrollments().size();

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                profileAddress,
                profilePhone,
                enrolledCourseCount
        );
    }

    // Convert Enrollment Entity to Response
    private EnrollmentResponse toEnrollmentResponse(
            Enrollment enrollment) {

        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getEnrolledOn(),
                enrollment.getGrade()
        );
    }
}
