package com.laura.habit_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import com.laura.habit_tracker.entity.Record;

public interface RecordRepository extends JpaRepository<Record, Long> {
  List<Record> findByHabitId(Long habitId);
  Boolean existsByHabitIdAndDate(Long habitId, LocalDate date);
  List<Record> findByDate(LocalDate date);
  long countByDate(LocalDate date);
}
