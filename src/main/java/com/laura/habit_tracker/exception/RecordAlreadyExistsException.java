package com.laura.habit_tracker.exception;

public class RecordAlreadyExistsException extends RuntimeException{
  public RecordAlreadyExistsException(Long habitId) {
    super("Habit with id " + habitId + " already completed today");
  }
}
