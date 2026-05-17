package com.example.smartstudy.ui.chat;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.smartstudy.R;
import com.example.smartstudy.databinding.ActivityChatBinding;
import com.example.smartstudy.ui.ViewModelFactory;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    private ActivityChatBinding binding;
    private ChatViewModel viewModel;
    private ChatAdapter adapter;
    private TextToSpeech textToSpeech;
    private boolean ttsReady = false;
    private String pendingSpeech;
    private String lastAssistantReply;
    private long lastHandledReplyTimestamp = -1L;

    private final ActivityResultLauncher<Intent> voiceLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) return;
                ArrayList<String> matches = result.getData()
                        .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches == null || matches.isEmpty()) return;
                String transcript = matches.get(0);
                // Append to existing text so multiple dictations concatenate.
                CharSequence existing = binding.etMessage.getText();
                if (existing != null && existing.length() > 0
                        && !existing.toString().endsWith(" ")) {
                    binding.etMessage.append(" ");
                }
                binding.etMessage.append(transcript);
                binding.etMessage.setSelection(binding.etMessage.length());
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        ViewModelFactory factory = ViewModelFactory.getInstance(this);
        viewModel = new ViewModelProvider(this, factory).get(ChatViewModel.class);

        setupRecyclerView();
        setupInput();
        observeViewModel();
        setupAvatar();
    }

    private void setupRecyclerView() {
        adapter = new ChatAdapter();
        binding.rvChat.setLayoutManager(new LinearLayoutManager(this));
        binding.rvChat.setAdapter(adapter);
    }

    private void setupInput() {
        binding.btnSend.setOnClickListener(v -> {
            String text = binding.etMessage.getText().toString();
            if (!text.trim().isEmpty()) {
                viewModel.sendMessage(text);
                binding.etMessage.setText("");
            }
        });

        binding.btnMic.setOnClickListener(v -> startVoiceInput());
    }

    private void setupAvatar() {
        textToSpeech = new TextToSpeech(this, this);
        binding.avatarView.setOnClickListener(v -> replayLastReply());
    }

    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_prompt));
        if (intent.resolveActivity(getPackageManager()) == null) {
            Snackbar.make(binding.main, R.string.voice_unavailable, Snackbar.LENGTH_LONG).show();
            return;
        }
        try {
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            Snackbar.make(binding.main, R.string.voice_unavailable, Snackbar.LENGTH_LONG).show();
        }
    }

    private void observeViewModel() {
        viewModel.messages.observe(this, messages -> {
            adapter.setMessages(messages);
            if (!messages.isEmpty()) {
                binding.rvChat.postDelayed(() ->
                        binding.rvChat.smoothScrollToPosition(messages.size() - 1), 100);
            }
        });

        viewModel.isLoading.observe(this, isLoading -> {
            binding.btnSend.setEnabled(!isLoading);
            binding.btnMic.setEnabled(!isLoading);
            binding.tvTyping.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.avatarView.setThinking(isLoading);
            if (isLoading) {
                binding.tvAvatarStatus.setText(R.string.avatar_status_thinking);
                binding.tvAvatarHint.setText(R.string.avatar_hint_drag);
            } else if (!isSpeaking()) {
                binding.tvAvatarStatus.setText(R.string.avatar_status_ready);
                binding.tvAvatarHint.setText(R.string.avatar_hint_tap);
            }
        });

        viewModel.error.observe(this, err -> {
            if (err != null && !err.isEmpty()) {
                binding.avatarView.setThinking(false);
                binding.avatarView.setSpeaking(false);
                binding.tvAvatarStatus.setText(R.string.avatar_status_error);
                Snackbar.make(binding.main, getString(R.string.error_generic, err), Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.assistantReply.observe(this, reply -> {
            if (reply == null || reply.getTimestamp() == lastHandledReplyTimestamp) return;
            lastHandledReplyTimestamp = reply.getTimestamp();
            lastAssistantReply = reply.getText();
            binding.tvAvatarTranscript.setText(reply.getText());
            speakReply(reply.getText());
        });
    }

    private void speakReply(String text) {
        if (text == null || text.trim().isEmpty()) return;
        if (!ttsReady || textToSpeech == null) {
            pendingSpeech = text;
            binding.tvAvatarStatus.setText(R.string.avatar_status_audio_loading);
            binding.tvAvatarHint.setText(R.string.avatar_hint_wait);
            return;
        }

        pendingSpeech = null;
        binding.avatarView.setThinking(false);
        binding.avatarView.setSpeaking(true);
        binding.tvAvatarStatus.setText(R.string.avatar_status_speaking);
        binding.tvAvatarHint.setText(R.string.avatar_hint_tap);

        String utteranceId = "study-buddy-" + System.currentTimeMillis();
        Bundle params = new Bundle();
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId);
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId);
    }

    private boolean isSpeaking() {
        return textToSpeech != null && textToSpeech.isSpeaking();
    }

    private void replayLastReply() {
        if (lastAssistantReply == null || lastAssistantReply.trim().isEmpty()) return;
        speakReply(lastAssistantReply);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS || textToSpeech == null) {
            binding.tvAvatarStatus.setText(R.string.avatar_status_voice_unavailable);
            binding.tvAvatarHint.setText(R.string.avatar_hint_wait);
            return;
        }

        int result = textToSpeech.setLanguage(Locale.getDefault());
        ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
        textToSpeech.setSpeechRate(0.95f);
        textToSpeech.setPitch(1.05f);
        textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                runOnUiThread(() -> {
                    binding.avatarView.setThinking(false);
                    binding.avatarView.setSpeaking(true);
                    binding.tvAvatarStatus.setText(R.string.avatar_status_speaking);
                });
            }

            @Override
            public void onDone(String utteranceId) {
                runOnUiThread(() -> {
                    binding.avatarView.setSpeaking(false);
                    binding.tvAvatarStatus.setText(R.string.avatar_status_ready);
                    binding.tvAvatarHint.setText(R.string.avatar_hint_tap);
                });
            }

            @Override
            public void onError(String utteranceId) {
                runOnUiThread(() -> {
                    binding.avatarView.setSpeaking(false);
                    binding.tvAvatarStatus.setText(R.string.avatar_status_voice_unavailable);
                });
            }
        });

        if (!ttsReady) {
            binding.tvAvatarStatus.setText(R.string.avatar_status_voice_unavailable);
            binding.tvAvatarHint.setText(R.string.avatar_hint_wait);
            return;
        }

        binding.tvAvatarStatus.setText(R.string.avatar_status_ready);
        if (pendingSpeech != null) {
            String queuedSpeech = pendingSpeech;
            pendingSpeech = null;
            speakReply(queuedSpeech);
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        binding.avatarView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.avatarView.onResume();
    }
}
