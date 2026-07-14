package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class VerifyOTPRequest {

    @SerializedName("email")
    private String email;

    @SerializedName("token")
    private String token;

    @SerializedName("type")
    private String type; // Thường là "recovery" cho chức năng quên mật khẩu

    public VerifyOTPRequest(String email, String token, String type) {
        this.email = email;
        this.token = token;
        this.type = type;
    }

    public String getEmail() { return email; }
    public String getToken() { return token; }
    public String getType() { return type; }
}
