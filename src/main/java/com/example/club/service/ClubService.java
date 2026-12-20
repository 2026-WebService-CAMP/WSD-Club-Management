package com.example.club.service;

import com.example.club.domain.Member;
import com.example.club.repository.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class ClubService {
    public enum Role { ADMIN, CLUB_ADMIN, MEMBER }
    public record Club(Long id, String name, Role role) {}

    private final List<Club> catalog = new ArrayList<>();
    private final boolean demo;
    private final HttpServletRequest request;
    private final MemberRepository members;

    public ClubService(HttpServletRequest request, MemberRepository members,
                       @Value("${CAMP_CLUBS:1=CAMP,2=포커스,3=어쿠스틱}") String settings,
                       @Value("${app.clubs.demo}") boolean demo) {
        this.demo = demo;
        this.request = request;
        this.members = members;
        if (demo) {
            // 운영용 동아리 ID는 양수이므로 시연 데이터는 음수로 분리한다.
            catalog.add(new Club(-4L, "God's fellows", Role.ADMIN));
            catalog.add(new Club(-5L, "한방스윙스", Role.ADMIN));
            return;
        }
        Set<Long> ids = new HashSet<>();
        for (String entry : settings.split(",")) {
            String[] pair = entry.split("=", 2);
            Long id = Long.valueOf(pair[0].trim());
            if (id < 1 || !ids.add(id) || pair.length != 2 || pair[1].isBlank()) {
                throw new IllegalArgumentException("CAMP_CLUBS 설정을 확인해 주세요.");
            }
            catalog.add(new Club(id, pair[1].trim(), Role.ADMIN));
        }
    }

    public boolean isDemo() { return demo; }

    private OidcUser currentUser() {
        if (!(request.getUserPrincipal() instanceof Authentication auth)
                || !(auth.getPrincipal() instanceof OidcUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        return user;
    }

    public List<Club> available() {
        return available(currentUser(), isGlobalAdmin());
    }

    private List<Club> available(OidcUser user, boolean globalAdmin) {
        if (globalAdmin) return List.copyOf(catalog);
        Map<Long, Role> roles = new HashMap<>();
        if (demo) {
            for (Club profile : catalog) roles.put(profile.id(), Role.MEMBER);
        }
        for (Member member : members.findByEmailIgnoreCase(user.getEmail())) {
            if (!user.getEmail().equalsIgnoreCase(member.getEmail())) continue;
            if (member.isClubAdmin()) roles.put(member.getClubId(), Role.CLUB_ADMIN);
            else roles.putIfAbsent(member.getClubId(), Role.MEMBER);
        }
        return catalog.stream().filter(c -> roles.containsKey(c.id()))
                .map(c -> new Club(c.id(), c.name(), roles.get(c.id()))).toList();
    }

    public boolean isGlobalAdmin() {
        return request.isUserInRole("ADMIN");
    }

    private Club selected() {
        if (request.getAttribute("camp.club") instanceof Club club) return club;
        String id = request.getHeader("X-Club-Id");
        for (Club club : available()) {
            if (club.id().toString().equals(id)) {
                request.setAttribute("camp.club", club);
                return club;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "소속 동아리를 다시 선택해 주세요.");
    }

    public Long currentId() {
        return selected().id();
    }

    public boolean canManage() {
        return selected().role() != Role.MEMBER;
    }

    public boolean allowWrite(Authentication authentication, String id) {
        if (id == null || !(authentication.getPrincipal() instanceof OidcUser user)) return false;
        boolean global = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return available(user, global).stream()
                .anyMatch(c -> c.id().toString().equals(id) && c.role() != Role.MEMBER);
    }
}
