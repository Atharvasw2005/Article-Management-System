package com.example.ArticalManagementSystem.config;

import com.example.ArticalManagementSystem.Services.JwtService;
import com.example.ArticalManagementSystem.Services.UserService;
import com.example.ArticalManagementSystem.entities.UserEntity;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final JwtService jwtService;

    public OAuth2SuccessHandler(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        // 1. Google user details
        OAuth2User oauth2User =
                (OAuth2User) authentication.getPrincipal();

        String googleId = oauth2User.getAttribute("sub");
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");

        Boolean emailVerified =
                oauth2User.getAttribute("email_verified");

// Google कडून verified email आवश्यक
        if (googleId == null || email == null
                || !Boolean.TRUE.equals(emailVerified)) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Verified email required"
            );
            return;
        }

        // 2. Database मधून user घ्या
        UserEntity user;

        try {
            user = userService.saveOrGetGoogleUser(
                    googleId, email, name);

        } catch (IllegalStateException ex) {

            response.sendError(409,
                    "Account linking required");
            return;
        }

        // 3. User enabled आहे का तपासा
        if (!Boolean.TRUE.equals(user.getEnabled())) {

            response.sendError(403,
                    "Account is disabled");
            return;
        }

        // 4. आपल्या application चा JWT generate करा
        String token = jwtService.generateToken(
                user.getUsername(),
                user.getRole().name()
        );

        // 5. Testing साठी JWT response द्या
        response.setContentType("application/json");

        response.getWriter().write(
                "{\"token\":\"" + token + "\"}"
        );
    }
}