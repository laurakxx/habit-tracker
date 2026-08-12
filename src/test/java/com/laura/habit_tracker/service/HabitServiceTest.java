package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
public class HabitServiceTest {
  @Autowired
  private HabitService habitService;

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
    assertThrows(HabitNotFoundException.class, ()-> habitService.findUserHabitById(9999L));
  }
}
