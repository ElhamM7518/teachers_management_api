package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.AttendanceResponse;
import com.elham.teachersmanagementapi.api.dto.AttendanceStudentResponse;
import com.elham.teachersmanagementapi.domain.entity.Attendance;
import com.elham.teachersmanagementapi.domain.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {

    @Mapping(target = "isPresent", source = "present")
    @Mapping(target = "classId", source = "schoolClass.id")
    @Mapping(target = "studentId", source = "student.id")
    AttendanceResponse toResponse(Attendance attendance);

    @Mapping(target = "photo", source = "photoUrl")
    AttendanceStudentResponse toStudentResponse(Student student);
}
