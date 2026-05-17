package com.example.smartstudy.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.smartstudy.BuildConfig;
import com.example.smartstudy.data.local.dao.QuizDao;
import com.example.smartstudy.data.local.entity.QuizEntity;
import com.example.smartstudy.data.remote.OllamaApi;
import com.example.smartstudy.data.remote.SupabaseApi;
import com.example.smartstudy.data.remote.model.OllamaRequest;
import com.example.smartstudy.data.remote.model.OllamaResponse;
import com.example.smartstudy.domain.model.ChatMessage;
import com.example.smartstudy.domain.model.Quiz;
import com.example.smartstudy.domain.repository.StudyRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class StudyRepositoryImpl implements StudyRepository {

    private static final String MODEL_NAME = BuildConfig.OLLAMA_MODEL;
    private static final String SUPABASE_URL = BuildConfig.SUPABASE_URL;
    private static final String SUPABASE_KEY = BuildConfig.SUPABASE_KEY;
    private static final String SYSTEM_PROMPT =
            "You are Study Buddy, a friendly and concise tutor. " +
            "Explain step-by-step, use short examples, and keep answers under 150 words unless asked for more.";

    private final QuizDao quizDao;
    private final ExecutorService executorService;
    private final OllamaApi ollamaApi;
    private final SupabaseApi supabaseApi;

    public StudyRepositoryImpl(QuizDao quizDao, String ollamaBaseUrl) {
        this.quizDao = quizDao;
        this.executorService = Executors.newCachedThreadPool();

        OkHttpClient.Builder okBuilder = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);
        if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor logger = new HttpLoggingInterceptor();
            logger.setLevel(HttpLoggingInterceptor.Level.BASIC);
            okBuilder.addInterceptor(logger);
        }
        OkHttpClient okHttpClient = okBuilder.build();

        String normalizedOllama = (ollamaBaseUrl == null || ollamaBaseUrl.trim().isEmpty())
                ? BuildConfig.OLLAMA_DEFAULT_URL
                : (ollamaBaseUrl.endsWith("/") ? ollamaBaseUrl : ollamaBaseUrl + "/");

        Retrofit ollamaRetrofit = new Retrofit.Builder()
                .baseUrl(normalizedOllama)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.ollamaApi = ollamaRetrofit.create(OllamaApi.class);

        Retrofit supabaseRetrofit = new Retrofit.Builder()
                .baseUrl(SUPABASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.supabaseApi = supabaseRetrofit.create(SupabaseApi.class);
    }

    @Override
    public void sendMessage(List<ChatMessage> history, Callback<String> callback) {
        executorService.execute(() -> {
            List<OllamaRequest.Message> messages = new ArrayList<>();
            messages.add(new OllamaRequest.Message("system", SYSTEM_PROMPT));
            for (ChatMessage m : history) {
                messages.add(new OllamaRequest.Message(m.isUser() ? "user" : "assistant", m.getContent()));
            }

            OllamaRequest request = new OllamaRequest(MODEL_NAME, messages, false);
            try {
                Response<OllamaResponse> response = ollamaApi.chat(request).execute();
                if (response.isSuccessful() && response.body() != null && response.body().getMessage() != null) {
                    callback.onResult(response.body().getMessage().getContent());
                } else {
                    callback.onError(new Exception(readError(response)));
                }
            } catch (IOException e) {
                callback.onError(e);
            }
        });
    }

    @Override
    public void generateQuiz(String topic, Callback<Quiz> callback) {
        Quiz staticQuiz = getStaticQuizFor(topic);
        if (staticQuiz != null) {
            callback.onResult(staticQuiz);
            return;
        }

        executorService.execute(() -> {
            String prompt = "Generate a quiz about \"" + topic + "\". " +
                    "Return ONLY a JSON object with this exact structure: " +
                    "{\"questions\": [{\"text\": \"...\", \"options\": [\"...\", \"...\", \"...\", \"...\"], \"correctIndex\": 0}]}. " +
                    "Provide exactly 5 multiple-choice questions, each with 4 options. correctIndex is the 0-based index of the right option.";

            List<OllamaRequest.Message> messages = Collections.singletonList(
                    new OllamaRequest.Message("user", prompt));
            OllamaRequest request = new OllamaRequest(MODEL_NAME, messages, false, "json");

            try {
                Response<OllamaResponse> response = ollamaApi.chat(request).execute();
                if (!response.isSuccessful() || response.body() == null || response.body().getMessage() == null) {
                    callback.onError(new Exception(readError(response)));
                    return;
                }
                String jsonContent = response.body().getMessage().getContent();
                try {
                    Quiz parsedQuiz = parseQuizFromJson(jsonContent, topic);
                    if (parsedQuiz.getQuestions().isEmpty()) {
                        callback.onError(new Exception("No questions were generated"));
                    } else {
                        callback.onResult(parsedQuiz);
                    }
                } catch (Exception parseErr) {
                    callback.onError(new Exception("Failed to parse quiz: " + parseErr.getMessage(), parseErr));
                }
            } catch (Exception e) {
                callback.onError(e);
            }
        });
    }

    private static String readError(Response<?> response) {
        StringBuilder msg = new StringBuilder("API call failed: ").append(response.code());
        if (response.errorBody() != null) {
            try {
                msg.append(" - ").append(response.errorBody().string());
            } catch (IOException ignored) {}
        }
        return msg.toString();
    }

    private Quiz parseQuizFromJson(String json, String topic) {
        com.google.gson.JsonObject root = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        com.google.gson.JsonArray questionsJson = root.getAsJsonArray("questions");

        List<Quiz.Question> questions = new ArrayList<>();
        for (com.google.gson.JsonElement element : questionsJson) {
            com.google.gson.JsonObject qObj = element.getAsJsonObject();
            String text = qObj.get("text").getAsString();
            com.google.gson.JsonArray optArray = qObj.getAsJsonArray("options");
            List<String> options = new ArrayList<>();
            for (com.google.gson.JsonElement opt : optArray) {
                options.add(opt.getAsString());
            }
            int correctIndex = qObj.get("correctIndex").getAsInt();
            if (correctIndex < 0 || correctIndex >= options.size()) {
                throw new IllegalArgumentException("correctIndex out of range");
            }
            questions.add(new Quiz.Question(text, options, correctIndex));
        }
        return new Quiz(0L, topic, questions, 0, System.currentTimeMillis());
    }

    @Override
    public LiveData<List<Quiz>> getQuizHistory() {
        return Transformations.map(quizDao.getAllQuizzes(), entities ->
                entities.stream().map(this::toDomain).collect(Collectors.toList())
        );
    }

    @Override
    public void saveQuizResult(Quiz quiz, Callback<Long> idCallback) {
        executorService.execute(() -> {
            try {
                QuizEntity entity = new QuizEntity(
                        quiz.getTopic(), quiz.getScore(), quiz.getDate(),
                        quiz.getQuestions(), quiz.getUserAnswers(),
                        quiz.getLatitude(), quiz.getLongitude(),
                        quiz.getPhotoPath());
                long newId = quizDao.insertQuiz(entity);
                if (idCallback != null) idCallback.onResult(newId);
                syncProgressionWithSupabase(quiz);
            } catch (Exception e) {
                if (idCallback != null) idCallback.onError(e);
            }
        });
    }

    @Override
    public void updateQuizPhoto(long id, String photoPath, Callback<Void> callback) {
        executorService.execute(() -> {
            try {
                quizDao.updatePhotoPath(id, photoPath);
                if (callback != null) callback.onResult(null);
            } catch (Exception e) {
                if (callback != null) callback.onError(e);
            }
        });
    }

    @Override
    public void getQuizById(long id, Callback<Quiz> callback) {
        executorService.execute(() -> {
            try {
                QuizEntity entity = quizDao.getQuizById(id);
                if (entity == null) {
                    callback.onError(new Exception("Quiz not found"));
                } else {
                    callback.onResult(toDomain(entity));
                }
            } catch (Exception e) {
                callback.onError(e);
            }
        });
    }

    private Quiz toDomain(QuizEntity entity) {
        return new Quiz(
                entity.id,
                entity.topic,
                entity.questions != null ? entity.questions : new ArrayList<>(),
                entity.userAnswers != null ? entity.userAnswers : new ArrayList<>(),
                entity.score,
                entity.date,
                entity.latitude,
                entity.longitude,
                entity.photoPath);
    }

    private void syncProgressionWithSupabase(Quiz quiz) {
        Map<String, Object> data = new HashMap<>();
        data.put("topic", quiz.getTopic());
        data.put("score", quiz.getScore());
        data.put("total_questions", quiz.getQuestions().size());
        data.put("completed_at", new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", java.util.Locale.US)
                .format(new java.util.Date(quiz.getDate())));

        supabaseApi.saveQuizResult(
                SUPABASE_KEY,
                "Bearer " + SUPABASE_KEY,
                "application/json",
                "return=minimal",
                data
        ).enqueue(new retrofit2.Callback<ResponseBody>() {
            @Override
            public void onResponse(retrofit2.Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    android.util.Log.d("Supabase", "Progression synced");
                } else {
                    android.util.Log.e("Supabase", "Sync failed: " + response.code());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<ResponseBody> call, Throwable t) {
                android.util.Log.e("Supabase", "Network error during sync", t);
            }
        });
    }

    // --- Offline static quizzes ----------------------------------------------------

    private Quiz getStaticQuizFor(String topic) {
        if (topic == null) return null;
        String t = topic.trim().toLowerCase(java.util.Locale.ROOT);
        switch (t) {
            case "android": return new Quiz(0L, "Android", staticAndroid(), 0, System.currentTimeMillis());
            case "react":   return new Quiz(0L, "React",   staticReact(),   0, System.currentTimeMillis());
            case "java":    return new Quiz(0L, "Java",    staticJava(),    0, System.currentTimeMillis());
            case "kotlin":  return new Quiz(0L, "Kotlin",  staticKotlin(),  0, System.currentTimeMillis());
            default: return null;
        }
    }

    private List<Quiz.Question> staticAndroid() {
        List<Quiz.Question> qs = new ArrayList<>();
        qs.add(new Quiz.Question("What is the main entry-point callback of an Android Activity?",
                Arrays.asList("onCreate()", "main()", "onStart()", "init()"), 0));
        qs.add(new Quiz.Question("Which component is used for long-running background tasks?",
                Arrays.asList("Activity", "Service", "Content Provider", "Broadcast Receiver"), 1));
        qs.add(new Quiz.Question("What does ADB stand for?",
                Arrays.asList("Android Debug Bridge", "Android Data Base", "Advanced Debug Board", "Application Data Bridge"), 0));
        return qs;
    }

    private List<Quiz.Question> staticReact() {
        List<Quiz.Question> qs = new ArrayList<>();
        qs.add(new Quiz.Question("How do you pass data into a React component from its parent?",
                Arrays.asList("setState", "render", "props", "PropTypes"), 2));
        qs.add(new Quiz.Question("What is the default Create-React-App dev server port?",
                Arrays.asList("3000", "8080", "5000", "4200"), 0));
        qs.add(new Quiz.Question("Which hook performs side effects in a function component?",
                Arrays.asList("useState", "useContext", "useEffect", "useMemo"), 2));
        return qs;
    }

    private List<Quiz.Question> staticJava() {
        List<Quiz.Question> qs = new ArrayList<>();
        qs.add(new Quiz.Question("Which keyword extends a class in Java?",
                Arrays.asList("implements", "extends", "inherits", "using"), 1));
        qs.add(new Quiz.Question("What is the size of the int data type in Java?",
                Arrays.asList("16-bit", "32-bit", "64-bit", "8-bit"), 1));
        qs.add(new Quiz.Question("Which collection enforces unique elements?",
                Arrays.asList("ArrayList", "LinkedList", "HashSet", "HashMap"), 2));
        return qs;
    }

    private List<Quiz.Question> staticKotlin() {
        List<Quiz.Question> qs = new ArrayList<>();
        qs.add(new Quiz.Question("Which keyword declares a read-only variable in Kotlin?",
                Arrays.asList("var", "val", "const", "let"), 1));
        qs.add(new Quiz.Question("Kotlin's replacement for Java's switch statement is…",
                Arrays.asList("when", "case", "select", "switch"), 0));
        qs.add(new Quiz.Question("How do you safely dereference a nullable variable in Kotlin?",
                Arrays.asList("if (x != null)", "x?.", "Optional<T>", "Nullable<T>"), 1));
        return qs;
    }
}
