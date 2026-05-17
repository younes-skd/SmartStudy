package com.example.smartstudy.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import android.location.Location;

import com.example.smartstudy.R;
import com.example.smartstudy.data.LocationProvider;
import com.example.smartstudy.databinding.ActivityQuizBinding;
import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.ui.ViewModelFactory;
import com.example.smartstudy.ui.result.ResultActivity;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private ActivityQuizBinding binding;
    private QuizViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(QuizViewModel.class);

        // Best-effort location capture for the map. No permission prompt here —
        // user opts in by visiting the Map screen first. If permission isn't granted
        // we silently save without coordinates.
        Location last = LocationProvider.getLastKnownLocation(this);
        if (last != null) viewModel.setLocation(last.getLatitude(), last.getLongitude());

        String topic = getIntent().getStringExtra("TOPIC");
        if (topic != null) viewModel.startQuiz(topic);

        observeViewModel();

        binding.btnSubmit.setOnClickListener(v -> {
            int checkedId = binding.rgOptions.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Snackbar.make(binding.main, "Please select an answer", Snackbar.LENGTH_SHORT).show();
                return;
            }
            View radioButton = binding.rgOptions.findViewById(checkedId);
            int index = binding.rgOptions.indexOfChild(radioButton);

            boolean wasLast = viewModel.isFinished();
            // Refresh location right before the (possibly final) submit so we
            // pick up any fix that landed after onCreate.
            Location fresh = LocationProvider.getLastKnownLocation(this);
            if (fresh != null) viewModel.setLocation(fresh.getLatitude(), fresh.getLongitude());

            viewModel.submitAnswer(index);

            if (!wasLast) {
                binding.rgOptions.clearCheck();
            }
            // If wasLast, we wait for savedQuizId before navigating.
        });
    }

    private void observeViewModel() {
        viewModel.isLoading.observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSubmit.setEnabled(!isLoading);
            binding.tvLoadingHint.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.quiz.observe(this, quiz -> {
            if (quiz != null && !quiz.getQuestions().isEmpty()) updateQuestionUI(quiz);
        });

        viewModel.currentQuestionIndex.observe(this, index -> {
            Quiz currentQuiz = viewModel.quiz.getValue();
            if (currentQuiz != null) updateQuestionUI(currentQuiz);
        });

        viewModel.error.observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Snackbar.make(binding.main, getString(R.string.error_generic, error), Snackbar.LENGTH_LONG).show();
                binding.btnSubmit.postDelayed(this::finish, 1500);
            }
        });

        viewModel.savedQuizId.observe(this, quizId -> {
            if (quizId == null) return;
            navigateToResult(quizId);
        });
    }

    private void updateQuestionUI(Quiz quiz) {
        int index = viewModel.currentQuestionIndex.getValue() != null ? viewModel.currentQuestionIndex.getValue() : 0;
        if (index >= quiz.getQuestions().size()) return;

        Quiz.Question question = quiz.getQuestions().get(index);
        binding.tvQuestion.setText(question.getText());
        binding.tvProgressLabel.setText(getString(R.string.review_title) /* "Review" not used here */);
        binding.tvProgressLabel.setText((index + 1) + " / " + quiz.getQuestions().size());
        binding.quizProgress.setProgress((int) (((float) (index + 1) / quiz.getQuestions().size()) * 100));

        binding.rgOptions.removeAllViews();
        List<String> options = question.getOptions();
        for (int i = 0; i < options.size(); i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(options.get(i));
            rb.setId(View.generateViewId());
            rb.setPadding(8, 16, 8, 16);
            binding.rgOptions.addView(rb);
        }
    }

    private void navigateToResult(long quizId) {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("SCORE", viewModel.getScore());
        Quiz q = viewModel.quiz.getValue();
        intent.putExtra("TOTAL", q != null ? q.getQuestions().size() : 0);
        intent.putExtra("QUIZ_ID", quizId);
        startActivity(intent);
        finish();
    }
}
