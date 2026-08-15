package com.example.homeworkouttrainer.ui.exercise;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.homeworkouttrainer.data.entity.Category;
import com.example.homeworkouttrainer.data.entity.Exercise;
import com.example.homeworkouttrainer.data.repository.ExerciseRepository;
import com.example.homeworkouttrainer.databinding.ActivityExerciseListBinding;
import com.example.homeworkouttrainer.ui.home.HomeActivity;

import java.util.List;

public class ExerciseListActivity extends AppCompatActivity {

    private ActivityExerciseListBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityExerciseListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        String categoryName = getIntent().getStringExtra(HomeActivity.EXTRA_CATEGORY);
        Category category = categoryName != null
                ? Category.valueOf(categoryName)
                : Category.WITHOUT_EQUIPMENT;

        binding.toolbar.setTitle(category == Category.WITHOUT_EQUIPMENT
                ? "Without Equipment"
                : "With Equipment");

        List<Exercise> exercises = ExerciseRepository.getByCategory(category);

        ExerciseAdapter adapter = new ExerciseAdapter(exercises, exercise -> {
            Intent intent = new Intent(ExerciseListActivity.this, ExerciseDetailActivity.class);
            intent.putExtra(ExerciseDetailActivity.EXTRA_EXERCISE_ID, exercise.getId());
            startActivity(intent);
        });

        binding.recyclerExercises.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerExercises.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
