package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.CreateStudentRequest;
import com.elham.teachersmanagementapi.api.dto.StudentResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateStudentRequest;
import com.elham.teachersmanagementapi.service.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Student CRUD and photo upload")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse data = studentService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(data);
    }

    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAll() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateById(@PathVariable Long id, @Valid @RequestBody UpdateStudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudentById(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        studentService.deleteStudentById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Multipart photo upload. Field name must be {@code file}.
     * Example: {@code curl -F "file=@photo.jpg" -H "Authorization: Bearer ..." .../students/1/photo}
     */
    @PutMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentResponse> uploadPhoto(
            @PathVariable Long id, @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(studentService.uploadPhoto(id, file));
    }

    @DeleteMapping("/{id}/photo")
    public ResponseEntity<StudentResponse> deletePhoto(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.deletePhoto(id));
    }
}
