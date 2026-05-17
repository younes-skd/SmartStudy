package com.example.smartstudy.ui.quizsetup;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowCompat;
import com.example.smartstudy.databinding.ActivityQuizSetupBinding;
import com.example.smartstudy.ui.quiz.QuizActivity;

import com.example.smartstudy.ui.ViewModelFactory;

public class QuizSetupActivity extends AppCompatActivity {
    private ActivityQuizSetupBinding binding;
    private QuizSetupViewModel viewModel;
    private String selectedSubject = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityQuizSetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(QuizSetupViewModel.class);

        setupCardSelection();

        binding.btnStartQuiz.setOnClickListener(v -> {
            String topic = binding.tilTopic.getEditText().getText().toString();
            
            if (selectedSubject.isEmpty() && topic.isEmpty()) {
                android.widget.Toast.makeText(this, "Please select a subject or enter a topic", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            String finalTopic = selectedSubject.isEmpty() ? topic : selectedSubject + (topic.isEmpty() ? "" : ": " + topic);
            
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("TOPIC", finalTopic);
            startActivity(intent);
            finish();
        });
    }

    private void setupCardSelection() {
        binding.cardAndroid.setOnClickListener(v -> selectCard("Android", binding.cardAndroid));
        binding.cardReact.setOnClickListener(v -> selectCard("React", binding.cardReact));
        binding.cardJava.setOnClickListener(v -> selectCard("Java", binding.cardJava));
        binding.cardKotlin.setOnClickListener(v -> selectCard("Kotlin", binding.cardKotlin));
        binding.cardPython.setOnClickListener(v -> selectCard("Python", binding.cardPython));
        binding.cardNode.setOnClickListener(v -> selectCard("Node.js", binding.cardNode));
    }

    private void selectCard(String subject, com.google.android.material.card.MaterialCardView selectedCard) {
        // Reset all cards
        binding.cardAndroid.setChecked(false);
        binding.cardReact.setChecked(false);
        binding.cardJava.setChecked(false);
        binding.cardKotlin.setChecked(false);
        binding.cardPython.setChecked(false);
        binding.cardNode.setChecked(false);

        // Select new card
        selectedCard.setChecked(true);
        selectedSubject = subject;
    }
}
