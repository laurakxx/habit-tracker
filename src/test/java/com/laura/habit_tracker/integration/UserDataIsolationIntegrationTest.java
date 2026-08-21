package com.laura.habit_tracker.integration;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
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
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserDataIsolationIntegrationTest {

  private TestRestTemplate restTemplate;

  @LocalServerPort
  private int port;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private HabitRepository habitRepository;

  @Autowired
  private RecordRepository recordRepository;

  @BeforeEach
  void clearDatabase() {
    restTemplate = new TestRestTemplate();

    recordRepository.deleteAll();
    habitRepository.deleteAll();
    userRepository.deleteAll();
  }

  @Test
  void aliceShouldNotSeeBobsHabits() {
    registerUser("alice", "alice@gmail.com", "123456");
    registerUser("bob", "bob@gmail.com", "123456");

    String aliceToken =
        loginAndGetToken("alice@gmail.com", "123456");

    String bobToken =
        loginAndGetToken("bob@gmail.com", "123456");

    createHabit(
        aliceToken,
        new HabitRequest(
            "Read books",
            "Read every evening",
            1
        )
    );

    createHabit(
        bobToken,
        new HabitRequest(
            "Morning run",
            "Run before breakfast",
            1
        )
    );

    List<HabitResponse> aliceHabits =
        getHabits(aliceToken);

    List<HabitResponse> bobHabits =
        getHabits(bobToken);

    assertEquals(1, aliceHabits.size());
    assertEquals(
        "Read books",
        aliceHabits.get(0).name()
    );

    assertEquals(1, bobHabits.size());
    assertEquals(
        "Morning run",
        bobHabits.get(0).name()
    );

    assertTrue(
        aliceHabits.stream()
            .noneMatch(habit ->
                habit.name().equals("Morning run")
            )
    );

    assertTrue(
        bobHabits.stream()
            .noneMatch(habit ->
                habit.name().equals("Read books")
            )
    );
  }

  private void registerUser(
      String username,
      String email,
      String password
  ) {
    RegisterRequest request =
        new RegisterRequest(
            username,
            email,
            password
        );

    ResponseEntity<RegisterResponse> response =
        restTemplate.postForEntity(
            url("/api/auth/register"),
            request,
            RegisterResponse.class
        );

    assertEquals(
        HttpStatus.CREATED,
        response.getStatusCode()
    );
  }

  private String loginAndGetToken(
      String email,
      String password
  ) {
    LoginRequest request =
        new LoginRequest(email, password);

    ResponseEntity<LoginResponse> response =
        restTemplate.postForEntity(
            url("/api/auth/login"),
            request,
            LoginResponse.class
        );

    assertEquals(
        HttpStatus.OK,
        response.getStatusCode()
    );

    assertNotNull(response.getBody());
    assertNotNull(response.getBody().token());

    return response.getBody().token();
  }

  private void createHabit(
      String token,
      HabitRequest habitRequest
  ) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);

    HttpEntity<HabitRequest> entity =
        new HttpEntity<>(
            habitRequest,
            headers
        );

    ResponseEntity<HabitResponse> response =
        restTemplate.exchange(
            url("/api/habits"),
            HttpMethod.POST,
            entity,
            HabitResponse.class
        );

    assertEquals(
        HttpStatus.CREATED,
        response.getStatusCode()
    );
  }

  private List<HabitResponse> getHabits(
      String token
  ) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);

    HttpEntity<Void> entity =
        new HttpEntity<>(headers);

    ResponseEntity<List<HabitResponse>> response =
        restTemplate.exchange(
            url("/api/habits"),
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<List<HabitResponse>>() {}
        );

    assertEquals(
        HttpStatus.OK,
        response.getStatusCode()
    );

    assertNotNull(response.getBody());

    return response.getBody();
  }

  private String url(String path) {
    return "http://localhost:" + port + path;
  }
}