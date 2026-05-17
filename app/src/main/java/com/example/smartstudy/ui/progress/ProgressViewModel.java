package com.example.smartstudy.ui.progress;

import androidx.lifecycle.ViewModel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.domain.repository.StudyRepository;
import java.util.List;

public class ProgressViewModel extends ViewModel {
    private final StudyRepository repository;
    public final LiveData<List<Quiz>> quizHistory;

    public ProgressViewModel(StudyRepository repository) {
        this.repository = repository;
        this.quizHistory = repository.getQuizHistory();
    }
}
