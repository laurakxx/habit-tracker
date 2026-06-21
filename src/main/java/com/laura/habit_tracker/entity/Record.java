package com.laura.habit_tracker.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name="records")
public class Record {

  @Id
  @GeneratedValue (strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "habit_id")
  private Habit habit;
  private LocalDate date;

  public Record() {
  }

  public Record(Habit habit) {
    this.habit = habit;
    this.date = LocalDate.now();
  }

  public Long getId() {
    return id;
  }

  public Habit getHabit() {
    return habit;
  }

  public LocalDate getDate() {
    return date;
  }
}
