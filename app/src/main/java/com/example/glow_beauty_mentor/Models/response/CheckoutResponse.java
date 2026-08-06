package com.example.glow_beauty_mentor.Models.response;

import com.google.gson.annotations.SerializedName;

/**
 * Response từ RPC checkout_cod
 */
public class CheckoutResponse {
    
    @SerializedName("order_id")
    private String orderId;
    
    @SerializedName("order_code")
    private String orderCode;
    
    @SerializedName("total_amount")
    private double totalAmount;
    
    public CheckoutResponse() {}
    
    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getOrderCode() {
        return orderCode;
    }
    
    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
