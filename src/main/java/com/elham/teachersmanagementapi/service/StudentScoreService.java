package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.StudentScoreRequest;
import com.elham.teachersmanagementapi.api.dto.StudentScoreResponse;
import com.elham.teachersmanagementapi.api.mapper.StudentScoreMapper;
import com.elham.teachersmanagementapi.domain.entity.GradingItem;
import com.elham.teachersmanagementapi.domain.entity.GradingTitle;
import com.elham.teachersmanagementapi.domain.entity.Student;
import com.elham.teachersmanagementapi.domain.entity.StudentScore;
import com.elham.teachersmanagementapi.exception.ConflictException;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.GradingItemRepository;
import com.elham.teachersmanagementapi.repository.GradingTitleRepository;
import com.elham.teachersmanagementapi.repository.StudentRepository;
import com.elham.teachersmanagementapi.repository.StudentScoreRepository;
import com.elham.teachersmanagementapi.security.SecurityUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentScoreService {

    private final StudentScoreRepository studentScoreRepository;
    private final GradingTitleRepository gradingTitleRepository;
    private final GradingItemRepository gradingItemRepository;
    private final StudentRepository studentRepository;
    private final SchoolClassService schoolClassService;
    private final StudentScoreMapper studentScoreMapper;

    @Transactional(readOnly = true)
    public List<StudentScoreResponse> getStudentScores(Long studentId) {
        requireOwnedStudent(studentId);
        return studentScoreMapper.toResponseList(studentScoreRepository.findByStudentId(studentId));
    }

    @Transactional
    public StudentScoreResponse addOrUpdateStudentScore(StudentScoreRequest request) {
        Student student = requireOwnedStudent(request.studentId());

        GradingTitle title = gradingTitleRepository
                .findById(request.gradingTitleId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grading title not found: " + request.gradingTitleId()));
        schoolClassService.requireOwnedSchoolClass(title.getSchoolClass().getId());

        GradingItem item = gradingItemRepository
                .findById(request.gradingItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Grading item not found: " + request.gradingItemId()));

        if (!item.getGradingTitle().getId().equals(title.getId())) {
            throw new ConflictException(
                    "Grading item "
                            + request.gradingItemId()
                            + " does not belong to grading title "
                            + request.gradingTitleId());
        }

        // Prefer lookup by business key (item + student); title is denormalized for reads/API.
        StudentScore score = studentScoreRepository
                .findByGradingItemIdAndStudentId(request.gradingItemId(), request.studentId())
                .or(() -> studentScoreRepository.findByGradingTitleIdAndGradingItemIdAndStudentId(
                        request.gradingTitleId(), request.gradingItemId(), request.studentId()))
                .orElseGet(StudentScore::new);

        score.setGradingTitle(title);
        score.setGradingItem(item);
        score.setStudent(student);
        score.setScore(request.score());

        return studentScoreMapper.toResponse(studentScoreRepository.save(score));
    }

    @Transactional
    public StudentScoreResponse updateStudentScore(Long id, java.math.BigDecimal newScore) {
        StudentScore score = studentScoreRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student score not found: " + id));
        requireOwnedStudent(score.getStudent().getId());
        score.setScore(newScore);
        return studentScoreMapper.toResponse(studentScoreRepository.save(score));
    }

    private Student requireOwnedStudent(Long studentId) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return studentRepository
                .findByIdAndCreatedById(studentId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));
    }
}
