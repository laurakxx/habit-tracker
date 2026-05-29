package com.laura.habit_tracker.entity;

import java.time.LocalDateTime;

public class Habit {
  private Long id;
  private String name;
  private String description;
  private int target;
  private LocalDateTime createdAt;

  public Habit(Long id, String name, String description, int target, LocalDateTime createdAt) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.target = target;
    this.createdAt = createdAt;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public int getTarget() {
    return target;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setTarget(int target) {
    this.target = target;
  }
}
