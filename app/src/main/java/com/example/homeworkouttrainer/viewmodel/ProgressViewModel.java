package com.example.homeworkouttrainer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Transformations;

import com.example.homeworkouttrainer.data.entity.WorkoutSession;
import com.example.homeworkouttrainer.data.repository.WorkoutRepository;
import com.example.homeworkouttrainer.utils.BadgeCalculator;

import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Backs the Progress screen: all-time totals, weekly stats, current vs
 * previous calendar month stats, streak (with badge tier), and the full
 * workout history — all read live from Room.
 */
public class ProgressViewModel extends AndroidViewModel {

    private final WorkoutRepository repository;

    private final LiveData<List<WorkoutSession>> allSessions;
    private final LiveData<Integer> totalWorkouts;
    private final LiveData<Integer> totalSets;
    private final LiveData<Integer> totalReps;
    private final LiveData<Double> totalCalories;
    private final LiveData<List<WorkoutSession>> weeklySessions;
    private final LiveData<List<WorkoutSession>> currentMonthSessions;
    private final LiveData<List<WorkoutSession>> previousMonthSessions;
    private final MediatorLiveData<Integer> workoutStreak = new MediatorLiveData<>();
    private final LiveData<String> streakBadge;

    public ProgressViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application);

        allSessions = repository.getAllSessions();
        totalWorkouts = repository.getTotalWorkoutCount();
        totalSets = repository.getTotalSets();
        totalReps = repository.getTotalReps();
        totalCalories = repository.getTotalCaloriesBurned();

        long now = System.currentTimeMillis();
        weeklySessions = repository.getSessionsBetween(startOfDaysAgo(7), now);

        long[] currentMonthRange = calendarMonthRange(0);
        long[] previousMonthRange = calendarMonthRange(-1);
        currentMonthSessions = repository.getSessionsBetween(currentMonthRange[0], currentMonthRange[1]);
        previousMonthSessions = repository.getSessionsBetween(previousMonthRange[0], previousMonthRange[1]);

        workoutStreak.addSource(allSessions, sessions -> workoutStreak.setValue(calculateStreak(sessions)));
        streakBadge = Transformations.map(workoutStreak, BadgeCalculator::getStreakBadge);
    }

    private long[] calendarMonthRange(int monthOffset) {
        Calendar start = Calendar.getInstance();
        start.add(Calendar.MONTH, monthOffset);
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = (Calendar) start.clone();
        end.add(Calendar.MONTH, 1);
        end.add(Calendar.MILLISECOND, -1);

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }

    // Counts consecutive workout days ending today (or yesterday, if today's workout
    // hasn't happened yet). A single isolated missed day is treated as a scheduled
    // rest day and doesn't break the streak — but two missed days in a row does.
    private int calculateStreak(List<WorkoutSession> sessions) {
        if (sessions == null || sessions.isEmpty()) return 0;

        Set<String> workoutDays = new HashSet<>();
        java.text.SimpleDateFormat dayKeyFormat = new java.text.SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        for (WorkoutSession session : sessions) {
            workoutDays.add(dayKeyFormat.format(new Date(session.getDateMillis())));
        }

        Calendar cursor = Calendar.getInstance();
        if (!workoutDays.contains(dayKeyFormat.format(cursor.getTime()))) {
            cursor.add(Calendar.DAY_OF_YEAR, -1);
        }

        int streak = 0;
        int missedInARow = 0;

        while (true) {
            boolean worked = workoutDays.contains(dayKeyFormat.format(cursor.getTime()));
            if (worked) {
                streak++;
                missedInARow = 0;
            } else {
                missedInARow++;
                if (missedInARow >= 2) break;
            }
            cursor.add(Calendar.DAY_OF_YEAR, -1);
        }

        return streak;
    }

    private long startOfDaysAgo(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -days);
        return calendar.getTimeInMillis();
    }

    public LiveData<List<WorkoutSession>> getAllSessions() { return allSessions; }
    public LiveData<Integer> getTotalWorkouts() { return totalWorkouts; }
    public LiveData<Integer> getTotalSets() { return totalSets; }
    public LiveData<Integer> getTotalReps() { return totalReps; }
    public LiveData<Double> getTotalCalories() { return totalCalories; }
    public LiveData<List<WorkoutSession>> getWeeklySessions() { return weeklySessions; }
    public LiveData<List<WorkoutSession>> getCurrentMonthSessions() { return currentMonthSessions; }
    public LiveData<List<WorkoutSession>> getPreviousMonthSessions() { return previousMonthSessions; }
    public LiveData<Integer> getWorkoutStreak() { return workoutStreak; }
    public LiveData<String> getStreakBadge() { return streakBadge; }
}
