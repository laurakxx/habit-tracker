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

  @Column(nullable = false)
  private String name;
  private String description;

  @Column(nullable = false)
  private int target;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;

  @PrePersist
  public void prePersist() {
    if (this.createdAt == null) {
      this.createdAt = LocalDateTime.now();
    }
  }

  @OneToMany(
      mappedBy = "habit",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY
  )
  private List<Record> records = new ArrayList<>();

  protected Habit() {
  }

  public Habit(String name, String description, int target) {
    this.name = name;
    this.description = description;
    this.target = target;
    this.createdAt = LocalDateTime.now();
  }

  public Habit(String name, String description, int target, LocalDateTime createdAt) {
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
