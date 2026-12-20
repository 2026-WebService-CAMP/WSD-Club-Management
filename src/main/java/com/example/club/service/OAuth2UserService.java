package com.example.club.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class OAuth2UserService extends OidcUserService {
    @Value("${app.auth.admin-emails}")
    private String adminEmails;

    @Value("${app.clubs.demo}")
    private boolean demo;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest)
        throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = verifiedEmail(oidcUser, demo);

        List<String> admins = new ArrayList<>();
        String[] emailArray = adminEmails.split(",");
        for (String admin : emailArray) {
            admins.add(admin.trim().toLowerCase());
        }

        String role = admins.contains(email.toLowerCase()) ? "ROLE_ADMIN" : "ROLE_MEMBER";

        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority(role)),
                oidcUser.getIdToken(), oidcUser.getUserInfo(), "sub");
    }

    static String verifiedEmail(OidcUser oidcUser, boolean demo) {
        String email = oidcUser.getClaimAsString("email");
        if (!StringUtils.hasText(email) || (!demo && !email.toLowerCase(Locale.ROOT).endsWith("@handong.ac.kr"))) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_email"), "로그인 가능한 이메일을 확인해 주세요");
        }

        Boolean emailVerified = oidcUser.getClaim("email_verified");
        if(!Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_not_verified"), "인증되지 않은 계정입니다.");
        }

        return email;
    }
}
