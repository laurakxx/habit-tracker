package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.auth.LoginRequest;
import com.laura.habit_tracker.dto.auth.LoginResponse;
import com.laura.habit_tracker.dto.auth.RegisterRequest;
import com.laura.habit_tracker.dto.auth.RegisterResponse;
import com.laura.habit_tracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
  private final UserService userService;

  @PostMapping("/register")
  public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
    RegisterResponse response = userService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = userService.login(request);
    return ResponseEntity.ok(response);
  }
}
