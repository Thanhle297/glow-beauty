package com.example.glow_beauty_mentor.api;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.glow_beauty_mentor.Models.request.LoginRequest;
import com.example.glow_beauty_mentor.Models.request.OtpRequest;
import com.example.glow_beauty_mentor.Models.request.RegisterRequest;
import com.example.glow_beauty_mentor.Models.request.ResendOtpRequest;
import com.example.glow_beauty_mentor.Models.request.VerifyOtpRequest;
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
    // GỬI OTP
    // ============================
    public void sendOtp(String email,
                        AuthApiCallback callback) {

        OtpRequest request = new OtpRequest(email);

        service.sendOtp(request).enqueue(
                createCallback("SendOtp", callback));
    }

    // ============================
    // XÁC THỰC OTP
    // ============================
    public void verifyOtp(String email, String token,
                          String type,
                          AuthApiCallback callback) {

        VerifyOtpRequest request =
                new VerifyOtpRequest(type, token, email);

        service.verifyOtp(request).enqueue(
                createCallback("VerifyOtp", callback));
    }

    // ============================
    // GỬI LẠI OTP
    // ============================
    public void resendOtp(String email, String type,
                          AuthApiCallback callback) {

        ResendOtpRequest request =
                new ResendOtpRequest(type, email);

        service.resendOtp(request).enqueue(
                createCallback("ResendOtp", callback));
    }

    // ============================
    // QUÊN MẬT KHẨU
    // ============================
    public void resetPassword(String email,
                              AuthApiCallback callback) {

        OtpRequest request = new OtpRequest(email);

        service.resetPassword(request).enqueue(
                createCallback("ResetPassword", callback));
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