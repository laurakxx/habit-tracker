package com.laura.habit_tracker.exception;

public class RecordAlreadyExistsException extends RuntimeException{ //409
  public RecordAlreadyExistsException(Long habitId) {
    super("Habit with id " + habitId + " already completed today");
  }
}
