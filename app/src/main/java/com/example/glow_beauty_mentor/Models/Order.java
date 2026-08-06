package com.example.glow_beauty_mentor.Models;

import com.google.gson.annotations.SerializedName;

/**
 * Model cho đơn hàng, ánh xạ bảng orders của Supabase
 */
public class Order {
    
    @SerializedName("id")
    private String id;
    
    @SerializedName("order_code")
    private String orderCode;
    
    @SerializedName("user_id")
    private String userId;
    
    @SerializedName("recipient_name")
    private String recipientName;
    
    @SerializedName("recipient_phone")
    private String recipientPhone;
    
    @SerializedName("shipping_address")
    private String shippingAddress;
    
    @SerializedName("customer_note")
    private String customerNote;
    
    @SerializedName("payment_method")
    private String paymentMethod;
    
    @SerializedName("payment_status")
    private String paymentStatus;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("subtotal")
    private double subtotal;
    
    @SerializedName("shipping_fee")
    private double shippingFee;
    
    @SerializedName("total_amount")
    private double totalAmount;
    
    @SerializedName("created_at")
    private String createdAt;
    
    @SerializedName("updated_at")
    private String updatedAt;
    
    public Order() {}
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getOrderCode() {
        return orderCode;
    }
    
    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getRecipientName() {
        return recipientName;
    }
    
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }
    
    public String getRecipientPhone() {
        return recipientPhone;
    }
    
    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }
    
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    public String getCustomerNote() {
        return customerNote;
    }
    
    public void setCustomerNote(String customerNote) {
        this.customerNote = customerNote;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public double getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
    
    public double getShippingFee() {
        return shippingFee;
    }
    
    public void setShippingFee(double shippingFee) {
        this.shippingFee = shippingFee;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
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
    
    /**
     * Lấy nhãn hiển thị trạng thái đơn hàng bằng tiếng Việt
     */
    public String getStatusLabel() {
        if (status == null) return "Không xác định";
        
        switch (status) {
            case "pending":
                return "Chờ xác nhận";
            case "confirmed":
                return "Đã xác nhận";
            case "shipping":
                return "Đang giao hàng";
            case "delivered":
                return "Đã giao hàng";
            case "cancelled":
                return "Đã hủy";
            default:
                return status;
        }
    }
    
    /**
     * Lấy nhãn hiển thị trạng thái thanh toán bằng tiếng Việt
     */
    public String getPaymentStatusLabel() {
        if (paymentStatus == null) return "Không xác định";
        
        switch (paymentStatus) {
            case "unpaid":
                return "Chưa thanh toán";
            case "paid":
                return "Đã thanh toán";
            case "failed":
                return "Thanh toán thất bại";
            default:
                return paymentStatus;
        }
    }
    
    /**
     * Lấy nhãn phương thức thanh toán
     */
    public String getPaymentMethodLabel() {
        if ("cod".equals(paymentMethod)) {
            return "Thanh toán khi nhận hàng (COD)";
        }
        return paymentMethod;
    }
}
