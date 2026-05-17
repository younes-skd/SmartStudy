package com.example.smartstudy.ui.review;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.domain.repository.StudyRepository;

public class ReviewViewModel extends ViewModel {
    private final StudyRepository repository;

    private final MutableLiveData<Quiz> _quiz = new MutableLiveData<>();
    public final LiveData<Quiz> quiz = _quiz;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    public ReviewViewModel(StudyRepository repository) {
        this.repository = repository;
    }

    public void load(long quizId) {
        if (_quiz.getValue() != null) return;
        repository.getQuizById(quizId, new StudyRepository.Callback<Quiz>() {
            @Override public void onResult(Quiz result) { _quiz.postValue(result); }
            @Override public void onError(Throwable t) { _error.postValue(t.getMessage()); }
        });
    }
}
