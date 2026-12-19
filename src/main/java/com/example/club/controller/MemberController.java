package com.example.club.controller;

import com.example.club.dto.Member.MemberRequest;
import com.example.club.dto.Member.MemberResponse;
import com.example.club.service.MemberService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<MemberResponse>> list(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "department", defaultValue = "") String department,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.list(name, department, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MemberResponse> update(@PathVariable("id") Long id, @Valid @RequestBody MemberRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    public record RoleRequest(@jakarta.validation.constraints.NotNull Boolean clubAdmin, String email) {}

    @PatchMapping("/{id}/role")
    public ResponseEntity<MemberResponse> changeRole(@PathVariable("id") Long id,
                                                     @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(service.changeRole(id, request.clubAdmin(), request.email()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
