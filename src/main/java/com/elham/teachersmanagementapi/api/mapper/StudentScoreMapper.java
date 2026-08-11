package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.StudentScoreResponse;
import com.elham.teachersmanagementapi.domain.entity.StudentScore;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentScoreMapper {

    @Mapping(target = "gradingTitleId", source = "gradingTitle.id")
    @Mapping(target = "gradingItemId", source = "gradingItem.id")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "coefficient", source = "gradingItem.coefficient")
    StudentScoreResponse toResponse(StudentScore score);

    List<StudentScoreResponse> toResponseList(List<StudentScore> scores);
}
