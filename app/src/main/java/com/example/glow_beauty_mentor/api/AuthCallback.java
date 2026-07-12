package com.example.glow_beauty_mentor.api;

public interface AuthCallback {
    void onSuccess(String response);
    void onError(String error);
}
