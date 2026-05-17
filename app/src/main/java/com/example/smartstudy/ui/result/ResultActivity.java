package com.example.smartstudy.ui.result;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartstudy.R;
import com.example.smartstudy.data.CameraHelper;
import com.example.smartstudy.databinding.ActivityResultBinding;
import com.example.smartstudy.ui.ViewModelFactory;
import com.example.smartstudy.ui.home.HomeActivity;
import com.example.smartstudy.ui.review.ReviewActivity;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;

public class ResultActivity extends AppCompatActivity {
    private ActivityResultBinding binding;
    private ResultViewModel viewModel;

    private long quizId = -1L;
    private File pendingPhotoFile;
    private Uri pendingPhotoUri;

    private final ActivityResultLauncher<Uri> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (Boolean.TRUE.equals(success) && pendingPhotoFile != null && quizId > 0) {
                    String path = pendingPhotoFile.getAbsolutePath();
                    viewModel.setPhoto(quizId, path);
                } else if (pendingPhotoFile != null && pendingPhotoFile.exists()
                        && pendingPhotoFile.length() == 0) {
                    // Camera cancelled — clean up empty placeholder.
                    //noinspection ResultOfMethodCallIgnored
                    pendingPhotoFile.delete();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(ResultViewModel.class);

        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 0);
        quizId = getIntent().getLongExtra("QUIZ_ID", -1L);

        binding.tvScore.setText(score + " / " + total);

        if (quizId > 0) {
            binding.btnReview.setVisibility(View.VISIBLE);
            binding.btnReview.setOnClickListener(v -> {
                Intent intent = new Intent(this, ReviewActivity.class);
                intent.putExtra("QUIZ_ID", quizId);
                startActivity(intent);
            });
        } else {
            binding.btnReview.setVisibility(View.GONE);
            binding.btnTakePhoto.setVisibility(View.GONE);
        }

        binding.btnTakePhoto.setOnClickListener(v -> launchCamera());

        viewModel.photoPath.observe(this, path -> {
            if (path != null && !path.isEmpty()) showPhoto(path);
        });
        viewModel.error.observe(this, err -> {
            if (err != null) Snackbar.make(binding.main, err, Snackbar.LENGTH_LONG).show();
        });

        binding.btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void launchCamera() {
        if (quizId <= 0) return;
        Intent probe = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (probe.resolveActivity(getPackageManager()) == null) {
            Snackbar.make(binding.main, R.string.camera_unavailable, Snackbar.LENGTH_SHORT).show();
            return;
        }
        try {
            pendingPhotoFile = CameraHelper.newPhotoFile(this, quizId);
            pendingPhotoUri = CameraHelper.uriForFile(this, pendingPhotoFile);
            takePhotoLauncher.launch(pendingPhotoUri);
        } catch (Exception e) {
            Snackbar.make(binding.main, getString(R.string.camera_failed) + " " + e.getMessage(),
                    Snackbar.LENGTH_LONG).show();
        }
    }

    private void showPhoto(String path) {
        File f = new File(path);
        if (!f.exists()) return;
        binding.ivPhoto.setVisibility(View.VISIBLE);
        binding.ivPhoto.setImageURI(Uri.fromFile(f));
        binding.btnTakePhoto.setText(R.string.retake_selfie);
    }
}
