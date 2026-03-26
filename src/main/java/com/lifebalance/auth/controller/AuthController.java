package com.lifebalance.auth.controller;

import com.lifebalance.auth.dto.LoginRequest;
import com.lifebalance.auth.dto.LoginResponse;
import com.lifebalance.security.UserPrincipal;
import jakarta.servlet.http.Cookie;
import com.lifebalance.auth.service.LoginService;
import com.lifebalance.security.CookieUtil;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.lifebalance.security.JwtUtil;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final LoginService loginService;
    private final JwtUtil jwtUtil;

    @GetMapping("/check")
    public ResponseEntity<?> checkAuth(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "id",    principal.getId(),
                "name",  principal.getName(),
                "email", principal.getEmail()
        ));
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return userService.register(user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,
                                   HttpServletResponse response) {

        System.out.println("LOGIN API HIT");

        LoginResponse login = loginService.login(request);

        CookieUtil.addHttpOnlyCookie(response, "accessToken", login.getAccessToken(), 60 * 30);
        CookieUtil.addHttpOnlyCookie(response, "refreshToken", login.getRefreshToken(), 60 * 60 * 24 * 7);

        return ResponseEntity.ok(login);
    }

    //    @PostMapping("/refresh")
//    public RefreshLoginResponse refreshToken(@RequestParam String refreshToken) {
//        return loginService.refreshToken(refreshToken);
//    }
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request,
                                     HttpServletResponse response) {

        String refreshToken = null;

        for (Cookie cookie : request.getCookies()) {

            if ("refreshToken".equals(cookie.getName())) {
                refreshToken = cookie.getValue();
            }
        }

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String email = jwtUtil.extractEmail(refreshToken);

        String newAccessToken = jwtUtil.generateAccessToken(email);

        CookieUtil.addHttpOnlyCookie(
                response,
                "accessToken",
                newAccessToken,
                60 * 30
        );

        return ResponseEntity.ok("Token refreshed");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {

        ResponseCookie accessTokenCookie = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(false) // true in production (https)
                .path("/")
                .maxAge(0)
                .build();

        ResponseCookie refreshTokenCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());

        return ResponseEntity.ok("Logged out successfully");
    }
}