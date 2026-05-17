package com.example.smartstudy.ui.chat;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.smartstudy.domain.model.ChatMessage;
import com.example.smartstudy.domain.repository.StudyRepository;

import java.util.ArrayList;
import java.util.List;

public class ChatViewModel extends ViewModel {
    private final StudyRepository repository;

    private final MutableLiveData<List<ChatMessage>> _messages = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<ChatMessage>> messages = _messages;

    private final MutableLiveData<Boolean> _isLoading = new MutableLiveData<>(false);
    public final LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    private final MutableLiveData<ChatReplyEvent> _assistantReply = new MutableLiveData<>();
    public final LiveData<ChatReplyEvent> assistantReply = _assistantReply;

    public ChatViewModel(StudyRepository repository) {
        this.repository = repository;
    }

    public void sendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        if (Boolean.TRUE.equals(_isLoading.getValue())) return;

        List<ChatMessage> currentMessages = new ArrayList<>(safe(_messages.getValue()));
        currentMessages.add(new ChatMessage(text.trim(), true, System.currentTimeMillis()));
        _messages.setValue(currentMessages);

        _isLoading.setValue(true);
        repository.sendMessage(currentMessages, new StudyRepository.Callback<String>() {
            @Override
            public void onResult(String result) {
                _isLoading.postValue(false);
                long timestamp = System.currentTimeMillis();
                List<ChatMessage> updated = new ArrayList<>(safe(_messages.getValue()));
                updated.add(new ChatMessage(result, false, timestamp));
                _messages.postValue(updated);
                _assistantReply.postValue(new ChatReplyEvent(result, timestamp));
            }

            @Override
            public void onError(Throwable t) {
                _isLoading.postValue(false);
                _error.postValue(t.getMessage());
            }
        });
    }

    private static List<ChatMessage> safe(List<ChatMessage> in) {
        return in == null ? new ArrayList<>() : in;
    }
}
