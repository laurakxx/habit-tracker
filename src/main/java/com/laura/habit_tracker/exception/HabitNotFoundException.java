package com.laura.habit_tracker.exception;

public class HabitNotFoundException extends RuntimeException { //404

  public HabitNotFoundException(Long id) {
    super("Habit with id " + id + " not found");
  }
}
