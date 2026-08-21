package com.laura.habit_tracker.mapper;

import com.laura.habit_tracker.dto.RecordResponse;
import com.laura.habit_tracker.entity.Record;
import org.springframework.stereotype.Component;

@Component
public class RecordMapper {
  public RecordResponse toResponse(Record record) {
    RecordResponse recordResponse = new RecordResponse(record.getId(),
        record.getHabit().getId(), record.getDate());
    return recordResponse;
  }
}
