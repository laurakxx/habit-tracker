package com.laura.habit_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class HabitRequest {
  @NotBlank(message="Name is required")
  private String name;
  private String description;
  @Positive(message="Target must be a positive number")
  private int target;

  public HabitRequest(String name, String description, int target) {
    this.name = name;
    this.description = description;
    this.target = target;
  }

  public HabitRequest() {
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public int getTarget() {
    return target;
  }

  public void setTarget(int target) {
    this.target = target;
  }
}
