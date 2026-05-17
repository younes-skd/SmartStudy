package com.example.smartstudy.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.smartstudy.BuildConfig;

public final class AppPrefs {
    private static final String FILE = "smart_study_prefs";
    private static final String KEY_OLLAMA_URL = "ollama_url";

    private final SharedPreferences prefs;

    public AppPrefs(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public String getOllamaUrl() {
        String value = prefs.getString(KEY_OLLAMA_URL, BuildConfig.OLLAMA_DEFAULT_URL);
        return (value == null || value.trim().isEmpty()) ? BuildConfig.OLLAMA_DEFAULT_URL : value;
    }

    public void setOllamaUrl(String url) {
        String value = (url == null) ? "" : url.trim();
        if (!value.isEmpty() && !value.endsWith("/")) value = value + "/";
        prefs.edit().putString(KEY_OLLAMA_URL, value).apply();
    }

    public void resetOllamaUrl() {
        prefs.edit().remove(KEY_OLLAMA_URL).apply();
    }
}
