package com.example.club.config;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import com.example.club.service.OAuth2UserService;
import com.example.club.service.ClubService;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
public class SecurityConfig {
    @Value("${app.frontend-url}")
    private String frontendUrl;
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, OAuth2UserService oAuth2UserService, ClubService clubs) throws Exception {
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);
        http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler));

        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/oauth2/**", "/login/oauth2/**").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "MEMBER")
                        .requestMatchers("/api/members/*/role").hasRole("ADMIN")
                        .requestMatchers("/api/**").access((authentication, context) ->
                                new AuthorizationDecision(clubs.allowWrite(authentication.get(), context.getRequest().getHeader("X-Club-Id"))))
                        .anyRequest().authenticated()
                );
                http.exceptionHandling(exeption -> exeption
                            .defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), request -> request.getRequestURI().startsWith("/api/")));

                http.oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo ->
                                userInfo.oidcUserService(oAuth2UserService)
                        )
                        .defaultSuccessUrl(frontendUrl, true)
                );

        return http.build();
    }
}
