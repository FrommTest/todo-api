package com.qa.todo.controller;

import com.qa.todo.dto.LoginRequest;
import com.qa.todo.dto.SignupRequest;
import com.qa.todo.dto.UserResponse;
import com.qa.todo.model.User;
import com.qa.todo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/auth", produces = "application/json")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "인증 API")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @Operation(summary = "회원가입", description = "새로운 사용자를 등록합니다")
    public ResponseEntity<UserResponse> signup(@Valid @RequestBody SignupRequest request) {
        UserResponse response = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "로그인하고 세션을 생성합니다")
    public ResponseEntity<UserResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpSession session) {
        User user = authService.login(request);
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PostMapping("/logout")
    @Operation(summary = "로그아웃", description = "세션을 종료합니다")
    public ResponseEntity<Map<String, String>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "로그아웃 되었습니다"));
    }

    @GetMapping("/me")
    @Operation(summary = "현재 사용자 정보", description = "로그인한 사용자 정보를 반환합니다")
    public ResponseEntity<UserResponse> getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User user = authService.findById(userId);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/check")
    @Operation(summary = "로그인 상태 확인", description = "현재 로그인 상태를 확인합니다")
    public ResponseEntity<Map<String, Object>> checkAuth(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
        User user = authService.findById(userId);
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "user", UserResponse.from(user)
        ));
    }
}
