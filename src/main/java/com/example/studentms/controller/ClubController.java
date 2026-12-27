
package com.example.studentms.controller;

import java.util.List;

import com.example.studentms.dto.ClubRequest;
import com.example.studentms.dto.ClubResponse;
import com.example.studentms.service.ClubService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    // Get All Clubs
    @GetMapping
    public List<ClubResponse> findAll() {
        return clubService.findAll();
    }

    // Create Club
    @PostMapping
    public ResponseEntity<ClubResponse> create(
            @Valid @RequestBody ClubRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clubService.create(request));
    }

    // Add Student to Club
    @PostMapping("/{clubId}/students/{studentId}")
    public ClubResponse addStudent(
            @PathVariable Long clubId,
            @PathVariable Long studentId) {

        return clubService.addStudent(clubId, studentId);
    }

    // Delete Club
    @DeleteMapping("/{clubId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long clubId) {

        clubService.delete(clubId);

        return ResponseEntity.noContent().build();
    }
}
