package com.elham.teachersmanagementapi.api.controller;

import com.elham.teachersmanagementapi.api.dto.AttendanceRequest;
import com.elham.teachersmanagementapi.api.dto.AttendanceResponse;
import com.elham.teachersmanagementapi.api.dto.CreateClassAttendanceRequest;
import com.elham.teachersmanagementapi.api.dto.StudentAttendanceResponse;
import com.elham.teachersmanagementapi.api.dto.UpdateAttendanceDateRequest;
import com.elham.teachersmanagementapi.service.AttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Class attendance sessions and student presence")
public class AttendanceController {

    private final AttendanceService attendanceService;

    /** List attendance for a class (students with per-date presence). */
    @GetMapping("/classes/{classId}/attendance")
    public ResponseEntity<List<StudentAttendanceResponse>> getClassAttendanceList(
            @PathVariable Long classId) {
        return ResponseEntity.ok(attendanceService.getClassAttendanceList(classId));
    }

    /** Create attendance rows for a class on a given date. */
    @PostMapping("/classes/{classId}/attendance")
    public ResponseEntity<Map<String, Integer>> createClassAttendance(
            @PathVariable Long classId, @Valid @RequestBody CreateClassAttendanceRequest request) {
        int created = attendanceService.createClassAttendance(classId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("createdCount", created));
    }

    /** Delete attendance for a class on a given date. */
    @DeleteMapping("/classes/{classId}/attendance")
    public ResponseEntity<Void> deleteClassAttendance(
            @PathVariable Long classId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        attendanceService.deleteClassAttendance(classId, date);
        return ResponseEntity.noContent().build();
    }

    /** Move a class attendance session from one date to another. */
    @PutMapping("/classes/{classId}/attendance/date")
    public ResponseEntity<Void> updateClassAttendanceDate(
            @PathVariable Long classId, @Valid @RequestBody UpdateAttendanceDateRequest request) {
        attendanceService.updateClassAttendanceDate(classId, request);
        return ResponseEntity.noContent().build();
    }

    /** Update a single student's presence for an attendance row. */
    @PutMapping("/attendance/status")
    public ResponseEntity<AttendanceResponse> updateStudentAttendanceStatus(
            @Valid @RequestBody AttendanceRequest request) {
        return ResponseEntity.ok(attendanceService.updateStudentAttendanceStatus(request));
    }
}
