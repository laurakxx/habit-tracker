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
  @JoinColumn(name = "habit_id", nullable = false)
  private Habit habit;

  @Column(nullable = false)
  private LocalDate date;

  @PrePersist
  public void prePersist() {
    if (this.date == null) {
      this.date = LocalDate.now();
    }
  }

  protected Record() {
  }

  public Record(Habit habit) {
    this.habit = habit;
    this.date = LocalDate.now();
  }

  public Record(Habit habit, LocalDate date) {
    this.habit = habit;
    this.date = date;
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
