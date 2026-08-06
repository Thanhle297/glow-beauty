package com.example.glow_beauty_mentor.Models;

import com.google.gson.annotations.SerializedName;

/**
 * Model cho mục yêu thích, ánh xạ bảng wishlists của Supabase
 */
public class WishlistItem {
    
    @SerializedName("user_id")
    private String userId;
    
    @SerializedName("product_id")
    private int productId;
    
    @SerializedName("created_at")
    private String createdAt;
    
    // Quan hệ nhúng product từ PostgREST
    @SerializedName("product")
    private Product product;
    
    public WishlistItem() {}
    
    public WishlistItem(String userId, int productId) {
        this.userId = userId;
        this.productId = productId;
    }
    
    // Getters and Setters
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
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
}
