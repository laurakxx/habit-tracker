package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.RecordResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.Record;
import com.laura.habit_tracker.exception.RecordAlreadyExistsException;
import com.laura.habit_tracker.repository.RecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RecordService {
  private static final Logger log = LoggerFactory.getLogger(RecordService.class);
  private final RecordRepository recordRepository; //id привычки и записи к ней
  private final HabitService habitService;


  public RecordService(RecordRepository recordRepository, HabitService habitService) {
    this.recordRepository = recordRepository;
    this.habitService = habitService;
  }
  @Transactional
  public RecordResponse createRecord(Long habitId) {
    log.info("Создание записи");
    if(recordRepository.existsByHabitIdAndDate(habitId, LocalDate.now())){
      throw new RecordAlreadyExistsException(habitId);
    }
    Habit habit = habitService.getEntityById(habitId);
    Record record = new Record(habit);
    Record savedRecord = recordRepository.save(record);
    return toResponse(savedRecord);
  }
  @Transactional(readOnly = true)
  public List<RecordResponse> getAllByHabitId(Long habitId) {
    log.info("Получение записей по ID привычки");
    habitService.findById(habitId);
    List<Record> records = recordRepository.findByHabitId(habitId);
    List<RecordResponse> recordResponses = records.stream().
        map(this::toResponse).toList();
    return recordResponses;
  }
  private RecordResponse toResponse(Record record) {
    RecordResponse recordResponse = new RecordResponse(record.getId(),
        record.getHabit().getId(), record.getDate());
    return recordResponse;
  }
}
