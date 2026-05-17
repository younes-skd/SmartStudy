package com.example.smartstudy.data.remote;

import com.example.smartstudy.data.remote.model.OllamaRequest;
import com.example.smartstudy.data.remote.model.OllamaResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OllamaApi {
    @POST("api/chat")
    Call<OllamaResponse> chat(@Body OllamaRequest request);
}
