package com.example.studentms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.studentms.entity.Club;

public interface ClubRepository extends JpaRepository<Club, Long> {
}