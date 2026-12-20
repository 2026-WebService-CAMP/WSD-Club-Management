package com.example.club.service;

import com.example.club.domain.*;
import com.example.club.dto.Member.MemberRequest;
import com.example.club.dto.Attendance.AttendanceCreateRequest;
import com.example.club.exception.*;
import com.example.club.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CampWorkflowTest {
    @Test
    void roundTripAndDeleteFile(@TempDir Path directory) throws Exception {
        var storage = new FileStorageService(directory.toString());
        var input = new MockMultipartFile("files", "report.txt", "text/plain", "CAMP 2026".getBytes());
        var attachment = storage.store(new Activity(1L,-4L,"Study",null,null,null,null), input);
        assertArrayEquals(input.getBytes(), storage.load(attachment).getContentAsByteArray());
        storage.delete(attachment);
        assertThrows(AttachmentNotFoundException.class, () -> storage.load(attachment));
    }

    @Test
    void rejectUnsupportedExtension(@TempDir Path directory) {
        var storage = new FileStorageService(directory.toString());
        var input = new MockMultipartFile("files", "test.xyz", "text/plain", new byte[]{1});
        assertThrows(InvalidFileException.class, () -> storage.store(null, input));
    }

    @Test
    void createReadUpdateDeleteMemberThroughService() {
        var clubs = mock(ClubService.class);
        when(clubs.currentId()).thenReturn(-4L);
        when(clubs.canManage()).thenReturn(true);
        var repo = mock(MemberRepository.class);
        var service = new MemberService(clubs, repo);
        when(repo.save(any(Member.class))).thenAnswer(call -> {
            Member item = call.getArgument(0);
            item.setId(10L);
            return item;
        });
        var created = service.create(new MemberRequest("123","Kim","CS",null,null));
        assertEquals(10L, created.id());
        var saved = org.mockito.ArgumentCaptor.forClass(Member.class);
        verify(repo).save(saved.capture());
        var member = saved.getValue();
        assertEquals(-4L, member.getClubId());
        when(repo.findByIdAndClubId(10L,-4L)).thenReturn(Optional.of(member));
        when(repo.findForUpdateByIdAndClubId(10L,-4L)).thenReturn(Optional.of(member));
        assertEquals("Kim",service.findById(10L).name());
        assertEquals("Lee",service.update(10L,new MemberRequest("123","Lee","CS",null,null)).name());
        service.delete(10L);
        verify(repo).delete(member);
    }

    @Test
    void rejectDuplicateAttendance() {
        var clubs = mock(ClubService.class);
        when(clubs.currentId()).thenReturn(-4L);
        var activities = mock(ActivityRepository.class);
        var attendance = mock(AttendanceRepository.class);
        var members = mock(MemberService.class);
        var a = new Activity(1L,-4L,"Study",null,null,null,null);
        var m = new Member(10L,-4L,"123","Kim","CS",null,null);
        when(activities.findByIdAndClubId(1L,-4L)).thenReturn(Optional.of(a));
        when(members.getMember(10L)).thenReturn(m);
        when(attendance.findByMemberAndActivity(m,a)).thenReturn(Optional.of(new Attendance(2L,m,a,"출석")));
        var service = new AttendanceService(clubs,attendance,activities,members);
        assertThrows(DuplicateAttendanceException.class, () -> service.create(1L,new AttendanceCreateRequest(10L,"지각")));
        verify(attendance,never()).save(any());
    }

    @Test
    void combinedSearchScopesAndHidesPrivateFields() {
        var clubs = mock(ClubService.class);
        when(clubs.currentId()).thenReturn(-5L);
        var repo = mock(MemberRepository.class);
        var page = org.springframework.data.domain.PageRequest.of(0,5);
        var member = new Member(1L,-5L,"123","Kim","CS","test@example.com","000");
        when(repo.findByClubIdAndDepartmentAndNameContaining(-5L,"CS","Ki",page))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(member),page,1));
        var result = new MemberService(clubs,repo).list("Ki","CS",page);
        assertEquals(1L,result.getTotalElements());
        var item = result.getContent().get(0);
        assertEquals("Kim",item.name());
        assertNull(item.email());
        assertNull(item.phoneNumber());
        assertNull(item.studentNumber());
    }
}
