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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {
    private final MemberRepository repository;

    private final ClubService clubs;

    public MemberService(ClubService clubs, MemberRepository repository) {
        this.clubs = clubs;
        this.repository = repository;
    }

    public Page<MemberResponse> list(String name, String department, Pageable pageable) {
        Page<Member> members;
        if (!department.isBlank() && !name.isBlank()) {
            members = repository.findByClubIdAndDepartmentAndNameContaining(clubs.currentId(), department, name, pageable);
        } else if (!department.isBlank()) {
            members = repository.findByClubIdAndDepartment(clubs.currentId(), department, pageable);
        } else if (!name.isBlank()) {
            members = repository.findByClubIdAndNameContaining(clubs.currentId(), name, pageable);
        } else {
            members = repository.findByClubId(clubs.currentId(), pageable);
        }
        boolean manage = clubs.canManage();
        return members.map(member -> MemberResponse.from(member, manage));
    }

    public MemberResponse findById(Long id) {
        return MemberResponse.from(getMember(id), clubs.canManage());
    }

    public Member getMember(Long id) {
        return repository.findByIdAndClubId(id, clubs.currentId()).orElseThrow(() -> new MemberNotFoundException(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        checkStudentNumber(request.studentNumber(), null);
        Member saved = repository.save(new Member(null, clubs.currentId(), request.studentNumber(), request.name(),
                request.department(), request.email(), request.phoneNumber()));
        return MemberResponse.from(saved, true);
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = editable(id);
        checkStudentNumber(request.studentNumber(), id);
        member.setStudentNumber(request.studentNumber());
        member.setName(request.name());
        member.setDepartment(request.department());
        member.setEmail(request.email());
        member.setPhoneNumber(request.phoneNumber());
        return MemberResponse.from(member, true);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(editable(id));
    }

    private Member locked(Long id) {
        return repository.findForUpdateByIdAndClubId(id, clubs.currentId())
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    private Member editable(Long id) {
        Member member = locked(id);
        if (member.isClubAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "전체 관리자가 관리자 권한을 해제한 후 변경할 수 있습니다.");
        }
        return member;
    }

    @Transactional
    public MemberResponse changeRole(Long id, boolean promote, String email) {
        if (!clubs.isGlobalAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "전체 관리자만 권한을 변경할 수 있습니다.");
        }
        Member member = locked(id);
        if (!java.util.Objects.equals(member.getEmail(), email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이메일이 변경되었습니다. 목록을 새로고침해 주세요.");
        }
        if (promote && (email == null || !email.matches("(?i)[^@\\s]+@handong[.]ac[.]kr"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "한동대 이메일을 먼저 등록해 주세요.");
        }
        member.setClubAdmin(promote);
        return MemberResponse.from(member, true);
    }

    private void checkStudentNumber(String number, Long currentId) {
        Member existing = repository.findByClubIdAndStudentNumber(clubs.currentId(), number).orElse(null);
        if (existing != null && !existing.getId().equals(currentId)) {
            throw new DuplicateStudentNumberException();
        }
    }
}
