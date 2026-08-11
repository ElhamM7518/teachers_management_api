package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.ClassTestRequest;
import com.elham.teachersmanagementapi.api.dto.ClassTestResponse;
import com.elham.teachersmanagementapi.domain.entity.ClassTest;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ClassTestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolClass", ignore = true)
    ClassTest toEntity(ClassTestRequest request);

    @Mapping(target = "classId", source = "schoolClass.id")
    ClassTestResponse toResponse(ClassTest classTest);

    List<ClassTestResponse> toResponseList(List<ClassTest> tests);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolClass", ignore = true)
    void updateEntity(ClassTestRequest request, @MappingTarget ClassTest classTest);
}
