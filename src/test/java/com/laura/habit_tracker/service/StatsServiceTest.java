package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.StatsResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.Record;
import com.laura.habit_tracker.repository.RecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {
  private static final Long CURRENT_HABIT_ID = 1L;

  @Mock
  private RecordRepository recordRepository;

  @Mock
  private HabitService habitService;

  @InjectMocks
  private StatsService statsService;

  @Test
  void currentStreakShouldCountSequentialDays() {
    Record firstRecord = mock(Record.class);
    Record secondRecord = mock(Record.class);
    Record thirdRecord = mock(Record.class);
    Habit habit = mock(Habit.class);
    LocalDate today = LocalDate.now();

    when(habitService.getHabitById(CURRENT_HABIT_ID)).thenReturn(habit);
    when(recordRepository.findByHabitId(CURRENT_HABIT_ID)).thenReturn(List.of(firstRecord, secondRecord, thirdRecord));
    when(firstRecord.getDate()).thenReturn(today.minusDays(2));
    when(secondRecord.getDate()).thenReturn(today.minusDays(1));
    when(thirdRecord.getDate()).thenReturn(today);
    when(habit.getCreatedAt()).thenReturn(LocalDateTime.now().minusDays(2));

    StatsResponse.HabitStats stats = statsService.habitStats(CURRENT_HABIT_ID);
    assertEquals(3, stats.currentStreak());

  }
  @Test
  void shouldBreakStreakByMissingDay() {
    Habit habit = mock(Habit.class);
    Record firstRecord = mock(Record.class);
    Record secondRecord = mock(Record.class);
    Record thirdRecord = mock(Record.class);
    LocalDate today = LocalDate.now();

    when(habitService.getHabitById(CURRENT_HABIT_ID)).thenReturn(habit);
    when(recordRepository.findByHabitId(CURRENT_HABIT_ID)).thenReturn(List.of(firstRecord, secondRecord, thirdRecord));
    when(firstRecord.getDate()).thenReturn(today.minusDays(3));
    when(secondRecord.getDate()).thenReturn(today.minusDays(2));
    when(thirdRecord.getDate()).thenReturn(today);
    when(habit.getCreatedAt()).thenReturn(LocalDateTime.now().minusDays(3));

    StatsResponse.HabitStats stats = statsService.habitStats(CURRENT_HABIT_ID);
    assertEquals(1, stats.currentStreak());
  }
  @Test
  void shouldReturnCorrectlyBestStreak() {
    Habit habit = mock(Habit.class);
    Record firstRecord = mock(Record.class);
    Record secondRecord = mock(Record.class);
    Record thirdRecord = mock(Record.class);
    Record fourthRecord = mock(Record.class);
    Record fifthRecord = mock(Record.class);
    Record sixthRecord = mock(Record.class);
    Record seventhRecord = mock(Record.class);
    LocalDate today = LocalDate.now();

    when(habitService.getHabitById(CURRENT_HABIT_ID)).thenReturn(habit);
    when(recordRepository.findByHabitId(CURRENT_HABIT_ID)).thenReturn(List.of(firstRecord, secondRecord, thirdRecord,
        fourthRecord, fifthRecord, sixthRecord, seventhRecord));
    when(firstRecord.getDate()).thenReturn(today.minusDays(10));
    when(secondRecord.getDate()).thenReturn(today.minusDays(9));
    when(thirdRecord.getDate()).thenReturn(today.minusDays(8));
    when(fourthRecord.getDate()).thenReturn(today.minusDays(5));
    when(fifthRecord.getDate()).thenReturn(today.minusDays(4));
    when(sixthRecord.getDate()).thenReturn(today.minusDays(1));
    when(seventhRecord.getDate()).thenReturn(today);
    when(habit.getCreatedAt()).thenReturn(LocalDateTime.now().minusDays(10));

    StatsResponse.HabitStats stats = statsService.habitStats(CURRENT_HABIT_ID);
    assertEquals(3, stats.bestStreak());
  }
  @Test
  void shouldReturnCorrectlyCompletionRate() {
    Habit habit = mock(Habit.class);
    Record firstRecord = mock(Record.class);
    Record secondRecord = mock(Record.class);
    Record thirdRecord = mock(Record.class);
    LocalDate today = LocalDate.now();

    when(habitService.getHabitById(CURRENT_HABIT_ID)).thenReturn(habit);
    when(recordRepository.findByHabitId(CURRENT_HABIT_ID)).thenReturn(List.of(firstRecord, secondRecord, thirdRecord));
    when(firstRecord.getDate()).thenReturn(today.minusDays(3));
    when(secondRecord.getDate()).thenReturn(today.minusDays(2));
    when(thirdRecord.getDate()).thenReturn(today);
    when(habit.getCreatedAt()).thenReturn(LocalDateTime.now().minusDays(3));

    LocalDate startDate = today.minusDays(3);

    StatsResponse.HabitStats stats = statsService.habitStats(CURRENT_HABIT_ID);
    long totalDays = ChronoUnit.DAYS.between(startDate, today) + 1;
    double percent = 3 * 100.0 / totalDays;
    assertEquals(percent, stats.completionRate());
  }

}

