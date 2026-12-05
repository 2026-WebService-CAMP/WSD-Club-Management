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

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest)
        throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String email = oidcUser.getClaimAsString("email");

        if(!StringUtils.hasText(email) || !email.toLowerCase().endsWith("@handong.ac.kr")) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_email"), "한동대 계정으로만 접근이 가능합니다");
        }

        Boolean emailVerified = oidcUser.getClaim("email_verified");
        if(!Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_not_verified"), "인증되지 않은 계정입니다.");
        }

        List<String> admins = new ArrayList<>();
        String[] emailArray = adminEmails.split(",");
        for (String admin : emailArray) {
            admins.add(admin.trim().toLowerCase());
        }

        String role = admins.contains(email.toLowerCase()) ? "ROLE_ADMIN" : "ROLE_MEMBER";

        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority(role)),
                oidcUser.getIdToken(), oidcUser.getUserInfo(), "sub");
    }
}
