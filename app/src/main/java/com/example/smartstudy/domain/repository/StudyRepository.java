package com.example.smartstudy.domain.repository;

import androidx.lifecycle.LiveData;
import com.example.smartstudy.domain.model.ChatMessage;
import com.example.smartstudy.domain.model.Quiz;
import java.util.List;

public interface StudyRepository {
    // AI Chat
    void sendMessage(List<ChatMessage> history, Callback<String> callback);

    // Quiz Generation
    void generateQuiz(String topic, Callback<Quiz> callback);

    // Progress History
    LiveData<List<Quiz>> getQuizHistory();
    void saveQuizResult(Quiz quiz, Callback<Long> idCallback);
    void getQuizById(long id, Callback<Quiz> callback);
    void updateQuizPhoto(long id, String photoPath, Callback<Void> callback);

    interface Callback<T> {
        void onResult(T result);
        void onError(Throwable t);
    }
}
