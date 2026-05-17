package com.example.smartstudy.ui.map;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.domain.repository.StudyRepository;

import java.util.List;

public class MapViewModel extends ViewModel {
    public final LiveData<List<Quiz>> quizHistory;

    public MapViewModel(StudyRepository repository) {
        this.quizHistory = repository.getQuizHistory();
    }
}
