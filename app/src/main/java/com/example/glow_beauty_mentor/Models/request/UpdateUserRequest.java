package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class UpdateUserRequest {

    @SerializedName("password")
    private String password;

    public UpdateUserRequest(String password) {
        this.password = password;
    }

    public String getPassword() { return password; }
}
