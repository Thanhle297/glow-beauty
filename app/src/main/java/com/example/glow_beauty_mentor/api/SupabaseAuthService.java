package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.request.EmailRequest;
import com.example.glow_beauty_mentor.Models.request.LoginRequest;
import com.example.glow_beauty_mentor.Models.request.RegisterRequest;
import com.example.glow_beauty_mentor.Models.request.VerifyOTPRequest;
import com.example.glow_beauty_mentor.Models.request.ResendOTPRequest;
import com.example.glow_beauty_mentor.Models.request.UpdateUserRequest;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface SupabaseAuthService {

    // Đăng ký tài khoản
    @POST("/auth/v1/signup")
    Call<AuthResponse> register(@Body RegisterRequest request);

    // Đăng nhập bằng email + password
    @POST("/auth/v1/token?grant_type=password")
    Call<AuthResponse> login(@Body LoginRequest request);

    // Quên mật khẩu
    @POST("/auth/v1/recover")
    Call<AuthResponse> resetPassword(@Body EmailRequest request);

    // Xác thực OTP
    @POST("/auth/v1/verify")
    Call<AuthResponse> verifyOTP(@Body VerifyOTPRequest request);

    // Gửi lại OTP (signup, email_change, recovery, etc.)
    @POST("/auth/v1/resend")
    Call<AuthResponse> resendOTP(@Body ResendOTPRequest request);

    // Cập nhật thông tin user (đổi mật khẩu)
    @PUT("/auth/v1/user")
    Call<AuthResponse> updateUser(@Header("Authorization") String authHeader, @Body UpdateUserRequest request);
}
