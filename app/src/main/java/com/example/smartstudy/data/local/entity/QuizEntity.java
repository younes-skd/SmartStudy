package com.example.smartstudy.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.example.smartstudy.domain.model.Quiz;

import java.util.ArrayList;
import java.util.List;

@Entity(tableName = "quizzes")
public class QuizEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    public String topic;
    public int score;
    public long date;
    public List<Quiz.Question> questions;
    public List<Integer> userAnswers;
    public Double latitude;
    public Double longitude;
    public String photoPath;

    public QuizEntity(String topic, int score, long date,
                      List<Quiz.Question> questions, List<Integer> userAnswers,
                      Double latitude, Double longitude, String photoPath) {
        this.topic = topic;
        this.score = score;
        this.date = date;
        this.questions = questions != null ? questions : new ArrayList<>();
        this.userAnswers = userAnswers != null ? userAnswers : new ArrayList<>();
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoPath = photoPath;
    }
}
