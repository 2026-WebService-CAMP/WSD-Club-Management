package com.example.club.controller;


import com.example.club.service.ClubService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final ClubService clubs;

    public AuthController(ClubService clubs) {
        this.clubs = clubs;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof OidcUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인 정보가 없습니다");
        }
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).filter(authority ->
                authority.equals("ROLE_ADMIN") || authority.equals("ROLE_MEMBER")).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "권한을 확인할 수 없습니다"));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", user.getClaimAsString("name"));
        response.put("email", user.getClaimAsString("email"));
        response.put("picture", user.getClaimAsString("picture"));
        response.put("role", role);
        response.put("clubs", clubs.loginClubs());

        return response;
    }
}
