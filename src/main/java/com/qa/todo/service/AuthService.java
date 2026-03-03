package com.qa.todo.service;

import com.qa.todo.dto.LoginRequest;
import com.qa.todo.dto.SignupRequest;
import com.qa.todo.dto.UserResponse;
import com.qa.todo.mapper.UserMapper;
import com.qa.todo.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponse signup(SignupRequest request) {
        if (userMapper.existsByUsername(request.getUsername())) {
            throw new RuntimeException("이미 사용 중인 아이디입니다: " + request.getUsername());
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickname(request.getNickname())
                .build();

        userMapper.insert(user);
        return UserResponse.from(user);
    }

    public User login(LoginRequest request) {
        User user = userMapper.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("존재하지 않는 아이디입니다"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다");
        }

        return user;
    }

    public User findById(Long id) {
        return userMapper.findById(id)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
    }

    public User findByUsername(String username) {
        return userMapper.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
    }
}
