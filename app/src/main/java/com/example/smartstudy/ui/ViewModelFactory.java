package com.example.smartstudy.ui;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.smartstudy.data.AppPrefs;
import com.example.smartstudy.data.local.AppDatabase;
import com.example.smartstudy.data.repository.StudyRepositoryImpl;
import com.example.smartstudy.domain.repository.StudyRepository;
import com.example.smartstudy.ui.chat.ChatViewModel;
import com.example.smartstudy.ui.home.HomeViewModel;
import com.example.smartstudy.ui.map.MapViewModel;
import com.example.smartstudy.ui.progress.ProgressViewModel;
import com.example.smartstudy.ui.quiz.QuizViewModel;
import com.example.smartstudy.ui.quizsetup.QuizSetupViewModel;
import com.example.smartstudy.ui.result.ResultViewModel;
import com.example.smartstudy.ui.review.ReviewViewModel;
import com.example.smartstudy.ui.splash.SplashViewModel;

public class ViewModelFactory implements ViewModelProvider.Factory {
    private final StudyRepository repository;

    public ViewModelFactory(StudyRepository repository) {
        this.repository = repository;
    }

    public static ViewModelFactory getInstance(Context context) {
        AppDatabase database = AppDatabase.getDatabase(context);
        AppPrefs prefs = new AppPrefs(context);
        StudyRepository repository = new StudyRepositoryImpl(database.quizDao(), prefs.getOllamaUrl());
        return new ViewModelFactory(repository);
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(SplashViewModel.class)) {
            return (T) new SplashViewModel();
        } else if (modelClass.isAssignableFrom(HomeViewModel.class)) {
            return (T) new HomeViewModel();
        } else if (modelClass.isAssignableFrom(ChatViewModel.class)) {
            return (T) new ChatViewModel(repository);
        } else if (modelClass.isAssignableFrom(QuizSetupViewModel.class)) {
            return (T) new QuizSetupViewModel(repository);
        } else if (modelClass.isAssignableFrom(QuizViewModel.class)) {
            return (T) new QuizViewModel(repository);
        } else if (modelClass.isAssignableFrom(ResultViewModel.class)) {
            return (T) new ResultViewModel(repository);
        } else if (modelClass.isAssignableFrom(ProgressViewModel.class)) {
            return (T) new ProgressViewModel(repository);
        } else if (modelClass.isAssignableFrom(ReviewViewModel.class)) {
            return (T) new ReviewViewModel(repository);
        } else if (modelClass.isAssignableFrom(MapViewModel.class)) {
            return (T) new MapViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
