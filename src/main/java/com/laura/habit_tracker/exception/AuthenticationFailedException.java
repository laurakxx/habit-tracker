package com.laura.habit_tracker.exception;

public class AuthenticationFailedException extends RuntimeException { //401

  public AuthenticationFailedException(String message) {
    super(message);
  }
}
