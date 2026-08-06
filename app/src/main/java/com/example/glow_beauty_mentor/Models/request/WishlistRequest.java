package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class WishlistRequest {
    
    @SerializedName("user_id")
    private String userId;
    
    @SerializedName("product_id")
    private int productId;

    public WishlistRequest(String userId, int productId) {
        this.userId = userId;
        this.productId = productId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }
}
