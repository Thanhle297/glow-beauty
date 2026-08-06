package com.example.glow_beauty_mentor.Models;

import com.google.gson.annotations.SerializedName;

/**
 * Model cho chi tiết đơn hàng, ánh xạ bảng order_items của Supabase
 */
public class OrderItem {
    
    @SerializedName("id")
    private long id;
    
    @SerializedName("order_id")
    private String orderId;
    
    @SerializedName("product_id")
    private Integer productId; // Nullable nếu sản phẩm bị xóa
    
    @SerializedName("product_name_snapshot")
    private String productNameSnapshot;
    
    @SerializedName("thumbnail_snapshot")
    private String thumbnailSnapshot;
    
    @SerializedName("unit_price")
    private double unitPrice;
    
    @SerializedName("quantity")
    private int quantity;
    
    @SerializedName("subtotal")
    private double subtotal;
    
    @SerializedName("created_at")
    private String createdAt;
    
    public OrderItem() {}
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public Integer getProductId() {
        return productId;
    }
    
    public void setProductId(Integer productId) {
        this.productId = productId;
    }
    
    public String getProductNameSnapshot() {
        return productNameSnapshot;
    }
    
    public void setProductNameSnapshot(String productNameSnapshot) {
        this.productNameSnapshot = productNameSnapshot;
    }
    
    public String getThumbnailSnapshot() {
        return thumbnailSnapshot;
    }
    
    public void setThumbnailSnapshot(String thumbnailSnapshot) {
        this.thumbnailSnapshot = thumbnailSnapshot;
    }
    
    public double getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
