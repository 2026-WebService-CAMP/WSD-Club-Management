package com.example.club.controller;

import com.example.club.dto.Member.MemberRequest;
import com.example.club.dto.Member.MemberResponse;
import com.example.club.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Member", description = "동아리 회원 관리 API")
@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @Operation(summary = "회원 목록 조회", description = "이름(부분 일치)과 학부(정확히 일치)로 검색하고 페이지 단위로 조회한다.")
    @GetMapping
    public ResponseEntity<Page<MemberResponse>> list(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "department", defaultValue = "") String department,
            @ParameterObject @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.list(name, department, pageable));
    }

    @Operation(summary = "회원 상세 조회")
    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "회원 등록", description = "학번이 이미 있으면 409를 반환한다.")
    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @Operation(summary = "회원 수정")
    @PutMapping("/{id}")
    public ResponseEntity<MemberResponse> update(@PathVariable("id") Long id, @Valid @RequestBody MemberRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @Operation(summary = "회원 삭제", description = "출석 기록이 남아 있는 회원은 삭제할 수 없으며 409를 반환한다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
