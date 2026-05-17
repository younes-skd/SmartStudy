package com.example.smartstudy.ui.settings;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.smartstudy.BuildConfig;
import com.example.smartstudy.R;
import com.example.smartstudy.data.AppPrefs;
import com.example.smartstudy.databinding.ActivitySettingsBinding;

public class SettingsActivity extends AppCompatActivity {
    private ActivitySettingsBinding binding;
    private AppPrefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefs = new AppPrefs(this);
        binding.tilOllamaUrl.setHelperText(getString(R.string.settings_ollama_helper, BuildConfig.OLLAMA_DEFAULT_URL));
        binding.etOllamaUrl.setText(prefs.getOllamaUrl());

        binding.btnSave.setOnClickListener(v -> {
            prefs.setOllamaUrl(binding.etOllamaUrl.getText() == null ? "" : binding.etOllamaUrl.getText().toString());
            Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
            finish();
        });

        binding.btnReset.setOnClickListener(v -> {
            prefs.resetOllamaUrl();
            binding.etOllamaUrl.setText(prefs.getOllamaUrl());
        });
    }
}
