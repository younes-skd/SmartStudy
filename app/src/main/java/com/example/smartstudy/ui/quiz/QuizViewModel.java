package com.example.smartstudy.ui.quiz;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.domain.repository.StudyRepository;

import java.util.ArrayList;
import java.util.List;

public class QuizViewModel extends ViewModel {
    private final StudyRepository repository;

    private final MutableLiveData<Quiz> _quiz = new MutableLiveData<>();
    public final LiveData<Quiz> quiz = _quiz;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    private final MutableLiveData<Integer> _currentQuestionIndex = new MutableLiveData<>(0);
    public final LiveData<Integer> currentQuestionIndex = _currentQuestionIndex;

    /** Emits the new row id once the finished quiz is persisted. */
    private final MutableLiveData<Long> _savedQuizId = new MutableLiveData<>();
    public final LiveData<Long> savedQuizId = _savedQuizId;

    private final List<Integer> userAnswers = new ArrayList<>();
    private int score = 0;
    private Double pendingLat = null;
    private Double pendingLng = null;

    public void setLocation(Double lat, Double lng) {
        this.pendingLat = lat;
        this.pendingLng = lng;
    }

    public QuizViewModel(StudyRepository repository) {
        this.repository = repository;
    }

    public void startQuiz(String topic) {
        if (Boolean.TRUE.equals(_isLoading.getValue())) return;
        if (_quiz.getValue() != null) return; // already loaded
        _isLoading.setValue(true);
        repository.generateQuiz(topic, new StudyRepository.Callback<Quiz>() {
            @Override
            public void onResult(Quiz result) {
                _isLoading.postValue(false);
                _quiz.postValue(result);
            }

            @Override
            public void onError(Throwable t) {
                _isLoading.postValue(false);
                _error.postValue(t.getMessage());
            }
        });
    }

    public void submitAnswer(int selectedIndex) {
        Quiz currentQuiz = _quiz.getValue();
        if (currentQuiz == null) return;
        Integer idx = _currentQuestionIndex.getValue();
        int currentIndex = idx == null ? 0 : idx;
        if (currentIndex >= currentQuiz.getQuestions().size()) return;

        userAnswers.add(selectedIndex);
        if (selectedIndex == currentQuiz.getQuestions().get(currentIndex).getCorrectAnswerIndex()) {
            score++;
        }

        if (currentIndex < currentQuiz.getQuestions().size() - 1) {
            _currentQuestionIndex.setValue(currentIndex + 1);
        } else {
            Quiz finalQuiz = new Quiz(currentQuiz.getId(), currentQuiz.getTopic(),
                    currentQuiz.getQuestions(), new ArrayList<>(userAnswers),
                    score, currentQuiz.getDate(), pendingLat, pendingLng);
            repository.saveQuizResult(finalQuiz, new StudyRepository.Callback<Long>() {
                @Override public void onResult(Long newId) { _savedQuizId.postValue(newId); }
                @Override public void onError(Throwable t) { _savedQuizId.postValue(-1L); }
            });
            _quiz.setValue(finalQuiz);
        }
    }

    public int getScore() {
        return score;
    }

    public boolean isFinished() {
        Quiz q = _quiz.getValue();
        Integer index = _currentQuestionIndex.getValue();
        return q != null && index != null && index >= q.getQuestions().size() - 1;
    }
}
