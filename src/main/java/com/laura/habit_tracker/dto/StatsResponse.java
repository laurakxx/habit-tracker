package com.laura.habit_tracker.dto;

import java.time.LocalDate;
import java.util.List;

public class StatsResponse {

  public record HabitStats(
      int currentStreak,
      int bestStreak,
      double completionRate,
      long totalCompletions
  ) {
  }

  public record DailyStats(
      LocalDate date,
      List<DailyHabit> habits
  ) {
  }

  public record DailyHabit(
      Long id,
      String name,
      boolean completed
  ) {
  }
  public record WeekStats(
      List<WeekDayStats> week
  ) {
  }
  public record WeekDayStats(
      LocalDate day,
      long completedCount,
      long totalCount
  ) {
  }
}