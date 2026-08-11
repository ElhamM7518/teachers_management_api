package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.CreateSchoolClassRequest;
import com.elham.teachersmanagementapi.api.dto.SchoolClassResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateSchoolClassRequest;
import com.elham.teachersmanagementapi.api.mapper.SchoolClassMapper;
import com.elham.teachersmanagementapi.domain.entity.SchoolClass;
import com.elham.teachersmanagementapi.domain.entity.Student;
import com.elham.teachersmanagementapi.domain.entity.User;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.SchoolClassRepository;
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
public class SchoolClassService {

    private static final String CLASS_PHOTOS_FOLDER = "classes";

    private final SchoolClassRepository schoolClassRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final SchoolClassMapper schoolClassMapper;
    private final StorageService storageService;

    @Transactional
    public SchoolClassResponse createSchoolClass(CreateSchoolClassRequest request) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        User owner = userRepository
                .findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));

        SchoolClass schoolClass = schoolClassMapper.toEntity(request);
        schoolClass.setOwner(owner);
        SchoolClass saved = schoolClassRepository.save(schoolClass);
        return schoolClassMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SchoolClassResponse> getAllSchoolClasses() {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return schoolClassMapper.toResponseList(schoolClassRepository.findByOwnerId(ownerId));
    }

    @Transactional(readOnly = true)
    public SchoolClassResponse getSchoolClassById(Long id) {
        return schoolClassMapper.toResponse(findOwnedSchoolClass(id));
    }

    @Transactional
    public SchoolClassResponse updateSchoolClass(Long id, UpdateSchoolClassRequest request) {
        SchoolClass schoolClass = findOwnedSchoolClass(id);
        schoolClassMapper.updateEntity(request, schoolClass);
        schoolClassMapper.replaceSchedules(schoolClass, request.schedules());
        return schoolClassMapper.toResponse(schoolClassRepository.save(schoolClass));
    }

    @Transactional
    public SchoolClassResponse uploadPhoto(Long id, MultipartFile file) {
        SchoolClass schoolClass = findOwnedSchoolClass(id);
        String previousPhotoUrl = schoolClass.getPhotoUrl();

        String publicPath = storageService.store(file, CLASS_PHOTOS_FOLDER);
        schoolClass.setPhotoUrl(publicPath);
        SchoolClassResponse response = schoolClassMapper.toResponse(schoolClassRepository.save(schoolClass));

        if (previousPhotoUrl != null && !previousPhotoUrl.equals(publicPath)) {
            storageService.deleteIfExists(previousPhotoUrl);
        }
        return response;
    }

    @Transactional
    public SchoolClassResponse deletePhoto(Long id) {
        SchoolClass schoolClass = findOwnedSchoolClass(id);
        String previousPhotoUrl = schoolClass.getPhotoUrl();
        schoolClass.setPhotoUrl(null);
        SchoolClassResponse response = schoolClassMapper.toResponse(schoolClassRepository.save(schoolClass));
        storageService.deleteIfExists(previousPhotoUrl);
        return response;
    }

    @Transactional
    public void deleteSchoolClassById(Long id) {
        SchoolClass schoolClass = findOwnedSchoolClass(id);
        String photoUrl = schoolClass.getPhotoUrl();
        schoolClassRepository.delete(schoolClass);
        storageService.deleteIfExists(photoUrl);
    }

    @Transactional
    public SchoolClassResponse enrollStudent(Long classId, Long studentId) {
        SchoolClass schoolClass = findOwnedSchoolClass(classId);
        Student student = findOwnedStudent(studentId);

        boolean alreadyEnrolled = schoolClass.getStudents().stream()
                .anyMatch(s -> s.getId().equals(studentId));
        if (!alreadyEnrolled) {
            schoolClass.getStudents().add(student);
        }

        return schoolClassMapper.toResponse(schoolClassRepository.save(schoolClass));
    }

    @Transactional
    public SchoolClassResponse unenrollStudent(Long classId, Long studentId) {
        SchoolClass schoolClass = findOwnedSchoolClass(classId);
        findOwnedStudent(studentId);

        boolean removed = schoolClass.getStudents().removeIf(s -> s.getId().equals(studentId));
        if (!removed) {
            throw new ResourceNotFoundException(
                    "Student " + studentId + " is not enrolled in class " + classId);
        }

        return schoolClassMapper.toResponse(schoolClassRepository.save(schoolClass));
    }

    /** Used by other services to enforce class ownership. */
    @Transactional(readOnly = true)
    public SchoolClass requireOwnedSchoolClass(Long classId) {
        return findOwnedSchoolClass(classId);
    }

    private SchoolClass findOwnedSchoolClass(Long id) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return schoolClassRepository
                .findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("SchoolClass not found: " + id));
    }

    private Student findOwnedStudent(Long studentId) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return studentRepository
                .findByIdAndCreatedById(studentId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
    }
}
