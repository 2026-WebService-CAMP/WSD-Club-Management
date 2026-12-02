package com.example.club.service;

import com.example.club.domain.Activity;
import com.example.club.domain.Attendance;
import com.example.club.domain.Member;
import com.example.club.dto.Attendace.AttendanceCreateRequest;
import com.example.club.dto.Attendace.AttendanceResponse;
import com.example.club.dto.Attendace.AttendanceUpdateRequest;
import com.example.club.exception.ActivityNotFoundException;
import com.example.club.exception.AttendanceNotFoundException;
import com.example.club.exception.DuplicateAttendanceException;
import com.example.club.exception.InvalidAttendanceStatusException;
import com.example.club.repository.ActivityRepository;
import com.example.club.repository.AttendanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 출석 업무 로직.
 * - 출석 기록은 "회원 + 활동 + 상태"이며, 같은 회원·활동의 기록은 하나만 존재한다.
 * - 기록이 없는 회원은 '미체크'로 보고 결석으로 자동 처리하지 않는다.
 */
@Service
public class AttendanceService {
    /** 허용하는 출석 상태 (프론트엔드 ATTENDANCE_STATUSES와 같은 값) */
    private static final List<String> STATUSES = List.of("출석", "지각", "결석", "공결");

    private final AttendanceRepository repository;
    private final ActivityRepository activityRepository;
    private final MemberService memberService;

    public AttendanceService(AttendanceRepository repository, ActivityRepository activityRepository,
                             MemberService memberService) {
        this.repository = repository;
        this.activityRepository = activityRepository;
        this.memberService = memberService;
    }

    /**
     * 활동 하나의 출석 기록 목록. 활동이 없으면 404.
     * 응답에 회원 이름(지연 로딩되는 Member)을 담으므로 트랜잭션 안에서 DTO로 변환한다.
     */
    @Transactional
    public Page<AttendanceResponse> list(Long activityId, Pageable pageable) {
        Activity activity = getActivity(activityId);
        return repository.findByActivity(activity, pageable).map(this::toResponse);
    }

    /** 출석 등록. 회원·활동이 없으면 404, 이미 기록이 있으면 409, 상태값이 잘못되면 400 */
    @Transactional
    public AttendanceResponse create(Long activityId, AttendanceCreateRequest request) {
        checkStatus(request.status());
        Activity activity = getActivity(activityId);
        Member member = memberService.getMember(request.memberId());
        if (repository.findByMemberAndActivity(member, activity).isPresent()) {
            throw new DuplicateAttendanceException();
        }
        Attendance saved = repository.save(new Attendance(null, member, activity, request.status()));
        return toResponse(saved);
    }

    /** 출석 상태 수정. Entity의 updateAttendance로 값을 바꾸면 Dirty Checking으로 UPDATE된다. */
    @Transactional
    public AttendanceResponse update(Long id, AttendanceUpdateRequest request) {
        checkStatus(request.status());
        Attendance attendance = getAttendance(id);
        attendance.updateAttendance(request.status());
        return toResponse(attendance);
    }

    /** 출석 기록 삭제. 삭제하면 해당 회원은 다시 '미체크' 상태가 된다. */
    @Transactional
    public void delete(Long id) {
        repository.delete(getAttendance(id));
    }

    private Attendance getAttendance(Long id) {
        return repository.findById(id).orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    private Activity getActivity(Long id) {
        return activityRepository.findById(id).orElseThrow(() -> new ActivityNotFoundException(id));
    }

    private void checkStatus(String status) {
        if (!STATUSES.contains(status)) {
            throw new InvalidAttendanceStatusException(status);
        }
    }

    /** Entity → Response DTO 변환 */
    private AttendanceResponse toResponse(Attendance attendance) {
        Member member = attendance.getMember();
        return new AttendanceResponse(
                attendance.getId(),
                member.getId(),
                member.getName(),
                String.valueOf(attendance.getActivity().getId()), // 현재 DTO의 activityId 타입이 String
                attendance.getStatus());
    }
}
