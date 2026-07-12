package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;
import java.util.HashMap;
import java.util.Map;

public class RegisterRequest {

    @SerializedName("email")
    private String email;

    @SerializedName("password")
    private String password;

    @SerializedName("data")
    private Map<String, Object> data;

    public RegisterRequest(String email, String password, String fullName, String phone) {
        this.email = email;
        this.password = password;
        this.data = new HashMap<>();
        this.data.put("full_name", fullName);
        this.data.put("phone", phone);
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Map<String, Object> getData() { return data; }
}
