package com.example.glow_beauty_mentor.Models.request;

import com.google.gson.annotations.SerializedName;

/**
 * Request body cho RPC add_to_cart và set_cart_quantity
 */
public class CartQuantityRequest {
    
    @SerializedName("p_product_id")
    private int productId;
    
    @SerializedName("p_quantity")
    private int quantity;
    
    public CartQuantityRequest() {}
    
    public CartQuantityRequest(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
    
    // Getters and Setters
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
}
