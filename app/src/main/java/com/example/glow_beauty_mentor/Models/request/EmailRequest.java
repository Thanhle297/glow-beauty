package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

// Dùng cho việc gửi yêu cầu reset mật khẩu hoặc các yêu cầu chỉ cần email
public class EmailRequest {

    @SerializedName("email")
    private String email;

    public EmailRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
}
