package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class ResendOtpRequest {

    @SerializedName("type")
    private String type;       // "signup" hoặc "email"

    @SerializedName("email")
    private String email;

    public ResendOtpRequest(String type, String email) {
        this.type = type;
        this.email = email;
    }

    public String getType() { return type; }
    public String getEmail() { return email; }
}
