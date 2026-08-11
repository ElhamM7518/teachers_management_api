package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.CreateSchoolClassRequest;
import com.elham.teachersmanagementapi.api.dto.SchoolClassResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateSchoolClassRequest;
import com.elham.teachersmanagementapi.service.SchoolClassService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/classes")
@RequiredArgsConstructor
@Tag(name = "Classes", description = "Class CRUD, schedules, enrollment, and photo upload")
public class ClassController {

    private final SchoolClassService schoolClassService;

    @PostMapping
    public ResponseEntity<SchoolClassResponse> create(@Valid @RequestBody CreateSchoolClassRequest request) {
        SchoolClassResponse data = schoolClassService.createSchoolClass(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(data);
    }

    @GetMapping
    public ResponseEntity<List<SchoolClassResponse>> getAll() {
        return ResponseEntity.ok(schoolClassService.getAllSchoolClasses());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolClassResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(schoolClassService.getSchoolClassById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolClassResponse> updateById(
            @PathVariable Long id, @Valid @RequestBody UpdateSchoolClassRequest request) {
        return ResponseEntity.ok(schoolClassService.updateSchoolClass(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        schoolClassService.deleteSchoolClassById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/students/{studentId}")
    public ResponseEntity<SchoolClassResponse> enrollStudent(
            @PathVariable Long id, @PathVariable Long studentId) {
        return ResponseEntity.ok(schoolClassService.enrollStudent(id, studentId));
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public ResponseEntity<SchoolClassResponse> unenrollStudent(
            @PathVariable Long id, @PathVariable Long studentId) {
        return ResponseEntity.ok(schoolClassService.unenrollStudent(id, studentId));
    }

    @PutMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SchoolClassResponse> uploadPhoto(
            @PathVariable Long id, @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(schoolClassService.uploadPhoto(id, file));
    }

    @DeleteMapping("/{id}/photo")
    public ResponseEntity<SchoolClassResponse> deletePhoto(@PathVariable Long id) {
        return ResponseEntity.ok(schoolClassService.deletePhoto(id));
    }
}
