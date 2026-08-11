package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.ClassTestRequest;
import com.elham.teachersmanagementapi.api.dto.ClassTestResponse;
import com.elham.teachersmanagementapi.api.dto.TestStudentResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateTestCompletionRequest;
import com.elham.teachersmanagementapi.api.mapper.ClassTestMapper;
import com.elham.teachersmanagementapi.domain.entity.ClassTest;
import com.elham.teachersmanagementapi.domain.entity.SchoolClass;
import com.elham.teachersmanagementapi.domain.entity.Student;
import com.elham.teachersmanagementapi.domain.entity.TestCompletion;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.ClassTestRepository;
import com.elham.teachersmanagementapi.repository.TestCompletionRepository;
import com.elham.teachersmanagementapi.security.SecurityUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClassTestService {

    private final ClassTestRepository classTestRepository;
    private final TestCompletionRepository testCompletionRepository;
    private final SchoolClassService schoolClassService;
    private final ClassTestMapper classTestMapper;

    @Transactional
    public ClassTestResponse createTest(ClassTestRequest request) {
        SchoolClass schoolClass = schoolClassService.requireOwnedSchoolClass(request.classId());

        ClassTest classTest = classTestMapper.toEntity(request);
        classTest.setSchoolClass(schoolClass);
        ClassTest saved = classTestRepository.save(classTest);

        for (Student student : schoolClass.getStudents()) {
            TestCompletion completion = new TestCompletion();
            completion.setTest(saved);
            completion.setStudent(student);
            completion.setCompleted(false);
            testCompletionRepository.save(completion);
        }

        return classTestMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ClassTestResponse> getAllTests() {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return classTestMapper.toResponseList(classTestRepository.findBySchoolClassOwnerId(ownerId));
    }

    @Transactional(readOnly = true)
    public List<ClassTestResponse> getTestsByClassId(Long classId) {
        schoolClassService.requireOwnedSchoolClass(classId);
        return classTestMapper.toResponseList(classTestRepository.findBySchoolClassId(classId));
    }

    @Transactional(readOnly = true)
    public ClassTestResponse getTest(Long id) {
        return classTestMapper.toResponse(findOwnedTest(id));
    }

    @Transactional
    public ClassTestResponse updateTest(Long id, ClassTestRequest request) {
        ClassTest classTest = findOwnedTest(id);
        classTestMapper.updateEntity(request, classTest);
        if (!classTest.getSchoolClass().getId().equals(request.classId())) {
            classTest.setSchoolClass(schoolClassService.requireOwnedSchoolClass(request.classId()));
        }
        return classTestMapper.toResponse(classTestRepository.save(classTest));
    }

    @Transactional
    public void deleteTest(Long id) {
        ClassTest classTest = findOwnedTest(id);
        testCompletionRepository.deleteByTestId(id);
        classTestRepository.delete(classTest);
    }

    @Transactional
    public List<TestStudentResponse> getTestStudents(Long classId, Long testId) {
        SchoolClass schoolClass = schoolClassService.requireOwnedSchoolClass(classId);
        ClassTest classTest = findOwnedTest(testId);

        Map<Long, TestCompletion> completions = testCompletionRepository.findByTestId(testId).stream()
                .collect(Collectors.toMap(c -> c.getStudent().getId(), Function.identity()));

        List<TestStudentResponse> result = new ArrayList<>();
        for (Student student : schoolClass.getStudents()) {
            TestCompletion completion = completions.get(student.getId());
            if (completion == null) {
                completion = new TestCompletion();
                completion.setTest(classTest);
                completion.setStudent(student);
                completion.setCompleted(false);
                completion = testCompletionRepository.save(completion);
            }
            result.add(new TestStudentResponse(
                    student.getId(),
                    student.getName(),
                    student.getPhotoUrl(),
                    student.getPhoneNumber(),
                    completion.isCompleted()));
        }
        return result;
    }

    @Transactional
    public void updateStudentCompletion(Long testId, Long studentId, UpdateTestCompletionRequest request) {
        findOwnedTest(testId);
        TestCompletion completion = testCompletionRepository
                .findByTestIdAndStudentId(testId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Test completion not found for test " + testId + " and student " + studentId));
        completion.setCompleted(request.isCompleted());
        testCompletionRepository.save(completion);
    }

    @Transactional
    public void markAllStudentsCompleted(Long testId, UpdateTestCompletionRequest request) {
        findOwnedTest(testId);
        List<TestCompletion> completions = testCompletionRepository.findByTestId(testId);
        for (TestCompletion completion : completions) {
            completion.setCompleted(request.isCompleted());
        }
        testCompletionRepository.saveAll(completions);
    }

    private ClassTest findOwnedTest(Long id) {
        Long ownerId = SecurityUtils.requireCurrentUserId();
        return classTestRepository
                .findByIdAndSchoolClassOwnerId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Test not found: " + id));
    }
}
