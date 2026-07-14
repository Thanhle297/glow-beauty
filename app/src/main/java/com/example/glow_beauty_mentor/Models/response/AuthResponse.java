package com.example.glow_beauty_mentor.Models.response;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    // ---- Trường khi THÀNH CÔNG ----

    @SerializedName("access_token")
    private String accessToken;

    @SerializedName("token_type")
    private String tokenType;

    @SerializedName("expires_in")
    private int expiresIn;

    @SerializedName("refresh_token")
    private String refreshToken;

    @SerializedName("message_id")
    private String messageId;        // Khi gửi OTP/resend thành công

    @SerializedName("user")
    private User user;

    // ---- Trường khi LỖI ----

    @SerializedName("msg")
    private String msg;

    @SerializedName("error_description")
    private String errorDescription;

    // ---- Getters ----

    public String getAccessToken() { return accessToken; }
    public String getTokenType() { return tokenType; }
    public int getExpiresIn() { return expiresIn; }
    public String getRefreshToken() { return refreshToken; }
    public String getMessageId() { return messageId; }
    public String getMsg() { return msg; }
    public String getErrorDescription() { return errorDescription; }
    public User getUser() { return user; }

    // Lấy thông báo lỗi phù hợp nhất
    public String getErrorMessage() {
        if (msg != null && !msg.isEmpty()) return msg;
        if (errorDescription != null && !errorDescription.isEmpty())
            return errorDescription;
        return "Đã xảy ra lỗi không xác định";
    }

    // Kiểm tra có access_token không
    public boolean hasAccessToken() {
        return accessToken != null && !accessToken.isEmpty();
    }

    // Lớp User đại diện cho dữ liệu người dùng từ Supabase
    public static class User {
        @SerializedName("id")
        private String id;

        @SerializedName("email")
        private String email;

        public String getId() { return id; }
        public String getEmail() { return email; }
    }
}
