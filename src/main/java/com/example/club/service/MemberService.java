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

/**
 * 회원 업무 로직.
 * Controller에는 DTO(MemberResponse)를 반환하고, HTTP 응답 코드는 Controller가 정한다.
 */
@Service
public class MemberService {
    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    /** 이름은 부분 일치, 학부는 정확히 일치. 둘 다 비어 있으면 전체 조회 */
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

    /** Entity 조회. 없으면 404 예외. (출석 등 다른 Service에서도 사용) */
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

    /** 영속 상태의 Entity 값을 바꾸면 트랜잭션 종료 시 Dirty Checking으로 UPDATE된다. (save 호출 없음) */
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

    /** 같은 학번이 다른 회원에게 있으면 409 예외 */
    private void checkStudentNumber(String number, Long currentId) {
        Member existing = repository.findByStudentNumber(number).orElse(null);
        if (existing != null && !existing.getId().equals(currentId)) {
            throw new DuplicateStudentNumberException();
        }
    }
}
