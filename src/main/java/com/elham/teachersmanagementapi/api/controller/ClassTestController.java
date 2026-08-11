package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.ClassTestRequest;
import com.elham.teachersmanagementapi.api.dto.ClassTestResponse;
import com.elham.teachersmanagementapi.api.dto.TestStudentResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateTestCompletionRequest;
import com.elham.teachersmanagementapi.service.ClassTestService;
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
@Tag(name = "Tests", description = "Class tests and student completion status")
public class ClassTestController {

    private final ClassTestService classTestService;

    @PostMapping("/tests")
    public ResponseEntity<ClassTestResponse> create(@Valid @RequestBody ClassTestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(classTestService.createTest(request));
    }

    @GetMapping("/tests")
    public ResponseEntity<List<ClassTestResponse>> getAll() {
        return ResponseEntity.ok(classTestService.getAllTests());
    }

    @GetMapping("/classes/{classId}/tests")
    public ResponseEntity<List<ClassTestResponse>> getByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(classTestService.getTestsByClassId(classId));
    }

    @GetMapping("/tests/{id}")
    public ResponseEntity<ClassTestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(classTestService.getTest(id));
    }

    @PutMapping("/tests/{id}")
    public ResponseEntity<ClassTestResponse> update(
            @PathVariable Long id, @Valid @RequestBody ClassTestRequest request) {
        return ResponseEntity.ok(classTestService.updateTest(id, request));
    }

    @DeleteMapping("/tests/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classTestService.deleteTest(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/classes/{classId}/tests/{testId}/students")
    public ResponseEntity<List<TestStudentResponse>> getTestStudents(
            @PathVariable Long classId, @PathVariable Long testId) {
        return ResponseEntity.ok(classTestService.getTestStudents(classId, testId));
    }

    @PutMapping("/tests/{testId}/students/{studentId}/completion")
    public ResponseEntity<Void> updateStudentCompletion(
            @PathVariable Long testId,
            @PathVariable Long studentId,
            @Valid @RequestBody UpdateTestCompletionRequest request) {
        classTestService.updateStudentCompletion(testId, studentId, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/tests/{testId}/completion")
    public ResponseEntity<Void> markAllCompleted(
            @PathVariable Long testId, @Valid @RequestBody UpdateTestCompletionRequest request) {
        classTestService.markAllStudentsCompleted(testId, request);
        return ResponseEntity.noContent().build();
    }
}
