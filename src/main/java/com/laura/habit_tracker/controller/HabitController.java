package com.laura.habit_tracker.controller;


import com.laura.habit_tracker.dto.HabitRequest;
import com.laura.habit_tracker.dto.HabitResponse;
import com.laura.habit_tracker.service.HabitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/habits")
public class HabitController {

  private final HabitService habitService;
  public HabitController(HabitService habitService) {
    this.habitService = habitService;
  }

  @Operation(
      summary = "Создать привычку"
  )
  @ApiResponse(
      responseCode = "201",
      description = "Привычка создана"
  )
  @ApiResponse(
      responseCode = "400",
      description = "Некорректные данные запроса"
  )
  @PostMapping
  public ResponseEntity<HabitResponse> create(@Valid @RequestBody HabitRequest request) {

    HabitResponse createdResponse = habitService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdResponse); //201
  }


  @Operation(
      summary = "Получить привычки",
      description = "Получить все привычки данного пользователя"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Привычки получены"
  )
  @GetMapping
  public ResponseEntity<List<HabitResponse>> findAll() {
    List<HabitResponse> habitResponseList = habitService.findAllUserHabits();
    return ResponseEntity.ok(habitResponseList); //200
  }


  @Operation(
      summary = "Получить привычку по ID"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Привычка получена"
  )
  @ApiResponse(
      responseCode = "404",
      description = "Привычка не найдена"
  )
  @GetMapping("/{id}")
  public ResponseEntity<HabitResponse> findById(@PathVariable Long id) {
    //@PathVariable Берёт значение из пути URL (id).
    HabitResponse habitResponse = habitService.findUserHabitById(id);
    return ResponseEntity.ok(habitResponse); //200
  }


  @Operation(
      summary = "Обновить привычку"
  )
  @ApiResponse(
      responseCode = "200",
      description = "Привычка обновлена"
  )
  @ApiResponse(
      responseCode = "404",
      description = "Привычка не найдена"
  )
  @ApiResponse(
      responseCode = "400",
      description = "Некорректные данные запроса"
  )
  @PutMapping("/{id}")
  public ResponseEntity<HabitResponse> update(@PathVariable Long id, @Valid @RequestBody HabitRequest request) {
    HabitResponse habitResponse = habitService.update(id, request);
    return ResponseEntity.ok(habitResponse); //200
  }


  @Operation(
      summary = "Удалить привычку"
  )
  @ApiResponse(
      responseCode = "204",
      description = "Привычка удалена"
  )
  @ApiResponse(
      responseCode = "404",
      description = "Привычка не найдена"
  )
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    habitService.delete(id);
    return ResponseEntity.noContent().build(); //204
  }
}
