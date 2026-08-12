package com.laura.habit_tracker.integration;

import com.laura.habit_tracker.dto.auth.LoginRequest;
import com.laura.habit_tracker.dto.auth.LoginResponse;
import com.laura.habit_tracker.dto.auth.RegisterRequest;
import com.laura.habit_tracker.dto.auth.RegisterResponse;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.RecordRepository;
import com.laura.habit_tracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class AuthIntegrationTest {

  @Autowired
  private TestRestTemplate restTemplate;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private HabitRepository habitRepository;

  @Autowired
  private RecordRepository recordRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @BeforeEach
  void clearDatabase() {
    recordRepository.deleteAll();
    habitRepository.deleteAll();
    userRepository.deleteAll();
  }
  private final String rawPassword = "123456";

  @Test
  void registrationShouldSavePasswordAsHash() {
    registerUser();
    String encodedPassword = userRepository.findByEmail("petya@mail.ru").orElseThrow().getPassword();
    assertNotEquals(rawPassword, encodedPassword);
    assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
  }

  @Test
  void loginWithCorrectPasswordShouldReturnToken() {
    registerUser();

    LoginRequest loginRequest = new LoginRequest("petya@mail.ru", rawPassword);
    ResponseEntity<LoginResponse> loginResponse = restTemplate.postForEntity(
        "/api/auth/login",
        loginRequest,
        LoginResponse.class
    );
    assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
    assertNotNull(loginResponse.getBody().token());
  }

  @Test
  void loginWithWrongPasswordShouldReturn401() {
    registerUser();
    LoginRequest loginRequest = new LoginRequest("petya@mail.ru", "wrongPassword");
    ResponseEntity<String> response =restTemplate.postForEntity(
        "/api/auth/login",
        loginRequest,
        String.class
    );
    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
  }

  @Test
  void habitsWithoutTokenShouldReturn401() {
    registerUser();
    LoginRequest loginRequest = new LoginRequest("petya@mail.ru", rawPassword);
    ResponseEntity<String> loginResponse = restTemplate.postForEntity(
        "/api/auth",
        loginRequest,
        String.class
    );
    assertEquals(HttpStatus.UNAUTHORIZED, loginResponse.getStatusCode());
  }
  private void registerUser() {
    RegisterRequest request = new RegisterRequest("petya", "petya@mail.ru", rawPassword);
    ResponseEntity<RegisterResponse> response = restTemplate.postForEntity(
        "/api/auth/register",
        request,
        RegisterResponse.class
    );
  }
}