package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.StatsResponse;
import com.laura.habit_tracker.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatsController {
  private final StatsService statsService;

  public StatsController(StatsService statsService) {
    this.statsService = statsService;
  }

  @GetMapping("/habits/{id}/stats")
  public ResponseEntity<StatsResponse.HabitStats> getHabitStats(@PathVariable Long id) {
    StatsResponse.HabitStats response = statsService.habitStats(id);
    return ResponseEntity.ok(response);
  }
  @GetMapping("/stats/daily")
  public ResponseEntity<StatsResponse.DailyStats> getDayStats() {
    StatsResponse.DailyStats response = statsService.dayStats();
    return ResponseEntity.ok(response);
  }
  @GetMapping("/stats/week")
  public ResponseEntity<StatsResponse.WeekStats> getWeekStats() {
    StatsResponse.WeekStats response = statsService.weekStats();
    return ResponseEntity.ok(response);
  }
}
