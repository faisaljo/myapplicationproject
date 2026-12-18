package com.example.myapplicationproject.api;

import com.example.myapplicationproject.model.DefineResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface DefineApiService {
    @GET("define")
    Call<DefineResponse> getDefinition(@Query("term") String term);
}