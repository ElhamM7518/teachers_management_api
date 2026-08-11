package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.CreateStudentRequest;
import com.elham.teachersmanagementapi.api.dto.StudentResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateStudentRequest;
import com.elham.teachersmanagementapi.domain.entity.Student;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "photoUrl", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "classes", ignore = true)
    Student toEntity(CreateStudentRequest request);

    StudentResponse toResponse(Student student);

    List<StudentResponse> toResponseList(List<Student> students);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "photoUrl", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "classes", ignore = true)
    void updateEntity(UpdateStudentRequest request, @MappingTarget Student student);
}
