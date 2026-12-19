package com.example.club.service;

import com.example.club.domain.Activity;
import com.example.club.domain.Attendance;
import com.example.club.domain.Member;
import com.example.club.dto.Attendance.AttendanceCreateRequest;
import com.example.club.dto.Attendance.AttendanceResponse;
import com.example.club.dto.Attendance.AttendanceUpdateRequest;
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

@Service
public class AttendanceService {
    private static final List<String> STATUSES = List.of("출석", "지각", "결석", "공결");

    private final AttendanceRepository repository;
    private final ActivityRepository activityRepository;
    private final MemberService memberService;

    private final ClubService clubs;

    public AttendanceService(ClubService clubs, AttendanceRepository repository, ActivityRepository activityRepository,
                             MemberService memberService) {
        this.clubs = clubs;
        this.repository = repository;
        this.activityRepository = activityRepository;
        this.memberService = memberService;
    }

    @Transactional
    public Page<AttendanceResponse> list(Long activityId, Pageable pageable) {
        Activity activity = getActivity(activityId);
        return repository.findByActivity(activity, pageable).map(this::toResponse);
    }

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

    @Transactional
    public AttendanceResponse update(Long id, AttendanceUpdateRequest request) {
        checkStatus(request.status());
        Attendance attendance = getAttendance(id);
        attendance.updateAttendance(request.status());
        return toResponse(attendance);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getAttendance(id));
    }

    private Attendance getAttendance(Long id) {
        return repository.findByIdAndActivity_ClubId(id, clubs.currentId()).orElseThrow(() -> new AttendanceNotFoundException(id));
    }

    private Activity getActivity(Long id) {
        return activityRepository.findByIdAndClubId(id, clubs.currentId()).orElseThrow(() -> new ActivityNotFoundException(id));
    }

    private void checkStatus(String status) {
        if (!STATUSES.contains(status)) {
            throw new InvalidAttendanceStatusException(status);
        }
    }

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
