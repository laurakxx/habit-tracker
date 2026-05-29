package com.laura.habit_tracker.controller;

import com.laura.habit_tracker.dto.RecordResponse;
import com.laura.habit_tracker.service.RecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/habits")
public class RecordController {
  private final RecordService recordService;

  public RecordController(RecordService recordService) {
    this.recordService = recordService;
  }

  @PostMapping("/{habitId}/records")
  public ResponseEntity<RecordResponse> createRecord(@PathVariable Long habitId) {
    RecordResponse recordResponse = recordService.createRecord(habitId);
    return ResponseEntity.status(HttpStatus.CREATED).body(recordResponse);
  }

  @GetMapping("/{habitId}/records")
  public ResponseEntity<List<RecordResponse>> getAllByHabitId(@PathVariable Long habitId) {
    List<RecordResponse> recordResponseList = recordService.getAllByHabitId(habitId);
    return ResponseEntity.ok(recordResponseList);
  }
}
