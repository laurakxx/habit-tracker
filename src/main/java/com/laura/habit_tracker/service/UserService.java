package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.auth.LoginRequest;
import com.laura.habit_tracker.dto.auth.LoginResponse;
import com.laura.habit_tracker.dto.auth.RegisterRequest;
import com.laura.habit_tracker.dto.auth.RegisterResponse;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.AuthenticationFailedException;
import com.laura.habit_tracker.exception.UserAlreadyExistsException;
import com.laura.habit_tracker.repository.UserRepository;
import com.laura.habit_tracker.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  @Transactional(readOnly = true)
  public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByEmail(request.email()).orElseThrow(()->new AuthenticationFailedException("Invalid email or password"));
    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new AuthenticationFailedException("Invalid email or password");
    }
    String token = jwtService.generateToken(user.getEmail());
    return new LoginResponse(token, user.getUsername());
  }

  @Transactional
  public RegisterResponse register(RegisterRequest request) {
    if(userRepository.existsByEmail(request.email()) || userRepository.existsByUsername(request.username())){
      throw new UserAlreadyExistsException("User already exists");
    }
    String encodedPassword = passwordEncoder.encode(request.password());
    User user = new User(request.username(), request.email(), encodedPassword);
    userRepository.save(user);
    return new RegisterResponse(user.getUsername());
  }
}
