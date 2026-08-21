package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.auth.LoginRequest;
import com.laura.habit_tracker.dto.auth.LoginResponse;
import com.laura.habit_tracker.dto.auth.RegisterRequest;
import com.laura.habit_tracker.dto.auth.RegisterResponse;
import com.laura.habit_tracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

  @Operation(
      summary = "Регистрация"
  )
  @ApiResponse(
      responseCode = "201",
      description = "Пользователь создан"
  )
  @ApiResponse(
      responseCode = "409",
      description = "Пользователь с такими данными уже существует"
  )
  @ApiResponse(
      responseCode = "400",
      description = "Некорректные данные запроса"
  )
  @PostMapping("/register")
  public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
    RegisterResponse response = userService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }


  @Operation(
      summary = "Вход"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Пользователь успешно вошёл"
  )
  @ApiResponse(
      responseCode = "401",
      description = "Не удалось войти. Неправильные данные"
  )
  @ApiResponse(
      responseCode = "400",
      description = "Некорректные данные запроса"
  )
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = userService.login(request);
    return ResponseEntity.ok(response);
  }
}
