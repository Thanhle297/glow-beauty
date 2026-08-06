package com.example.glow_beauty_mentor.Models;

import com.google.gson.annotations.SerializedName;

/**
 * Model cho dòng giỏ hàng, ánh xạ bảng cart_items của Supabase
 */
public class CartItem {
    
    @SerializedName("user_id")
    private String userId;
    
    @SerializedName("product_id")
    private int productId;
    
    @SerializedName("quantity")
    private int quantity;
    
    @SerializedName("created_at")
    private String createdAt;
    
    @SerializedName("updated_at")
    private String updatedAt;
    
    // Quan hệ nhúng product từ PostgREST
    @SerializedName("product")
    private Product product;
    
    public CartItem() {}
    
    public CartItem(String userId, int productId, int quantity) {
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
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
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Tính subtotal của dòng giỏ hàng (chỉ để hiển thị, giá chính thức tính phía server)
     */
    public double getSubtotal() {
        if (product != null) {
            return product.getPrice() * quantity;
        }
        return 0;
    }
}
