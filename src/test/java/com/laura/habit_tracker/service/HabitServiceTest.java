package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.mapper.HabitMapper;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitServiceTest {
  private static final Long CURRENT_USER_ID = 1L;
  private static final Long CURRENT_HABIT_ID = 1L;
  private static final String EMAIL = "petya@mail.ru";

  @Mock
  User currentUser;

  @Mock
  private HabitRepository habitRepository;

  @Mock
  private HabitMapper habitMapper;

  @Mock
  private UserRepository  userRepository;

  @Mock
  private Authentication authentication;

  @InjectMocks
  private HabitService habitService;


  void setUser() {
    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    securityContext.setAuthentication(authentication);
    SecurityContextHolder.setContext(securityContext);

    when(authentication.getName()).thenReturn(EMAIL);
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(currentUser));
  }
  @Test
  void shouldCreateHabit() {
    setUser();

    HabitRequest request = new HabitRequest("Water", "Drink 2L", 30);
    Habit habit = mock(Habit.class);
    Habit savedHabit = mock(Habit.class);
    HabitResponse expectedResponse = mock(HabitResponse.class);

    when(habitMapper.toEntity(request, currentUser)).thenReturn(habit);
    when(habitRepository.save(habit)).thenReturn(savedHabit);
    when(habitMapper.toResponse(savedHabit)).thenReturn(expectedResponse);

    HabitResponse result = habitService.create(request);

    assertEquals(expectedResponse, result);
    verify(habitMapper).toEntity(request, currentUser);
    verify(habitRepository).save(habit);
    verify(habitMapper).toResponse(savedHabit);
  }
  @Test
  void shouldFindAllUserHabits() {
    setUser();

    Habit firstHabit = mock(Habit.class);
    Habit secondHabit = mock(Habit.class);
    HabitResponse firstResponse = mock(HabitResponse.class);
    HabitResponse secondResponse = mock(HabitResponse.class);

    when(currentUser.getId()).thenReturn(CURRENT_USER_ID);
    when(habitRepository.findAllByUserId(CURRENT_USER_ID)).thenReturn(List.of(firstHabit, secondHabit));
    when(habitMapper.toResponse(firstHabit)).thenReturn(firstResponse);
    when(habitMapper.toResponse(secondHabit)).thenReturn(secondResponse);

    List<HabitResponse> result = habitService.findAllUserHabits();

    assertEquals(firstResponse, result.get(0));
    assertEquals(secondResponse, result.get(1));
    verify(habitMapper).toResponse(firstHabit);
    verify(habitMapper).toResponse(secondHabit);
    verify(habitRepository).findAllByUserId(CURRENT_USER_ID);
  }
  @Test
  void shouldFindUserHabitById(){
    setUser();

    Habit habit = mock(Habit.class);
    HabitResponse expectedResponse = mock(HabitResponse.class);

    when(currentUser.getId()).thenReturn(CURRENT_USER_ID);
    when(habitRepository.findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID)).thenReturn(Optional.of(habit));
    when(habitMapper.toResponse(habit)).thenReturn(expectedResponse);

    HabitResponse result = habitService.findUserHabitById(CURRENT_HABIT_ID);
    assertEquals(expectedResponse, result);
    verify(habitRepository).findByIdAndUserId(CURRENT_HABIT_ID,CURRENT_USER_ID);
  }
  @Test
  void shouldUpdateHabit() {
    setUser();

    HabitRequest request = new HabitRequest("Water", "Drink 2L", 30);
    Habit updatedHabit = mock(Habit.class);
    Habit savedHabit = mock(Habit.class);
    HabitResponse expectedResponse = mock(HabitResponse.class);

    when(currentUser.getId()).thenReturn(CURRENT_USER_ID);
    when(habitRepository.findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID)).thenReturn(Optional.of(updatedHabit));
    when(habitRepository.save(updatedHabit)).thenReturn(savedHabit);
    when(habitMapper.toResponse(savedHabit)).thenReturn(expectedResponse);
    HabitResponse result = habitService.update(CURRENT_HABIT_ID, request);

    assertEquals(expectedResponse, result);
    verify(updatedHabit).setName("Water");
    verify(updatedHabit).setDescription("Drink 2L");
    verify(updatedHabit).setTarget(30);
    verify(habitRepository).save(updatedHabit);
    verify(habitMapper).toResponse(savedHabit);
  }
  @Test
  void shouldDeleteHabit() {
    setUser();

    Habit habit = mock(Habit.class);

    when(currentUser.getId()).thenReturn(CURRENT_USER_ID);
    when(habitRepository.findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID)).thenReturn(Optional.of(habit));

    habitService.delete(CURRENT_HABIT_ID);

    verify(habitRepository).findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID);
    verify(habitRepository).delete(habit);
  }
  @Test
  void shouldReturnHabitNotFoundException() {
    setUser();

    when(currentUser.getId()).thenReturn(CURRENT_USER_ID);
    when(habitRepository.findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID)).thenReturn(Optional.empty());
    assertThrows(HabitNotFoundException.class,()->habitService.findUserHabitById(CURRENT_HABIT_ID));
    verify(habitRepository).findByIdAndUserId(CURRENT_HABIT_ID, CURRENT_USER_ID);
  }
}
