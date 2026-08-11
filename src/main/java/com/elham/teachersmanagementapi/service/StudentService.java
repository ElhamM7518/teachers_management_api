package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.CreateStudentRequest;
import com.elham.teachersmanagementapi.api.dto.StudentResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateStudentRequest;
import com.elham.teachersmanagementapi.api.mapper.StudentMapper;
import com.elham.teachersmanagementapi.domain.entity.Student;
import com.elham.teachersmanagementapi.domain.entity.User;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.StudentRepository;
import com.elham.teachersmanagementapi.repository.UserRepository;
import com.elham.teachersmanagementapi.security.SecurityUtils;
import com.elham.teachersmanagementapi.storage.StorageService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class StudentService {

    private static final String STUDENT_PHOTOS_FOLDER = "students";

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentMapper studentMapper;
    private final StorageService storageService;

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        User creator = userRepository
                .findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));

        Student student = studentMapper.toEntity(request);
        student.setCreatedBy(creator);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return studentMapper.toResponseList(studentRepository.findByCreatedById(ownerId));
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return studentMapper.toResponse(findOwnedStudent(id));
    }

    @Transactional
    public StudentResponse updateStudentById(Long id, UpdateStudentRequest request) {
        Student student = findOwnedStudent(id);
        studentMapper.updateEntity(request, student);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse uploadPhoto(Long id, MultipartFile file) {
        Student student = findOwnedStudent(id);
        String previousPhotoUrl = student.getPhotoUrl();

        String publicPath = storageService.store(file, STUDENT_PHOTOS_FOLDER);
        student.setPhotoUrl(publicPath);
        StudentResponse response = studentMapper.toResponse(studentRepository.save(student));

        // Replace: remove previous file after DB update succeeded
        if (previousPhotoUrl != null && !previousPhotoUrl.equals(publicPath)) {
            storageService.deleteIfExists(previousPhotoUrl);
        }
        return response;
    }

    @Transactional
    public StudentResponse deletePhoto(Long id) {
        Student student = findOwnedStudent(id);
        String previousPhotoUrl = student.getPhotoUrl();
        student.setPhotoUrl(null);
        StudentResponse response = studentMapper.toResponse(studentRepository.save(student));
        storageService.deleteIfExists(previousPhotoUrl);
        return response;
    }

    @Transactional
    public void deleteStudentById(Long id) {
        Student student = findOwnedStudent(id);
        String photoUrl = student.getPhotoUrl();
        studentRepository.delete(student);
        storageService.deleteIfExists(photoUrl);
    }

    private Student findOwnedStudent(Long id) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return studentRepository
                .findByIdAndCreatedById(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }
}
