package com.laura.habit_tracker.service;

import com.laura.habit_tracker.dto.StatsResponse;
import com.laura.habit_tracker.entity.Habit;
import com.laura.habit_tracker.entity.Record;
import com.laura.habit_tracker.exception.HabitNotFoundException;
import com.laura.habit_tracker.repository.HabitRepository;
import com.laura.habit_tracker.repository.RecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatsService {
  private final HabitRepository habitRepository;
  private final RecordRepository recordRepository;

  public StatsService(HabitRepository habitRepository, RecordRepository recordRepository) {
    this.habitRepository = habitRepository;
    this.recordRepository = recordRepository;
  }
  @Transactional(readOnly = true)
  public StatsResponse.HabitStats habitStats(Long habitId){
    Habit habit = habitRepository.findById(habitId).orElseThrow(()->new HabitNotFoundException(habitId));
    List<Record> records = recordRepository.findByHabitId(habitId);
    long totalCompletions = records.size();
    int currentStreak = calculateCurrentStreak(records);
    int bestStreak = calculateBestStreak(records);
    double completionRate = calculateCompletionRate(records, habit);
    StatsResponse.HabitStats statsResponse = new StatsResponse.HabitStats(currentStreak, bestStreak, completionRate, records.size());
    return statsResponse;
  }
  private int calculateCurrentStreak(List<Record> records) {
    List<LocalDate> dates = records.stream().map(Record::getDate).sorted().toList();
    LocalDate currentDay = LocalDate.now();
    int streak = 0;
    while(dates.contains(currentDay)) {
      streak++;
      currentDay = currentDay.minusDays(1);
    }
    return streak;
  }
  private int calculateBestStreak(List<Record> records) {
    List<LocalDate> dates = records.stream().map(Record::getDate).sorted().toList();
    if(dates.isEmpty()) {
      return 0;
    }
    LocalDate lastDay = dates.get(0);
    int streak = 1;
    int bestStreak = 1;
    for(int i=1; i<dates.size(); i++) {
      if (dates.get(i).equals(lastDay.plusDays(1))) {
        streak++;
      }
      else{
        streak=1;
      }
      lastDay = dates.get(i);
      if(streak>bestStreak){
        bestStreak = streak;
      }
    }
    return bestStreak;
  }
  private double calculateCompletionRate(List<Record> records, Habit habit){
    LocalDate createdAt = habit.getCreatedAt().toLocalDate();
    int completedDays = records.size();
    Long totalDays = ChronoUnit.DAYS.between(createdAt, LocalDate.now())+1;
    if (totalDays <= 0) {
      return 0.0;
    }
    double completionRate = completedDays * 100.0 / totalDays;
    return completionRate;
  }

  @Transactional(readOnly = true)
  public StatsResponse.DailyStats dayStats() {
    LocalDate currentDay = LocalDate.now();

    List<Habit> habits = habitRepository.findAll();
    List<Record> todayRecords = recordRepository.findByDate(currentDay);
    List<StatsResponse.DailyHabit> dailyStats = new ArrayList<>();

    for(Habit habit:habits) {
      boolean completed =false;
      for(Record record: todayRecords) {
        if(habit.getId().equals(record.getHabit().getId())) {
          completed = true;
          break;
        }
      }
      StatsResponse.DailyHabit dailyHabit= new StatsResponse.DailyHabit(habit.getId(), habit.getName(), completed);
      dailyStats.add(dailyHabit);
    }
    return new StatsResponse.DailyStats(currentDay, dailyStats);
  }
  @Transactional(readOnly = true)
  public StatsResponse.WeekStats weekStats() {
    List<StatsResponse.WeekDayStats> week = new ArrayList<>();
    LocalDate currentDay = LocalDate.now();
    long completedCount;
    long totalCount = habitRepository.count();
    for(int i=6; i>=0; i--) {
      LocalDate dayForStats = currentDay.minusDays(i);
      completedCount = recordRepository.countByDate(dayForStats);
      StatsResponse.WeekDayStats stats = new StatsResponse.WeekDayStats(dayForStats, completedCount, totalCount);
      week.add(stats);
    }
    return new StatsResponse.WeekStats(week);
  }
}

