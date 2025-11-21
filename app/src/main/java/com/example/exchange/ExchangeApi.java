package com.example.exchange;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

import com.example.exchange.RateResponse;

public interface ExchangeApi {
    @GET("v6/latest/{base}")
    Call<RateResponse> latest(@Path("base") String base);
}
