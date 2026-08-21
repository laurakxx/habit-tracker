package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.StatsResponse;
import com.laura.habit_tracker.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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


  @Operation(
      summary = "Получить статистику по привычке"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Данные по привычке получены"
  )
  @ApiResponse(
      responseCode = "404",
      description = "Эта привычка не найдена"
  )
  @GetMapping("/habits/{id}/stats")
  public ResponseEntity<StatsResponse.HabitStats> getHabitStats(@PathVariable Long id) {
    StatsResponse.HabitStats response = statsService.habitStats(id);
    return ResponseEntity.ok(response);
  }


  @Operation(
      summary = "Получить статистику за сегодня"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Статистика за сегодня получена"
  )
  @GetMapping("/stats/daily")
  public ResponseEntity<StatsResponse.DailyStats> getDayStats() {
    StatsResponse.DailyStats response = statsService.dayStats();
    return ResponseEntity.ok(response);
  }


  @Operation(
      summary = "Получить статистику за неделю"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Статистика за неделю получена"
  )
  @GetMapping("/stats/week")
  public ResponseEntity<StatsResponse.WeekStats> getWeekStats() {
    StatsResponse.WeekStats response = statsService.weekStats();
    return ResponseEntity.ok(response);
  }
}
