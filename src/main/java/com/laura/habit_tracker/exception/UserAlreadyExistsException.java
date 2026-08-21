package com.laura.habit_tracker.exception;

public class UserAlreadyExistsException extends RuntimeException { //409
  public UserAlreadyExistsException(String message) {
    super(message);
  }
}
