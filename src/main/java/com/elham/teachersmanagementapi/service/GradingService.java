package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.GradingItemRequest;
import com.elham.teachersmanagementapi.api.dto.GradingItemResponse;
import com.elham.teachersmanagementapi.api.dto.GradingTitleRequest;
import com.elham.teachersmanagementapi.api.dto.GradingTitleResponse;
import com.elham.teachersmanagementapi.api.mapper.GradingMapper;
import com.elham.teachersmanagementapi.domain.entity.GradingItem;
import com.elham.teachersmanagementapi.domain.entity.GradingTitle;
import com.elham.teachersmanagementapi.domain.entity.SchoolClass;
import com.elham.teachersmanagementapi.domain.enums.GradeInputType;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.GradingItemRepository;
import com.elham.teachersmanagementapi.repository.GradingTitleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GradingService {

    private final GradingTitleRepository gradingTitleRepository;
    private final GradingItemRepository gradingItemRepository;
    private final SchoolClassService schoolClassService;
    private final GradingMapper gradingMapper;

    @Transactional(readOnly = true)
    public List<GradingTitleResponse> getClassGradingList(Long classId) {
        findSchoolClass(classId);
        return gradingMapper.toTitleResponseList(gradingTitleRepository.findBySchoolClassId(classId));
    }

    @Transactional
    public GradingTitleResponse createGradingTitle(GradingTitleRequest request) {
        SchoolClass schoolClass = findSchoolClass(request.classId());
        GradingTitle title = gradingMapper.toTitleEntity(request);
        title.setSchoolClass(schoolClass);
        return gradingMapper.toTitleResponse(gradingTitleRepository.save(title));
    }

    @Transactional
    public GradingTitleResponse updateGradingTitle(Long id, GradingTitleRequest request) {
        GradingTitle title = findTitle(id);
        gradingMapper.updateTitleEntity(request, title);
        if (!title.getSchoolClass().getId().equals(request.classId())) {
            title.setSchoolClass(findSchoolClass(request.classId()));
        }
        return gradingMapper.toTitleResponse(gradingTitleRepository.save(title));
    }

    @Transactional
    public void deleteGradingTitle(Long id) {
        gradingTitleRepository.delete(findTitle(id));
    }

    @Transactional
    public GradingItemResponse createGradingItem(GradingItemRequest request) {
        GradingTitle title = findTitle(request.gradingTitleId());
        GradingItem item = gradingMapper.toItemEntity(request);
        item.setGradingTitle(title);
        return gradingMapper.toItemResponse(gradingItemRepository.save(item));
    }

    @Transactional
    public GradingItemResponse updateGradingItem(Long id, GradingItemRequest request) {
        GradingItem item = findItem(id);
        gradingMapper.updateItemEntity(request, item);
        if (!item.getGradingTitle().getId().equals(request.gradingTitleId())) {
            item.setGradingTitle(findTitle(request.gradingTitleId()));
        }
        return gradingMapper.toItemResponse(gradingItemRepository.save(item));
    }

    @Transactional
    public void deleteGradingItem(Long id) {
        gradingItemRepository.delete(findItem(id));
    }

    @Transactional(readOnly = true)
    public GradeInputType getClassGradeInputType(Long classId) {
        return findSchoolClass(classId).getGradeInputType();
    }

    @Transactional
    public GradeInputType updateClassGradeInputType(Long classId, GradeInputType gradeInputType) {
        SchoolClass schoolClass = findSchoolClass(classId);
        schoolClass.setGradeInputType(gradeInputType);
        return schoolClass.getGradeInputType();
    }

    private GradingTitle findTitle(Long id) {
        GradingTitle title = gradingTitleRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grading title not found: " + id));
        schoolClassService.requireOwnedSchoolClass(title.getSchoolClass().getId());
        return title;
    }

    private GradingItem findItem(Long id) {
        GradingItem item = gradingItemRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grading item not found: " + id));
        schoolClassService.requireOwnedSchoolClass(item.getGradingTitle().getSchoolClass().getId());
        return item;
    }

    private SchoolClass findSchoolClass(Long classId) {
        return schoolClassService.requireOwnedSchoolClass(classId);
    }
}
