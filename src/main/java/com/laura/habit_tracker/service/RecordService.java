package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.RecordResponse;
import com.laura.habit_tracker.entity.Record;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecordService {
  private static final Logger log = LoggerFactory.getLogger(RecordService.class);
  Map<Long, List<Record>> recordRepository = new HashMap<>(); //id привычки и записи к ней
  HabitService habitService;
  private Long nextId = 1L;

  public RecordService(HabitService habitService) {
    this.habitService = habitService;
  }

  public RecordResponse createRecord(Long habitId) {
    log.info("Создание записи");
    habitService.findById(habitId);
    Record record = new Record(nextId, habitId, LocalDate.now());
    List<Record> records = recordRepository.getOrDefault(habitId, new ArrayList<>());
    records.add(record);
    recordRepository.put(habitId, records);
    nextId++;
    return toResponse(record);
  }
  public List<RecordResponse> getAllByHabitId(Long habitId) {
    log.info("Получение записей по ID привычки");
    habitService.findById(habitId);
    List<Record> records = recordRepository.getOrDefault(habitId, new ArrayList<>());
    List<RecordResponse> recordResponses = records.stream().
        map(this::toResponse).toList();
    return recordResponses;
  }
  private RecordResponse toResponse(Record record) {
    RecordResponse recordResponse = new RecordResponse(record.getId(),
        record.getHabitId(), record.getDate());
    return recordResponse;
  }
}
