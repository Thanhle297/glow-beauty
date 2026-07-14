package com.example.glow_beauty_mentor.api;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.glow_beauty_mentor.Models.request.EmailRequest;
import com.example.glow_beauty_mentor.Models.request.LoginRequest;
import com.example.glow_beauty_mentor.Models.request.RegisterRequest;
import com.example.glow_beauty_mentor.Models.request.VerifyOTPRequest;
import com.example.glow_beauty_mentor.Models.request.ResendOTPRequest;
import com.example.glow_beauty_mentor.Models.request.UpdateUserRequest;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;

import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupabaseAPI {

    private static final String TAG = "SupabaseAPI";
    private final SupabaseAuthService service;
    private final Gson gson = new Gson();

    public SupabaseAPI() {
        service = RetrofitClient.getClient()
                .create(SupabaseAuthService.class);
    }

    // ============================
    // ĐĂNG KÝ
    // ============================
    public void register(String email, String password, String fullName, String phone,
                         AuthApiCallback callback) {

        RegisterRequest request = new RegisterRequest(email, password, fullName, phone);

        service.register(request).enqueue(
                createCallback("Register", callback));
    }

    // ============================
    // ĐĂNG NHẬP
    // ============================
    public void login(String email, String password,
                      AuthApiCallback callback) {

        LoginRequest request = new LoginRequest(email, password);

        service.login(request).enqueue(
                createCallback("Login", callback));
    }

    // ============================
    // QUÊN MẬT KHẨU
    // ============================
    public void resetPassword(String email,
                              AuthApiCallback callback) {

        EmailRequest request = new EmailRequest(email);

        service.resetPassword(request).enqueue(
                createCallback("ResetPassword", callback));
    }

    // ============================
    // XÁC THỰC OTP
    // ============================
    public void verifyOTP(String email, String token, String type,
                          AuthApiCallback callback) {

        VerifyOTPRequest request = new VerifyOTPRequest(email, token, type);

        service.verifyOTP(request).enqueue(
                createCallback("VerifyOTP", callback));
    }

    // ============================
    // GỬI LẠI OTP
    // ============================
    public void resendOTP(String email, String type,
                          AuthApiCallback callback) {

        ResendOTPRequest request = new ResendOTPRequest(email, type);

        service.resendOTP(request).enqueue(
                createCallback("ResendOTP", callback));
    }

    // ============================
    // CẬP NHẬT MẬT KHẨU MỚI
    // ============================
    public void updateUserPassword(String token, String newPassword,
                                   AuthApiCallback callback) {

        UpdateUserRequest request = new UpdateUserRequest(newPassword);
        String authHeader = "Bearer " + token;

        service.updateUser(authHeader, request).enqueue(
                createCallback("UpdateUserPassword", callback));
    }

    // ============================
    // CALLBACK CHUNG (tránh code lặp)
    // ============================
    private Callback<AuthResponse> createCallback(
            String tag, AuthApiCallback callback) {

        return new Callback<AuthResponse>() {
            @Override
            public void onResponse(
                    @NonNull Call<AuthResponse> call,
                    @NonNull Response<AuthResponse> response) {

                if (response.isSuccessful()
                        && response.body() != null) {

                    Log.d(TAG, tag + " success");
                    callback.onSuccess(response.body());

                } else {
                    // Parse error body
                    AuthResponse errorResponse = parseError(response);
                    String errorMsg = errorResponse != null
                            ? errorResponse.getErrorMessage()
                            : "Lỗi không xác định (HTTP "
                              + response.code() + ")";

                    Log.e(TAG, tag + " error: " + errorMsg);
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<AuthResponse> call,
                    @NonNull Throwable t) {

                String msg = t.getMessage() != null
                        ? t.getMessage()
                        : "Lỗi kết nối mạng";
                Log.e(TAG, tag + " failure: " + msg);
                callback.onError(msg);
            }
        };
    }

    // Parse error body từ Supabase
    private AuthResponse parseError(Response<AuthResponse> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                return gson.fromJson(errorJson, AuthResponse.class);
            }
        } catch (Exception e) {
            Log.e(TAG, "Parse error failed", e);
        }
        return null;
    }

    // ============================
    // CALLBACK INTERFACE
    // ============================
    public interface AuthApiCallback {
        void onSuccess(AuthResponse response);
        void onError(String errorMessage);
    }
}