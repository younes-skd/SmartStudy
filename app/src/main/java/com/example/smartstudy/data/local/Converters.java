package com.example.smartstudy.data.local;

import androidx.room.TypeConverter;

import com.example.smartstudy.domain.model.Quiz;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Converters {
    private static final Gson GSON = new Gson();
    private static final Type QUESTION_LIST_TYPE = new TypeToken<List<Quiz.Question>>() {}.getType();
    private static final Type INT_LIST_TYPE = new TypeToken<List<Integer>>() {}.getType();

    @TypeConverter
    public static String questionsToJson(List<Quiz.Question> questions) {
        if (questions == null) return "[]";
        return GSON.toJson(questions);
    }

    @TypeConverter
    public static List<Quiz.Question> jsonToQuestions(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        List<Quiz.Question> result = GSON.fromJson(json, QUESTION_LIST_TYPE);
        return result != null ? result : new ArrayList<>();
    }

    @TypeConverter
    public static String intsToJson(List<Integer> ints) {
        if (ints == null) return "[]";
        return GSON.toJson(ints);
    }

    @TypeConverter
    public static List<Integer> jsonToInts(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        List<Integer> result = GSON.fromJson(json, INT_LIST_TYPE);
        return result != null ? result : new ArrayList<>();
    }
}
