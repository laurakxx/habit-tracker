package com.laura.habit_tracker.integration;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.RecordRepository;
import com.laura.habit_tracker.repository.UserRepository;
import com.laura.habit_tracker.service.HabitService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HabitServiceIntegrationTest {

  private static final String EMAIL = "petya@mail.ru";

  @Autowired
  private HabitService habitService;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private HabitRepository habitRepository;

  @Autowired
  private RecordRepository recordRepository;

  @BeforeEach
  void setUp() {
    recordRepository.deleteAll();
    habitRepository.deleteAll();
    userRepository.deleteAll();

    User user = new User("petya", EMAIL, "password");

    userRepository.save(user);

    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(EMAIL, null);

    SecurityContextHolder.getContext().setAuthentication(authentication);
  }

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void shouldCreateHabit() {
    HabitRequest request = new HabitRequest("Water", "Drink 2L", 30);

    HabitResponse response = habitService.create(request);

    assertNotNull(response.id());
    assertEquals("Water", response.name());
    assertEquals("Drink 2L", response.description());
    assertEquals(30, response.target());
  }

  @Test
  void shouldFindByExistingHabitById() {
    HabitRequest request = new HabitRequest("Water", "Drink 2L", 30);

    HabitResponse createdResponse = habitService.create(request);

    HabitResponse findResponse = habitService.findUserHabitById(createdResponse.id());

    assertEquals(createdResponse.id(), findResponse.id());
    assertEquals("Water", findResponse.name());
  }

  @Test
  void shouldThrowExceptionWhenHabitNotFound() {
    assertThrows(HabitNotFoundException.class, () -> habitService.findUserHabitById(9999L));
  }
}