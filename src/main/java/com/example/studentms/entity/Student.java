package com.example.studentms.entity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_students_email",
                columnNames = "email"
        )
})
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150, unique = true)
    private String email;

    // Inverse side: StudentProfile owns the foreign key.
    @OneToOne(mappedBy = "student", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private StudentProfile profile;

    // Inverse side: Enrollment owns the student_id foreign key.
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Enrollment> enrollments = new ArrayList<>();

    // Inverse side of Club.members. Club owns the join table.
    @ManyToMany(mappedBy = "members")
    private Set<Club> clubs = new LinkedHashSet<>();

    protected Student() {
    }

    public Student(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void setProfile(StudentProfile profile) {
        this.profile = profile;
        if (profile != null && profile.getStudent() != this) {
            profile.setStudent(this);
        }
    }

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
        enrollment.setStudent(this);
    }

    public void removeEnrollment(Enrollment enrollment) {
        enrollments.remove(enrollment);
        enrollment.setStudent(null);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public StudentProfile getProfile() {
        return profile;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public Set<Club> getClubs() {
        return clubs;
    }
}
