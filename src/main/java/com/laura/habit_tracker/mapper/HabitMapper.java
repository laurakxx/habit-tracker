package com.laura.habit_tracker.mapper;

import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.User;
import org.springframework.stereotype.Component;

@Component
public class HabitMapper {
  public HabitResponse toResponse(Habit habit) {
      return new HabitResponse(
          habit.getId(),
          habit.getName(),
          habit.getDescription(),
          habit.getTarget(),
          habit.getCreatedAt()
      );
  }
  public Habit toEntity(HabitRequest request, User user) {
    return new Habit (request.getName(), request.getDescription(), request.getTarget(), user);
  }
}

