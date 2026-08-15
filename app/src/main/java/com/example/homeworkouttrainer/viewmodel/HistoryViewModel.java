package com.example.homeworkouttrainer.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.homeworkouttrainer.data.entity.WorkoutSession;
import com.example.homeworkouttrainer.data.repository.WorkoutRepository;

import java.util.List;

/**
 * Backs the Workout History screen: exposes the full session list and lets
 * the user delete a single entry.
 */
public class HistoryViewModel extends AndroidViewModel {

    private final WorkoutRepository repository;
    private final LiveData<List<WorkoutSession>> allSessions;

    public HistoryViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application);
        allSessions = repository.getAllSessions();
    }

    public LiveData<List<WorkoutSession>> getAllSessions() {
        return allSessions;
    }

    public void deleteSession(int sessionId) {
        repository.deleteById(sessionId);
    }

    public void clearAllHistory() {
        repository.deleteAll();
    }
}
