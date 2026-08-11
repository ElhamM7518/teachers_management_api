package com.elham.teachersmanagementapi.service;

import com.elham.teachersmanagementapi.api.dto.AttendanceRequest;
import com.elham.teachersmanagementapi.api.dto.AttendanceResponse;
import com.elham.teachersmanagementapi.api.dto.AttendanceStudentResponse;
import com.elham.teachersmanagementapi.api.dto.CreateClassAttendanceRequest;
import com.elham.teachersmanagementapi.api.dto.StudentAttendanceResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateAttendanceDateRequest;
import com.elham.teachersmanagementapi.api.mapper.AttendanceMapper;
import com.elham.teachersmanagementapi.domain.entity.Attendance;
import com.elham.teachersmanagementapi.domain.entity.SchoolClass;
import com.elham.teachersmanagementapi.domain.entity.Student;
import com.elham.teachersmanagementapi.exception.ConflictException;
import com.elham.teachersmanagementapi.exception.ResourceNotFoundException;
import com.elham.teachersmanagementapi.repository.AttendanceRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mirrors Flutter AttendanceLocalDataSource operations so the remote API
 * can later replace local sqflite calls with minimal Flutter changes.
 */
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final SchoolClassService schoolClassService;
    private final AttendanceMapper attendanceMapper;

    /**
     * Mirrors getClassAttendanceList(classId):
     * - ensure every enrolled student has a row for every existing attendance date
     * - return students with attendances keyed by date string
     */
    @Transactional
    public List<StudentAttendanceResponse> getClassAttendanceList(Long classId) {
        SchoolClass schoolClass = findSchoolClass(classId);
        Set<Student> enrolledStudents = schoolClass.getStudents();

        if (enrolledStudents.isEmpty()) {
            return List.of();
        }

        List<Attendance> existing = attendanceRepository.findBySchoolClassId(classId);
        Set<LocalDate> dates = existing.stream()
                .map(Attendance::getDate)
                .collect(Collectors.toSet());

        // Fill missing student/date combinations (same behavior as Flutter local DS)
        for (Student student : enrolledStudents) {
            for (LocalDate date : dates) {
                boolean exists = existing.stream().anyMatch(a -> a.getStudent().getId().equals(student.getId())
                        && a.getDate().equals(date));
                if (!exists) {
                    Attendance attendance = new Attendance();
                    attendance.setSchoolClass(schoolClass);
                    attendance.setStudent(student);
                    attendance.setDate(date);
                    attendance.setPresent(false);
                    existing.add(attendanceRepository.save(attendance));
                }
            }
        }

        Map<Long, Map<String, AttendanceResponse>> byStudent = new LinkedHashMap<>();
        for (Student student : enrolledStudents) {
            byStudent.put(student.getId(), new LinkedHashMap<>());
        }

        List<Attendance> all = attendanceRepository.findBySchoolClassId(classId);
        for (Attendance attendance : all) {
            Long studentId = attendance.getStudent().getId();
            if (!byStudent.containsKey(studentId)) {
                continue; // attendance for a student no longer enrolled
            }
            AttendanceResponse response = attendanceMapper.toResponse(attendance);
            byStudent.get(studentId).put(response.date().toString(), response);
        }

        List<StudentAttendanceResponse> result = new ArrayList<>();
        for (Student student : enrolledStudents) {
            AttendanceStudentResponse studentDto = attendanceMapper.toStudentResponse(student);
            result.add(new StudentAttendanceResponse(studentDto, byStudent.get(student.getId())));
        }
        return result;
    }

    /**
     * Mirrors createClassAttendance(classId, date):
     * create isPresent=false for every enrolled student; fail if date already exists.
     */
    @Transactional
    public int createClassAttendance(Long classId, CreateClassAttendanceRequest request) {
        SchoolClass schoolClass = findSchoolClass(classId);
        LocalDate date = request.date();

        if (attendanceRepository.existsBySchoolClassIdAndDate(classId, date)) {
            throw new ConflictException("Attendance for this date already exists.");
        }

        Set<Student> students = schoolClass.getStudents();
        if (students.isEmpty()) {
            throw new ConflictException("No students found for this class.");
        }

        for (Student student : students) {
            Attendance attendance = new Attendance();
            attendance.setSchoolClass(schoolClass);
            attendance.setStudent(student);
            attendance.setDate(date);
            attendance.setPresent(false);
            attendanceRepository.save(attendance);
        }
        return students.size();
    }

    /** Mirrors deleteClassAttendance(classId, date). */
    @Transactional
    public void deleteClassAttendance(Long classId, LocalDate date) {
        findSchoolClass(classId);
        attendanceRepository.deleteBySchoolClassIdAndDate(classId, date);
    }

    /** Mirrors updateClassAttendanceDate(classId, oldDate, newDate). */
    @Transactional
    public void updateClassAttendanceDate(Long classId, UpdateAttendanceDateRequest request) {
        findSchoolClass(classId);

        if (attendanceRepository.existsBySchoolClassIdAndDate(classId, request.newDate())) {
            throw new ConflictException("Attendance for this date already exists!");
        }

        List<Attendance> oldRecords =
                attendanceRepository.findBySchoolClassIdAndDate(classId, request.oldDate());
        if (oldRecords.isEmpty()) {
            throw new ResourceNotFoundException("No attendance records found for this date!");
        }

        for (Attendance attendance : oldRecords) {
            attendance.setDate(request.newDate());
        }
        attendanceRepository.saveAll(oldRecords);
    }

    /**
     * Mirrors updateStudentAttendanceStatus(attendance):
     * update if exists, otherwise insert (upsert).
     */
    @Transactional
    public AttendanceResponse updateStudentAttendanceStatus(AttendanceRequest request) {
        SchoolClass schoolClass = findSchoolClass(request.classId());
        Student student = schoolClass.getStudents().stream()
                .filter(s -> s.getId().equals(request.studentId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student " + request.studentId() + " is not enrolled in class " + request.classId()));

        Attendance attendance = attendanceRepository
                .findBySchoolClassIdAndStudentIdAndDate(
                        request.classId(), request.studentId(), request.date())
                .orElseGet(Attendance::new);

        attendance.setSchoolClass(schoolClass);
        attendance.setStudent(student);
        attendance.setDate(request.date());
        attendance.setPresent(request.isPresent());

        return attendanceMapper.toResponse(attendanceRepository.save(attendance));
    }

    private SchoolClass findSchoolClass(Long classId) {
        return schoolClassService.requireOwnedSchoolClass(classId);
    }
}
