package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class ResendOTPRequest {

    @SerializedName("email")
    private String email;

    @SerializedName("type")
    private String type; // "signup" hoặc "recovery", "email_change", etc.

    public ResendOTPRequest(String email, String type) {
        this.email = email;
        this.type = type;
    }

    public String getEmail() { return email; }
    public String getType() { return type; }
}
