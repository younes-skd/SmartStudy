package com.example.smartstudy.ui.home;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.smartstudy.R;
import com.example.smartstudy.databinding.ActivityHomeBinding;
import com.example.smartstudy.ui.chat.ChatActivity;
import com.example.smartstudy.ui.map.MapActivity;
import com.example.smartstudy.ui.progress.ProgressActivity;
import com.example.smartstudy.ui.quizsetup.QuizSetupActivity;
import com.example.smartstudy.ui.settings.SettingsActivity;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });

        binding.btnChat.setOnClickListener(v -> startActivity(new Intent(this, ChatActivity.class)));
        binding.btnGenerateQuiz.setOnClickListener(v -> startActivity(new Intent(this, QuizSetupActivity.class)));
        binding.btnProgress.setOnClickListener(v -> startActivity(new Intent(this, ProgressActivity.class)));
        binding.btnMap.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));
    }
}
