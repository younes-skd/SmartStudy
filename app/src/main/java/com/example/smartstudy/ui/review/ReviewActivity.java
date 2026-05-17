package com.example.smartstudy.ui.review;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.smartstudy.databinding.ActivityReviewBinding;
import com.example.smartstudy.ui.ViewModelFactory;

import java.io.File;

public class ReviewActivity extends AppCompatActivity {
    private ActivityReviewBinding binding;
    private ReviewAdapter adapter;
    private ReviewViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new ReviewAdapter();
        binding.rvReview.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReview.setAdapter(adapter);

        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(ReviewViewModel.class);

        long quizId = getIntent().getLongExtra("QUIZ_ID", -1L);
        if (quizId <= 0) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        viewModel.load(quizId);
        viewModel.quiz.observe(this, quiz -> {
            if (quiz == null || quiz.getQuestions().isEmpty()) {
                binding.tvEmpty.setVisibility(View.VISIBLE);
                binding.rvReview.setVisibility(View.GONE);
            } else {
                binding.tvEmpty.setVisibility(View.GONE);
                binding.rvReview.setVisibility(View.VISIBLE);
                adapter.setData(quiz.getQuestions(), quiz.getUserAnswers());
                binding.toolbar.setSubtitle(quiz.getTopic() + " · " + quiz.getScore() + "/" + quiz.getQuestions().size());

                if (quiz.hasPhoto()) {
                    File f = new File(quiz.getPhotoPath());
                    if (f.exists()) {
                        binding.ivPhoto.setVisibility(View.VISIBLE);
                        binding.ivPhoto.setImageURI(Uri.fromFile(f));
                    }
                }
            }
        });

        viewModel.error.observe(this, err -> {
            if (err != null) {
                binding.tvEmpty.setVisibility(View.VISIBLE);
                binding.tvEmpty.setText(err);
            }
        });
    }
}
