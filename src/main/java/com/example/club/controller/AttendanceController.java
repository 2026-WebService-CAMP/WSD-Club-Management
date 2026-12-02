package com.example.club.controller;

import com.example.club.dto.Attendace.AttendanceCreateRequest;
import com.example.club.dto.Attendace.AttendanceResponse;
import com.example.club.dto.Attendace.AttendanceUpdateRequest;
import com.example.club.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AttendanceController {
    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping("/activities/{activityId}/attendances")
    public ResponseEntity<Page<AttendanceResponse>> list(
            @PathVariable("activityId") Long activityId,
            @ParameterObject @PageableDefault(size = 100, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.list(activityId, pageable));
    }

    @PostMapping("/activities/{activityId}/attendances")
    public ResponseEntity<AttendanceResponse> create(@PathVariable("activityId") Long activityId,
                                                     @Valid @RequestBody AttendanceCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(activityId, request));
    }

    @PutMapping("/attendances/{id}")
    public ResponseEntity<AttendanceResponse> update(@PathVariable("id") Long id,
                                                     @Valid @RequestBody AttendanceUpdateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/attendances/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
