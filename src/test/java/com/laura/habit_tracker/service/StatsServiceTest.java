package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.StatsResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.Record;
import com.laura.habit_tracker.entity.User;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.RecordRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class StatsServiceTest {
    @Autowired
    private HabitRepository habitRepository;
    @Autowired
    private RecordRepository recordRepository;
    @Autowired
    private StatsService statsService;
    @Test
    void currentStreakShouldCountSequentialDays() {
      User user = new User("petya", "petya@gmail.com", "123456");
      Habit habit = habitRepository.save(new Habit("Water", "Drink 2L", 30, user));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(2)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(1)));
      recordRepository.save(new Record(habit, LocalDate.now()));
      StatsResponse.HabitStats stats = statsService.habitStats(habit.getId());
      assertEquals(3, stats.currentStreak());
    }
    @Test
    void shouldBreakStreakByMissingDay() {
      User user = new User("petya", "petya@gmail.com", "123456");
      Habit habit = habitRepository.save(new Habit("Water", "Drink 2L", 30, user));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(3)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(2)));
      recordRepository.save(new Record(habit, LocalDate.now()));
      StatsResponse.HabitStats stats = statsService.habitStats(habit.getId());
      assertEquals(1, stats.currentStreak());
    }
    @Test
    void shouldReturnCorrectlyBestStreak() {
      User user = new User("petya", "petya@gmail.com", "123456");
      Habit habit = habitRepository.save(new Habit("Water", "Drink 2L", 30, user));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(10)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(9)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(8)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(5)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(4)));
      recordRepository.save(new Record(habit, LocalDate.now().minusDays(1)));
      recordRepository.save(new Record(habit, LocalDate.now()));
      StatsResponse.HabitStats stats = statsService.habitStats(habit.getId());
      assertEquals(3, stats.bestStreak());
    }
  @Test
  void shouldReturnCorrectlyCompletionRate() {
    User user = new User("petya", "petya@gmail.com", "123456");
    LocalDate startDate = LocalDate.now().minusDays(3);
    LocalDateTime createdAt = startDate.atStartOfDay();
    Habit habit = habitRepository.save(new Habit("Water", "Drink 2L", 30, createdAt, user));
    recordRepository.save(new Record(habit, startDate));
    recordRepository.save(new Record(habit, LocalDate.now().minusDays(2)));
    recordRepository.save(new Record(habit, LocalDate.now()));
    StatsResponse.HabitStats stats = statsService.habitStats(habit.getId());
    Long totalDays = ChronoUnit.DAYS.between(startDate, LocalDate.now()) + 1;
    double percent = 3 * 100.0 / totalDays;
    assertEquals(percent, stats.completionRate());
  }

}
