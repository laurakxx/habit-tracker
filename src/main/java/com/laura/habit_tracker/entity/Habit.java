package com.laura.habit_tracker.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
public class Habit {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private  Long id;

  private String name;
  private String description;
  private int target;
  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @OneToMany(
      mappedBy = "habit",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY
  )
  private List<Record> records = new ArrayList<>();

  public Habit() {
  }

  public Habit(String name, String description, int target) {
    this.name = name;
    this.description = description;
    this.target = target;
    this.createdAt = LocalDateTime.now();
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
