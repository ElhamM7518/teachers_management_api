package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.GradeInputTypeResponse;
import com.elham.teachersmanagementapi.api.dto.GradingItemRequest;
import com.elham.teachersmanagementapi.api.dto.GradingItemResponse;
import com.elham.teachersmanagementapi.api.dto.GradingTitleRequest;
import com.elham.teachersmanagementapi.api.dto.GradingTitleResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateGradeInputTypeRequest;
import com.elham.teachersmanagementapi.service.GradingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@Tag(name = "Grading", description = "Grading titles, items, and grade input type")
public class GradingController {

    private final GradingService gradingService;

    @GetMapping("/classes/{classId}/grading")
    public ResponseEntity<List<GradingTitleResponse>> getClassGradingList(@PathVariable Long classId) {
        return ResponseEntity.ok(gradingService.getClassGradingList(classId));
    }

    @PostMapping("/grading-titles")
    public ResponseEntity<GradingTitleResponse> createTitle(@Valid @RequestBody GradingTitleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gradingService.createGradingTitle(request));
    }

    @PutMapping("/grading-titles/{id}")
    public ResponseEntity<GradingTitleResponse> updateTitle(
            @PathVariable Long id, @Valid @RequestBody GradingTitleRequest request) {
        return ResponseEntity.ok(gradingService.updateGradingTitle(id, request));
    }

    @DeleteMapping("/grading-titles/{id}")
    public ResponseEntity<Void> deleteTitle(@PathVariable Long id) {
        gradingService.deleteGradingTitle(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/grading-items")
    public ResponseEntity<GradingItemResponse> createItem(@Valid @RequestBody GradingItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gradingService.createGradingItem(request));
    }

    @PutMapping("/grading-items/{id}")
    public ResponseEntity<GradingItemResponse> updateItem(
            @PathVariable Long id, @Valid @RequestBody GradingItemRequest request) {
        return ResponseEntity.ok(gradingService.updateGradingItem(id, request));
    }

    @DeleteMapping("/grading-items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        gradingService.deleteGradingItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/classes/{classId}/grade-input-type")
    public ResponseEntity<GradeInputTypeResponse> getGradeInputType(@PathVariable Long classId) {
        return ResponseEntity.ok(new GradeInputTypeResponse(gradingService.getClassGradeInputType(classId)));
    }

    @PutMapping("/classes/{classId}/grade-input-type")
    public ResponseEntity<GradeInputTypeResponse> updateGradeInputType(
            @PathVariable Long classId, @Valid @RequestBody UpdateGradeInputTypeRequest request) {
        return ResponseEntity.ok(new GradeInputTypeResponse(
                gradingService.updateClassGradeInputType(classId, request.gradeInputType())));
    }
}
