package com.kelompok.pharmastock.api;

import com.kelompok.pharmastock.model.LoginResponse;
import com.kelompok.pharmastock.model.MedicineResponse;
import com.kelompok.pharmastock.model.NewsResponse;
import com.kelompok.pharmastock.model.SimpleResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiInterface {

    // ==========================================
    // JALUR 1: KE SERVER LOKAL (XAMPP)
    // Menggunakan BASE_URL (http://10.0.2.2/pharmastock_api/)
    // ==========================================

    @FormUrlEncoded
    @POST("login.php") // Akan menjadi: http://10.0.2.2/pharmastock_api/login.php
    Call<LoginResponse> login(
            @Field("staff_id") String staffId,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("create_request.php")
    Call<SimpleResponse> createRequest(
            @Field("user_id") String userId,
            @Field("medicine_name") String medicineName,
            @Field("qty") String qty,
            @Field("price") String price
    );

    @GET("get_medicines.php")
    Call<MedicineResponse> getMedicines();


    // ==========================================
    // JALUR 2: KE INTERNET (NEWS API)
    // Kita TIMPA Base URL dengan URL lengkap (https://...)
    // ==========================================

    @GET("https://newsapi.org/v2/top-headlines?country=us&category=health")
    Call<NewsResponse> getHealthNews(
            @Query("apiKey") String apiKey
    );
}