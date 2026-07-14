package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.Profile;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.Query;

public interface SupabaseDbService {

    // Lấy thông tin profile của user theo ID
    // Headers "apikey" và "Content-Type" đã được tự động thêm trong RetrofitClient
    @GET("rest/v1/profiles")
    Call<List<Profile>> getProfile(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter // Định dạng: "eq.uuid_cua_user"
    );

    // Cập nhật thông tin profile của user theo ID
    @PATCH("rest/v1/profiles")
    Call<Void> updateProfile(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter, // Định dạng: "eq.uuid_cua_user"
        @Body Profile profileFields
    );

    // Tạo mới profile của user (trong trường hợp tài khoản chưa có profile)
    @retrofit2.http.POST("rest/v1/profiles")
    Call<Void> createProfile(
        @Header("Authorization") String authHeader,
        @Body Profile profile
    );
}
