package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.repository.HabitRepository;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HabitService {
  private static final Logger log = LoggerFactory.getLogger(HabitService.class);
  private final HabitRepository habitRepository;

  public HabitService(HabitRepository habitRepository) {
    this.habitRepository = habitRepository;
  }
  @Transactional
  public HabitResponse create (HabitRequest habitRequest) {
    log.info("Creating habit");
    Habit habit = new Habit(habitRequest.getName(), habitRequest.getDescription(), habitRequest.getTarget());
    Habit savedHabit = habitRepository.save(habit);
    return toResponse(savedHabit);
  }
  @Transactional(readOnly = true)
  public List<HabitResponse> findAll() {
    log.info("Getting all habits");
    List<HabitResponse> habitResponseList = habitRepository.findAll().stream().map(this::toResponse).toList();
    return habitResponseList;

  }
  @Transactional(readOnly = true)
  public HabitResponse findById(Long id) {
    log.info("Getting habit by ID {}",id);
    Habit habit = getHabitById(id);
    return toResponse(habit);
  }
  @Transactional
  public HabitResponse update(Long id, HabitRequest habitRequest) { //обновление
    log.info("Updating habit by ID {}",id);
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
    Habit habit = getHabitById(id);
    habitRepository.delete(habit);
  }
  @Transactional(readOnly = true)
  public Habit getEntityById(Long id) {
    return getHabitById(id);
  }

  private HabitResponse toResponse(Habit habit) {
    HabitResponse habitResponse = new HabitResponse(habit.getId(), habit.getName(), habit.getDescription(),
    habit.getTarget(), habit.getCreatedAt());
    return habitResponse;
  }
  private Habit getHabitById(Long id) {
    Habit habit = habitRepository.findById(id).orElseThrow(()->new HabitNotFoundException(id));
    return habit;
  }

}
