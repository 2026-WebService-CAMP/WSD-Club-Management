package com.example.club.service;

import com.example.club.domain.Member;
import com.example.club.dto.Member.MemberRequest;
import com.example.club.dto.Member.MemberResponse;
import com.example.club.exception.DuplicateStudentNumberException;
import com.example.club.exception.MemberNotFoundException;
import com.example.club.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {
    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    public Page<MemberResponse> list(String name, String department, Pageable pageable) {
        Page<Member> members;
        if (!department.isBlank() && !name.isBlank()) {
            members = repository.findByDepartmentAndNameContaining(department, name, pageable);
        } else if (!department.isBlank()) {
            members = repository.findByDepartment(department, pageable);
        } else if (!name.isBlank()) {
            members = repository.findByNameContaining(name, pageable);
        } else {
            members = repository.findAll(pageable);
        }
        return members.map(MemberResponse::from);
    }

    public MemberResponse findById(Long id) {
        return MemberResponse.from(getMember(id));
    }

    public Member getMember(Long id) {
        return repository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        checkStudentNumber(request.studentNumber(), null);
        Member saved = repository.save(new Member(null, request.studentNumber(), request.name(),
                request.department(), request.email(), request.phoneNumber()));
        return MemberResponse.from(saved);
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = getMember(id);
        checkStudentNumber(request.studentNumber(), id);
        member.setStudentNumber(request.studentNumber());
        member.setName(request.name());
        member.setDepartment(request.department());
        member.setEmail(request.email());
        member.setPhoneNumber(request.phoneNumber());
        return MemberResponse.from(member);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getMember(id));
    }

    private void checkStudentNumber(String number, Long currentId) {
        Member existing = repository.findByStudentNumber(number).orElse(null);
        if (existing != null && !existing.getId().equals(currentId)) {
            throw new DuplicateStudentNumberException();
        }
    }
}
