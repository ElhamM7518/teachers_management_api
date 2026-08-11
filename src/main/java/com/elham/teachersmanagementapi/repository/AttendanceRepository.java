package com.elham.teachersmanagementapi.repository;

import com.elham.teachersmanagementapi.domain.entity.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findBySchoolClassId(Long classId);

    List<Attendance> findBySchoolClassIdAndDate(Long classId, LocalDate date);

    boolean existsBySchoolClassIdAndDate(Long classId, LocalDate date);

    Optional<Attendance> findBySchoolClassIdAndStudentIdAndDate(
            Long classId, Long studentId, LocalDate date);

    void deleteBySchoolClassIdAndDate(Long classId, LocalDate date);
}
