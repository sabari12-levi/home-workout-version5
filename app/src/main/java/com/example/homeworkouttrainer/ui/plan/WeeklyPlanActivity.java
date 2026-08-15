package com.example.homeworkouttrainer.ui.plan;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.homeworkouttrainer.databinding.ActivityWeeklyPlanBinding;
import com.example.homeworkouttrainer.utils.WeeklyPlanPreferences;
import com.example.homeworkouttrainer.viewmodel.WeeklyPlanViewModel;

/**
 * Lets the user assign a free-text workout plan to each day of the week.
 */
public class WeeklyPlanActivity extends AppCompatActivity {

    private ActivityWeeklyPlanBinding binding;
    private WeeklyPlanViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWeeklyPlanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        viewModel = new ViewModelProvider(this).get(WeeklyPlanViewModel.class);

        binding.editMonday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[0]));
        binding.editTuesday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[1]));
        binding.editWednesday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[2]));
        binding.editThursday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[3]));
        binding.editFriday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[4]));
        binding.editSaturday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[5]));
        binding.editSunday.setText(viewModel.getPlanForDay(WeeklyPlanPreferences.DAYS[6]));

        binding.buttonSavePlan.setOnClickListener(v -> savePlan());
    }

    private void savePlan() {
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[0], textOf(binding.editMonday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[1], textOf(binding.editTuesday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[2], textOf(binding.editWednesday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[3], textOf(binding.editThursday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[4], textOf(binding.editFriday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[5], textOf(binding.editSaturday));
        viewModel.setPlanForDay(WeeklyPlanPreferences.DAYS[6], textOf(binding.editSunday));

        Toast.makeText(this, "Weekly plan saved", Toast.LENGTH_SHORT).show();
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
