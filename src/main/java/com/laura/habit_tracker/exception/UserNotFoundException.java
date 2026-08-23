package com.laura.habit_tracker.exception;

public class UserNotFoundException extends RuntimeException{ //404
  public UserNotFoundException (String email) {super("User not found: "+ email);}
}
