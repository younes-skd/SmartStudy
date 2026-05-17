package com.example.smartstudy.ui.quizsetup;

import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.repository.StudyRepository;

public class QuizSetupViewModel extends ViewModel {
    private final StudyRepository repository;

    public QuizSetupViewModel(StudyRepository repository) {
        this.repository = repository;
    }
    // Quiz configuration logic
}
