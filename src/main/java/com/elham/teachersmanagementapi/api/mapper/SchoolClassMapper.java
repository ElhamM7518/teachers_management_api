package com.elham.teachersmanagementapi.api.mapper;

import com.elham.teachersmanagementapi.api.dto.ClassScheduleResponse;
import com.elham.teachersmanagementapi.api.dto.CreateScheduleRequest;
import com.elham.teachersmanagementapi.api.dto.CreateSchoolClassRequest;
import com.elham.teachersmanagementapi.api.dto.SchoolClassResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateSchoolClassRequest;
import com.elham.teachersmanagementapi.domain.entity.ClassSchedule;
import com.elham.teachersmanagementapi.domain.entity.SchoolClass;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = StudentMapper.class)
public interface SchoolClassMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "photoUrl", ignore = true)
    @Mapping(target = "students", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "schedules", source = "schedules")
    SchoolClass toEntity(CreateSchoolClassRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "schoolClass", ignore = true)
    ClassSchedule toScheduleEntity(CreateScheduleRequest request);

    ClassScheduleResponse toScheduleResponse(ClassSchedule schedule);

    List<ClassScheduleResponse> toScheduleResponseList(List<ClassSchedule> schedules);

    SchoolClassResponse toResponse(SchoolClass schoolClass);

    List<SchoolClassResponse> toResponseList(List<SchoolClass> classes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "photoUrl", ignore = true)
    @Mapping(target = "schedules", ignore = true)
    @Mapping(target = "students", ignore = true)
    @Mapping(target = "owner", ignore = true)
    void updateEntity(UpdateSchoolClassRequest request, @MappingTarget SchoolClass schoolClass);

    @AfterMapping
    default void linkSchedulesToClass(@MappingTarget SchoolClass schoolClass) {
        if (schoolClass.getSchedules() == null) {
            schoolClass.setSchedules(new ArrayList<>());
            return;
        }
        for (ClassSchedule schedule : schoolClass.getSchedules()) {
            schedule.setSchoolClass(schoolClass);
            syncWeekdayFromDateTime(schedule);
        }
    }

    /**
     * Replaces schedules in-place so orphanRemoval deletes removed rows.
     * Pass {@code null} to leave existing schedules unchanged.
     */
    default void replaceSchedules(SchoolClass schoolClass, List<CreateScheduleRequest> schedules) {
        if (schedules == null) {
            return;
        }
        schoolClass.getSchedules().clear();
        for (CreateScheduleRequest request : schedules) {
            ClassSchedule schedule = toScheduleEntity(request);
            schedule.setSchoolClass(schoolClass);
            syncWeekdayFromDateTime(schedule);
            schoolClass.getSchedules().add(schedule);
        }
    }

    /**
     * Persist weekday derived from datetime (ISO Mon=1 .. Sun=7) so DB CHECK and
     * calendar filters stay consistent even if the client sends a mismatched weekday.
     */
    default void syncWeekdayFromDateTime(ClassSchedule schedule) {
        if (schedule.getDatetime() != null) {
            schedule.setWeekday(schedule.getDatetime().getDayOfWeek().getValue());
        }
    }
}
