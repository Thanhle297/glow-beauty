package com.example.glow_beauty_mentor.Models.response;

import com.google.gson.annotations.SerializedName;

public class UploadResponse {
    @SerializedName("Id")
    private String id;

    @SerializedName("Key")
    private String key; // Đường dẫn tương đối trong bucket, ví dụ: "avatars/avatar_user123.jpg"

    public String getId() { return id; }
    public String getKey() { return key; }
}
