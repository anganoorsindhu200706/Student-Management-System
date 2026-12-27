

package com.example.studentms.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.studentms.dto.ClubRequest;
import com.example.studentms.dto.ClubResponse;
import com.example.studentms.entity.Club;
import com.example.studentms.entity.Student;
import com.example.studentms.repository.ClubRepository;
import com.example.studentms.repository.StudentRepository;

@Service
@Transactional
public class ClubService {

    private final ClubRepository clubRepository;
    private final StudentRepository studentRepository;

    public ClubService(
            ClubRepository clubRepository,
            StudentRepository studentRepository) {

        this.clubRepository = clubRepository;
        this.studentRepository = studentRepository;
    }

    // Get All Clubs
    @Transactional(readOnly = true)
    public List<ClubResponse> findAll() {
        return clubRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // Create Club
    public ClubResponse create(ClubRequest request) {

        Club club = clubRepository.save(
                new Club(request.name()));

        return toResponse(club);
    }

    // Add Student to Club
    public ClubResponse addStudent(
            Long clubId,
            Long studentId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Club not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        club.addMember(student);

        return toResponse(clubRepository.save(club));
    }

    // Delete Club
    public void delete(Long clubId) {

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Club not found"));

        clubRepository.delete(club);
    }

    // Convert Club to Response
    private ClubResponse toResponse(Club club) {

        return new ClubResponse(
                club.getId(),
                club.getName(),
                club.getMembers() == null
                        ? 0
                        : club.getMembers().size());
    }
}
