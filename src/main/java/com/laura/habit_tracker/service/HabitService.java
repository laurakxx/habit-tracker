package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.repository.HabitRepository;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class HabitService {
  private static final Logger log = LoggerFactory.getLogger(HabitService.class);
  private final HabitRepository habitRepository;

  public HabitService(HabitRepository habitRepository) {
    this.habitRepository = habitRepository;
  }

  public HabitResponse create (HabitRequest habitRequest) {
    log.info("Creating habit");
    Habit habit = new Habit(habitRequest.getName(), habitRequest.getDescription(),
        habitRequest.getTarget());
    Habit savedHabit = habitRepository.save(habit);
    return toResponse(savedHabit);
  }
  public List<HabitResponse> findAll() {
    log.info("Getting all habits");
    List<HabitResponse> habitResponseList = habitRepository.findAll().stream().map(this::toResponse).toList();
    return habitResponseList;
  }
  public HabitResponse findById(Long id) {
    log.info("Getting habit by ID {}",id);
    Habit habit = habitRepository.findById(id).orElseThrow(()-> new HabitNotFoundException("Habit with id " + id + " not found"));
    return toResponse(habit);
  }
  public HabitResponse update(Long id, HabitRequest habitRequest) { //обновление
    log.info("Updating habit by ID {}",id);
    Habit updatedHabit = habitRepository.findById(id).orElseThrow(()->new HabitNotFoundException("Habit with id " + id + " not found"));
    updatedHabit.setName(habitRequest.getName());
    updatedHabit.setDescription(habitRequest.getDescription());
    updatedHabit.setTarget(habitRequest.getTarget());
    Habit savedHabit = habitRepository.save(updatedHabit);
    return toResponse(savedHabit);
  }
  public void delete(Long id) {
    log.info("Deleting habit by ID {}", id);
    Habit habit = habitRepository.findById(id).orElseThrow(()->new HabitNotFoundException("Habit with id " + id + " not found"));
    habitRepository.delete(habit);
  }
  public Habit getEntityById(Long id) {
    return habitRepository.findById(id).orElseThrow(()-> new HabitNotFoundException("Habit with id " + id + " not found"));
  }

  private HabitResponse toResponse(Habit habit) {
    HabitResponse habitResponse = new HabitResponse(habit.getId(), habit.getName(), habit.getDescription(),
    habit.getTarget(), habit.getCreatedAt());
    return habitResponse;
  }


}
