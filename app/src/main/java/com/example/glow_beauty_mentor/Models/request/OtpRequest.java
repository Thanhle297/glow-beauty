package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

// Dùng cho: sendOtp() và resetPassword()
public class OtpRequest {

    @SerializedName("email")
    private String email;

    public OtpRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
}
