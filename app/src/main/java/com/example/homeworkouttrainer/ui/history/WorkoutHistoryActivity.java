package com.example.homeworkouttrainer.ui.history;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.homeworkouttrainer.databinding.ActivityWorkoutHistoryBinding;
import com.example.homeworkouttrainer.viewmodel.HistoryViewModel;

import java.util.ArrayList;

/**
 * Shows every saved workout session and lets the user delete individual
 * entries from Room.
 */
public class WorkoutHistoryActivity extends AppCompatActivity {

    private ActivityWorkoutHistoryBinding binding;
    private HistoryViewModel viewModel;
    private DeletableHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        viewModel = new ViewModelProvider(this).get(HistoryViewModel.class);

        adapter = new DeletableHistoryAdapter(new ArrayList<>(), session -> confirmDelete(session.getId()));
        binding.recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerHistory.setAdapter(adapter);

        viewModel.getAllSessions().observe(this, sessions -> {
            adapter.submitList(sessions);
            boolean empty = sessions == null || sessions.isEmpty();
            binding.textEmptyHistory.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }

    private void confirmDelete(int sessionId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete workout?")
                .setMessage("This will permanently remove this workout from your history.")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteSession(sessionId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
