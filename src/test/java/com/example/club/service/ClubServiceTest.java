package com.example.club.service;

import com.example.club.domain.Member;
import com.example.club.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClubServiceTest {
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MemberRepository members = mock(MemberRepository.class);
    private final ClubService clubs = new ClubService(request, members, "1=CAMP,2=포커스,3=어쿠스틱", false);

    ClubServiceTest() {
        OidcUser user = mock(OidcUser.class);
        when(user.getEmail()).thenReturn("student@handong.ac.kr");
        request.setUserPrincipal(new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    @Test
    void onlyRegisteredClubsAreSelectable() {
        when(members.findByEmailIgnoreCase("student@handong.ac.kr")).thenReturn(List.of(
                new Member(1L, 1L, "123", "A", "CS", "student@handong.ac.kr", null),
                new Member(2L, 3L, "123", "A", "CS", "student@handong.ac.kr", null)));
        assertEquals(List.of(1L, 3L), clubs.available().stream().map(ClubService.Club::id).toList());
        request.addHeader("X-Club-Id", "2");
        assertEquals(403, assertThrows(ResponseStatusException.class, clubs::currentId).getStatusCode().value());
        request.removeHeader("X-Club-Id");
        request.addHeader("X-Club-Id", "3");
        assertEquals(3L, clubs.currentId());
    }

    @Test
    void noMembershipDoesNotGrantDefaultAccess() {
        assertTrue(clubs.available().isEmpty());
        request.addHeader("X-Club-Id", "1");
        assertEquals(403, assertThrows(ResponseStatusException.class, clubs::currentId).getStatusCode().value());
    }

    @Test
    void adminMustAlsoSelectAClub() {
        request.addUserRole("ADMIN");
        assertEquals(3, clubs.available().size());
        assertEquals(403, assertThrows(ResponseStatusException.class, clubs::currentId).getStatusCode().value());
    }

    private Member registered(long clubId) {
        return new Member(clubId, clubId, "123", "A", "CS", "student@handong.ac.kr", null);
    }

    @Test
    void managementIsScopedToOneClub() {
        Member manager = registered(1);
        manager.setClubAdmin(true);
        when(members.findByEmailIgnoreCase(manager.getEmail())).thenReturn(List.of(manager, registered(2)));
        request.addHeader("X-Club-Id", "1");
        assertTrue(clubs.allowWrite((org.springframework.security.core.Authentication) request.getUserPrincipal(), request.getHeader("X-Club-Id")));
        request.removeAttribute("camp.club");
        request.removeHeader("X-Club-Id");
        request.addHeader("X-Club-Id", "2");
        assertFalse(clubs.allowWrite((org.springframework.security.core.Authentication) request.getUserPrincipal(), request.getHeader("X-Club-Id")));
        assertEquals(2L, clubs.currentId());
        assertNull(com.example.club.dto.Member.MemberResponse.from(manager, false).email());
    }

    @Test
    void onlyGlobalAdminCanAssignAndRevoke() {
        Member member = registered(1);
        MemberService service = new MemberService(clubs, members);
        when(members.findByEmailIgnoreCase(member.getEmail())).thenReturn(List.of(member));
        when(members.findForUpdateByIdAndClubId(1L, 1L)).thenReturn(java.util.Optional.of(member));
        request.addHeader("X-Club-Id", "1");
        assertThrows(ResponseStatusException.class, () -> service.changeRole(1L, true, member.getEmail()));
        request.addUserRole("ADMIN");
        assertThrows(ResponseStatusException.class, () -> service.changeRole(1L, true, "other@handong.ac.kr"));
        assertTrue(service.changeRole(1L, true, member.getEmail()).clubAdmin());
        assertThrows(ResponseStatusException.class, () -> service.delete(1L));
        assertFalse(service.changeRole(1L, false, member.getEmail()).clubAdmin());
    }

    @Test
    void demoOnlyShowsTwoIsolatedClubs() {
        ClubService service = new ClubService(request, members, "1=CAMP", true);
        assertEquals(List.of("God's fellows", "한방스윙스"),
                service.available().stream().map(ClubService.Club::name).toList());
        var auth = (org.springframework.security.core.Authentication) request.getUserPrincipal();
        assertFalse(service.allowWrite(auth, "-4"));
        request.addHeader("X-Club-Id", "4");
        assertThrows(ResponseStatusException.class, service::currentId);
        Member manager = registered(-4);
        manager.setClubAdmin(true);
        when(members.findByEmailIgnoreCase(manager.getEmail())).thenReturn(List.of(manager, registered(1)));
        assertTrue(service.allowWrite(auth, "-4"));
        assertFalse(service.allowWrite(auth, "-5"));
        request.addUserRole("ADMIN");
        assertEquals(List.of(-4L, -5L), service.available().stream().map(ClubService.Club::id).toList());
        assertThrows(ResponseStatusException.class, service::currentId);
    }

    @Test
    void demoSelectionUsesOnlyTheTwoProfilesEvenWithExistingMemberships() {
        ClubService service = new ClubService(request, members, "1=CAMP,2=포커스,3=어쿠스틱", true);
        when(members.findByEmailIgnoreCase("student@handong.ac.kr"))
                .thenReturn(List.of(registered(1), registered(2), registered(3)));
        for (Long id : List.of(-4L, -5L)) {
            request.removeAttribute("camp.club");
            request.removeHeader("X-Club-Id");
            request.addHeader("X-Club-Id", id.toString());
            assertEquals(id, service.currentId());
            assertFalse(service.canManage());
        }
        request.addUserRole("ADMIN");
        assertEquals(List.of("God's fellows", "한방스윙스"),
                service.available().stream().map(ClubService.Club::name).toList());
    }

    @Test
    void verifiedExternalEmailIsAcceptedOnlyForDemo() {
        OidcUser user = mock(OidcUser.class);
        when(user.getClaimAsString("email")).thenReturn("guest@gmail.com");
        when(user.getClaim("email_verified")).thenReturn(true);
        assertEquals("guest@gmail.com", OAuth2UserService.verifiedEmail(user, true));
        assertThrows(org.springframework.security.oauth2.core.OAuth2AuthenticationException.class,
                () -> OAuth2UserService.verifiedEmail(user, false));
        when(user.getClaim("email_verified")).thenReturn(false);
        assertThrows(org.springframework.security.oauth2.core.OAuth2AuthenticationException.class,
                () -> OAuth2UserService.verifiedEmail(user, true));
    }
}
