package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

public class CheckoutRequest {
    
    @SerializedName("p_recipient_name")
    private String recipientName;
    
    @SerializedName("p_recipient_phone")
    private String recipientPhone;
    
    @SerializedName("p_shipping_address")
    private String shippingAddress;
    
    @SerializedName("p_customer_note")
    private String customerNote;
    
    @SerializedName("p_save_as_default_address")
    private boolean saveAsDefaultAddress;

    public CheckoutRequest(String recipientName, String recipientPhone, 
                          String shippingAddress, String customerNote, 
                          boolean saveAsDefaultAddress) {
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.shippingAddress = shippingAddress;
        this.customerNote = customerNote;
        this.saveAsDefaultAddress = saveAsDefaultAddress;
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

    public boolean isSaveAsDefaultAddress() {
        return saveAsDefaultAddress;
    }

    public void setSaveAsDefaultAddress(boolean saveAsDefaultAddress) {
        this.saveAsDefaultAddress = saveAsDefaultAddress;
    }
}
