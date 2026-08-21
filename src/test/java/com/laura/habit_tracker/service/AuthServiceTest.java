package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.auth.LoginRequest;
import com.laura.habit_tracker.dto.auth.LoginResponse;
import com.laura.habit_tracker.dto.auth.RegisterRequest;
import com.laura.habit_tracker.dto.auth.RegisterResponse;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.AuthenticationFailedException;
import com.laura.habit_tracker.repository.UserRepository;
import com.laura.habit_tracker.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock
  private UserRepository userRepository;
  @Mock
  private PasswordEncoder passwordEncoder;
  @Mock
  private JwtService jwtService;

  @InjectMocks
  private UserService userService;

  @Test
  void shouldLogin() {
    LoginRequest request = new LoginRequest(
            "petya@mail.ru",
            "123456");
    User user = mock(User.class);

    when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
    when(user.getPassword()).thenReturn("encodedPassword");
    when(user.getEmail()).thenReturn(request.email());
    when(user.getUsername()).thenReturn("petya");
    when(passwordEncoder.matches(request.password(), "encodedPassword")).thenReturn(true);
    when(jwtService.generateToken(request.email())).thenReturn("token");

    LoginResponse result = userService.login(request);
    assertEquals("token", result.token());
    assertEquals("petya", result.username());
  }
  @Test
  void shouldRegister() {
    RegisterRequest request = new RegisterRequest("petya", "petya@mail.ru", "123456");

    when(userRepository.existsByEmail(request.email())).thenReturn(false);
    when(userRepository.existsByUsername(request.username())).thenReturn(false);
    when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");

    RegisterResponse result = userService.register(request);
    assertEquals("petya", result.username());
    verify(passwordEncoder).encode("123456");
    verify(userRepository).save(any(User.class));
  }
  @Test
  void loginWithWrongPasswordShouldThrowException() {
    LoginRequest request = new LoginRequest("petya@mail.ru", "wrongPassword");
    User user = mock(User.class);

    when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
    when(user.getPassword()).thenReturn("encodedPassword");
    when(passwordEncoder.matches(request.password(), user.getPassword())).thenReturn(false);

    assertThrows(AuthenticationFailedException.class,()->userService.login(request));
  }

}
