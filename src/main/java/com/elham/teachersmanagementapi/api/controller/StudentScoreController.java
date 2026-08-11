package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.StudentScoreRequest;
import com.elham.teachersmanagementapi.api.dto.StudentScoreResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateStudentScoreRequest;
import com.elham.teachersmanagementapi.service.StudentScoreService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Scores", description = "Student scores against grading items")
public class StudentScoreController {

    private final StudentScoreService studentScoreService;

    @GetMapping("/students/{studentId}/scores")
    public ResponseEntity<List<StudentScoreResponse>> getStudentScores(@PathVariable Long studentId) {
        return ResponseEntity.ok(studentScoreService.getStudentScores(studentId));
    }

    @PostMapping("/student-scores")
    public ResponseEntity<StudentScoreResponse> addOrUpdate(@Valid @RequestBody StudentScoreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentScoreService.addOrUpdateStudentScore(request));
    }

    @PutMapping("/student-scores/{id}")
    public ResponseEntity<StudentScoreResponse> updateScore(
            @PathVariable Long id, @Valid @RequestBody UpdateStudentScoreRequest request) {
        return ResponseEntity.ok(studentScoreService.updateStudentScore(id, request.score()));
    }
}
