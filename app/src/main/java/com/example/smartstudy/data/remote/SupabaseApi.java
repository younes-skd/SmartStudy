package com.example.smartstudy.data.remote;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseApi {
    @POST("rest/v1/quiz_results")
    Call<ResponseBody> saveQuizResult(
        @Header("apikey") String apiKey,
        @Header("Authorization") String bearer,
        @Header("Content-Type") String contentType,
        @Header("Prefer") String prefer,
        @Body Map<String, Object> data
    );

    @GET("rest/v1/quiz_results")
    Call<List<Map<String, Object>>> getQuizHistory(
        @Header("apikey") String apiKey,
        @Header("Authorization") String bearer,
        @Query("select") String select
    );
}
