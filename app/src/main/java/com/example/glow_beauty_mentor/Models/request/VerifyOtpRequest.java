package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class VerifyOtpRequest {

    @SerializedName("type")
    private String type;       // "signup" hoặc "email"

    @SerializedName("token")
    private String token;      // mã OTP 6 số

    @SerializedName("email")
    private String email;

    public VerifyOtpRequest(String type, String token, String email) {
        this.type = type;
        this.token = token;
        this.email = email;
    }

    public String getType() { return type; }
    public String getToken() { return token; }
    public String getEmail() { return email; }
}
