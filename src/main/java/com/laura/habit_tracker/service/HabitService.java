package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.mapper.HabitMapper;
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
  private final HabitMapper habitMapper;

  @Transactional
  public HabitResponse create (HabitRequest habitRequest) {
    log.info("Creating habit");
    Habit savedHabit = habitRepository.save(habitMapper.toEntity(habitRequest, getCurrentUser()));
    return habitMapper.toResponse(savedHabit);
  }
  @Transactional(readOnly = true)
  public List<HabitResponse> findAllUserHabits() {
    log.info("Getting all habits");
    return habitRepository.findAllByUserId(getCurrentUser().getId()).stream().map(habitMapper::toResponse).toList();
  }
  @Transactional(readOnly = true)
  public HabitResponse findUserHabitById(Long habitId) {
    log.info("Getting habit by ID {}", habitId);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit habit = getHabitById(habitId);
    return habitMapper.toResponse(habit);
  }
  @Transactional
  public HabitResponse update(Long habitId, HabitRequest habitRequest) { //обновление
    log.info("Updating habit by ID {}", habitId);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit updatedHabit = getHabitById(habitId);
    updatedHabit.setName(habitRequest.getName());
    updatedHabit.setDescription(habitRequest.getDescription());
    updatedHabit.setTarget(habitRequest.getTarget());
    Habit savedHabit = habitRepository.save(updatedHabit);
    return habitMapper.toResponse(savedHabit);
  }
  @Transactional
  public void delete(Long habitId) {
    log.info("Deleting habit by ID {}", habitId);

    //Проверяем, что привычка принадлежит текущему пользователю
    Habit habit = getHabitById(habitId);
    habitRepository.delete(habit);
  }

  public Habit getHabitById(Long habitId) {
    return habitRepository.findByIdAndUserId(habitId, getCurrentUser().getId()).orElseThrow(()->new HabitNotFoundException(habitId));
  }
  private User getCurrentUser() {
    String email = SecurityContextHolder.getContext().getAuthentication().getName();
    return userRepository.findByEmail(email).orElseThrow();
  }
}
