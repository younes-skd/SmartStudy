package com.example.smartstudy.ui.result;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.repository.StudyRepository;

public class ResultViewModel extends ViewModel {
    private final StudyRepository repository;

    private final MutableLiveData<String> _photoPath = new MutableLiveData<>();
    public final LiveData<String> photoPath = _photoPath;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    public ResultViewModel(StudyRepository repository) {
        this.repository = repository;
    }

    public void setPhoto(long quizId, String path) {
        repository.updateQuizPhoto(quizId, path, new StudyRepository.Callback<Void>() {
            @Override public void onResult(Void result) { _photoPath.postValue(path); }
            @Override public void onError(Throwable t) { _error.postValue(t.getMessage()); }
        });
    }
}
