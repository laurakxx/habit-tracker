package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitService {
  private static final Logger log = LoggerFactory.getLogger(HabitService.class);
  private final HabitRepository habitRepository;
  private final UserRepository userRepository;

  @Transactional
  public HabitResponse create (HabitRequest habitRequest) {
    log.info("Creating habit");
    Habit habit = new Habit(habitRequest.getName(), habitRequest.getDescription(), habitRequest.getTarget(), getCurrentUser());
    Habit savedHabit = habitRepository.save(habit);
    return toResponse(savedHabit);
  }
  @Transactional(readOnly = true)
  public List<HabitResponse> findAllUserHabits() {
    log.info("Getting all habits");
    return habitRepository.findAllByUserId(getCurrentUser().getId()).stream().map(this::toResponse).toList();

  }
  @Transactional(readOnly = true)
  public HabitResponse findUserHabitById(Long id) {
    log.info("Getting habit by ID {}",id);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit habit = getHabitById(id);
    return toResponse(habit);
  }
  @Transactional
  public HabitResponse update(Long id, HabitRequest habitRequest) { //обновление
    log.info("Updating habit by ID {}",id);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit updatedHabit = getHabitById(id);
    updatedHabit.setName(habitRequest.getName());
    updatedHabit.setDescription(habitRequest.getDescription());
    updatedHabit.setTarget(habitRequest.getTarget());
    Habit savedHabit = habitRepository.save(updatedHabit);
    return toResponse(savedHabit);
  }
  @Transactional
  public void delete(Long id) {
    log.info("Deleting habit by ID {}", id);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit habit = getHabitById(id);
    habitRepository.delete(habit);
  }

  private HabitResponse toResponse(Habit habit) {
    return new HabitResponse(habit.getId(), habit.getName(), habit.getDescription(),
    habit.getTarget(), habit.getCreatedAt());
  }
  @Transactional(readOnly = true)
  public Habit getHabitById(Long id) {
    return habitRepository.findByIdAndUserId(id, getCurrentUser().getId()).orElseThrow(()->new HabitNotFoundException(id));
  }
  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).orElseThrow();
  }
}
