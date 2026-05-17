package com.example.smartstudy.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.smartstudy.data.local.entity.QuizEntity;

import java.util.List;

@Dao
public interface QuizDao {
    @Insert
    long insertQuiz(QuizEntity quiz);

    @Query("SELECT * FROM quizzes ORDER BY date DESC")
    LiveData<List<QuizEntity>> getAllQuizzes();

    @Query("SELECT * FROM quizzes WHERE id = :id LIMIT 1")
    QuizEntity getQuizById(long id);

    @Query("UPDATE quizzes SET photoPath = :path WHERE id = :id")
    int updatePhotoPath(long id, String path);
}
