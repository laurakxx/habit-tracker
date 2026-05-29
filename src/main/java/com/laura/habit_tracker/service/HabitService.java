package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HabitService {
  private static final Logger log = LoggerFactory.getLogger(HabitService.class);
  private final Map<Long, Habit> habitRepository = new HashMap<>();
  private long nextId = 1L;

  public HabitResponse create (HabitRequest habitRequest) {
    log.info("Creating habit");
    Habit habit = new Habit(nextId, habitRequest.getName(), habitRequest.getDescription(),
        habitRequest.getTarget(), LocalDateTime.now());
    habitRepository.put(nextId, habit);
    HabitResponse habitResponse = toResponse(habit);
    nextId++;
    return habitResponse;
  }
  public List<HabitResponse> findAll() {
    log.info("Getting all habits");
    List<HabitResponse> habitResponseList = habitRepository.values().stream()
        .map(this::toResponse).toList();
    return habitResponseList;
  }
  public HabitResponse findById(Long id) {
    log.info("Getting habit by ID {}",id);
    Habit habit = habitRepository.get(id);
    if(habit==null) throw new HabitNotFoundException("Habit with id " + id + " not found");
    HabitResponse habitResponse = toResponse(habit);
    return habitResponse;
  }
  public HabitResponse update(Long id, HabitRequest habitRequest) { //обновление
    log.info("Updating habit by ID {}",id);
    Habit updatedHabit = habitRepository.get(id);
    if(updatedHabit==null) {
      throw new HabitNotFoundException("Habit with id " + id + " not found");
    }
    updatedHabit.setName(habitRequest.getName());
    updatedHabit.setDescription(habitRequest.getDescription());
    updatedHabit.setTarget(habitRequest.getTarget());
    return toResponse(updatedHabit);
  }
  public void delete(Long id) {
    log.info("Deleting habit by ID {}", id);
    Habit habit = habitRepository.get(id);
    if(habit==null) {
      throw new HabitNotFoundException("Habit with id " + id + " not found");
    }
    habitRepository.remove(id);
  }

  private HabitResponse toResponse(Habit habit) {
    HabitResponse habitResponse = new HabitResponse(habit.getId(), habit.getName(), habit.getDescription(),
    habit.getTarget(), habit.getCreatedAt());
    return habitResponse;
  }


}
