package com.example.smartstudy.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Quiz {
    private final long id;
    private final String topic;
    private final List<Question> questions;
    private final List<Integer> userAnswers;
    private final int score;
    private final long date;
    private final Double latitude;
    private final Double longitude;
    private final String photoPath;

    public Quiz(long id, String topic, List<Question> questions, List<Integer> userAnswers,
                int score, long date, Double latitude, Double longitude, String photoPath) {
        this.id = id;
        this.topic = topic;
        this.questions = questions != null ? questions : Collections.emptyList();
        this.userAnswers = userAnswers != null ? userAnswers : new ArrayList<>();
        this.score = score;
        this.date = date;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoPath = photoPath;
    }

    public Quiz(long id, String topic, List<Question> questions, List<Integer> userAnswers,
                int score, long date, Double latitude, Double longitude) {
        this(id, topic, questions, userAnswers, score, date, latitude, longitude, null);
    }

    public Quiz(long id, String topic, List<Question> questions, List<Integer> userAnswers,
                int score, long date) {
        this(id, topic, questions, userAnswers, score, date, null, null, null);
    }

    public Quiz(long id, String topic, List<Question> questions, int score, long date) {
        this(id, topic, questions, new ArrayList<>(), score, date, null, null, null);
    }

    public long getId() { return id; }
    public String getTopic() { return topic; }
    public List<Question> getQuestions() { return questions; }
    public List<Integer> getUserAnswers() { return userAnswers; }
    public int getScore() { return score; }
    public long getDate() { return date; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getPhotoPath() { return photoPath; }
    public boolean hasLocation() { return latitude != null && longitude != null; }
    public boolean hasPhoto() { return photoPath != null && !photoPath.isEmpty(); }

    public static class Question {
        private final String text;
        private final List<String> options;
        private final int correctAnswerIndex;

        public Question(String text, List<String> options, int correctAnswerIndex) {
            this.text = text;
            this.options = options;
            this.correctAnswerIndex = correctAnswerIndex;
        }

        public String getText() { return text; }
        public List<String> getOptions() { return options; }
        public int getCorrectAnswerIndex() { return correctAnswerIndex; }
    }
}
