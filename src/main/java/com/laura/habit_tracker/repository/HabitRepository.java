package com.laura.habit_tracker.repository;

import com.laura.habit_tracker.entity.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HabitRepository extends JpaRepository<Habit, Long> {
  List<Habit> findAllByUserId(Long id);
  Optional<Habit> findByIdAndUserId(Long habitId, Long userId);
  int countByUserId(Long id);
}
