package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.request.LoginRequest;
import com.example.glow_beauty_mentor.Models.request.OtpRequest;
import com.example.glow_beauty_mentor.Models.request.RegisterRequest;
import com.example.glow_beauty_mentor.Models.request.ResendOtpRequest;
import com.example.glow_beauty_mentor.Models.request.VerifyOtpRequest;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface SupabaseAuthService {

    // Đăng ký tài khoản
    @POST("/auth/v1/signup")
    Call<AuthResponse> register(@Body RegisterRequest request);

    // Đăng nhập bằng email + password
    @POST("/auth/v1/token?grant_type=password")
    Call<AuthResponse> login(@Body LoginRequest request);

    // Gửi OTP về email (cho luồng đăng nhập)
    @POST("/auth/v1/otp")
    Call<AuthResponse> sendOtp(@Body OtpRequest request);

    // Xác thực mã OTP
    @POST("/auth/v1/verify")
    Call<AuthResponse> verifyOtp(@Body VerifyOtpRequest request);

    // Gửi lại mã OTP
    @POST("/auth/v1/resend")
    Call<AuthResponse> resendOtp(@Body ResendOtpRequest request);

    // Quên mật khẩu
    @POST("/auth/v1/recover")
    Call<AuthResponse> resetPassword(@Body OtpRequest request);
}
