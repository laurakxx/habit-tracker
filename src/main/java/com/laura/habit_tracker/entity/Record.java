package com.laura.habit_tracker.entity;

import java.time.LocalDate;

public class Record {
  private Long id;
  private Long habitId;
  private LocalDate date;

  public Record(Long id, Long habitId, LocalDate date) {
    this.id = id;
    this.habitId = habitId;
    this.date = date;
  }

  public Long getId() {
    return id;
  }

  public Long getHabitId() {
    return habitId;
  }

  public LocalDate getDate() {
    return date;
  }
}
