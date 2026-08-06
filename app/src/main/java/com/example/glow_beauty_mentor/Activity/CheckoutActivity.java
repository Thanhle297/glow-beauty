package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.glow_beauty_mentor.Models.CartItem;
import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.Models.request.CheckoutRequest;
import com.example.glow_beauty_mentor.Models.response.CheckoutResponse;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;
import java.util.List;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity checkout và đặt hàng COD
 */
public class CheckoutActivity extends AppCompatActivity {

    private static final String TAG = "CheckoutActivity";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0|\\+84)(\\d{9,10})$");

    // UI Components
    private ImageView btnBack;
    private TextInputEditText edtRecipientName, edtRecipientPhone, edtShippingAddress, edtCustomerNote;
    private CheckBox cbSaveAddress;
    private TextView txtProductsSummary, txtSubtotal, txtShippingFee, txtTotal;
    private TextView btnPlaceOrder;
    private FrameLayout loadingOverlay;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String userId;

    private DecimalFormat formatter = new DecimalFormat("#,###đ");
    private double totalAmount = 0;
    private int totalItems = 0;

    // Request tracking
    private Call<List<CartItem>> cartCall;
    private Call<List<Profile>> profileCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Kiểm tra session
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = sessionManager.getUserId();
        String accessToken = sessionManager.getAccessToken();
        authHeader = "Bearer " + accessToken;
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        // Khởi tạo UI
        initViews();

        // Load thông tin profile và giỏ hàng
        loadProfile();
        loadCartSummary();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtRecipientName = findViewById(R.id.edtRecipientName);
        edtRecipientPhone = findViewById(R.id.edtRecipientPhone);
        edtShippingAddress = findViewById(R.id.edtShippingAddress);
        edtCustomerNote = findViewById(R.id.edtCustomerNote);
        cbSaveAddress = findViewById(R.id.cbSaveAddress);
        txtProductsSummary = findViewById(R.id.txtProductsSummary);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtShippingFee = findViewById(R.id.txtShippingFee);
        txtTotal = findViewById(R.id.txtTotal);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        loadingOverlay = findViewById(R.id.loadingOverlay);

        btnBack.setOnClickListener(v -> finish());
        btnPlaceOrder.setOnClickListener(v -> validateAndPlaceOrder());
    }

    /**
     * Load thông tin profile để prefill form
     */
    private void loadProfile() {
        String userIdFilter = "eq." + userId;

        profileCall = dbService.getProfile(authHeader, userIdFilter);
        profileCall.enqueue(new Callback<List<Profile>>() {
            @Override
            public void onResponse(Call<List<Profile>> call, Response<List<Profile>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Profile profile = response.body().get(0);
                    prefillForm(profile);
                }
            }

            @Override
            public void onFailure(Call<List<Profile>> call, Throwable t) {
                Log.e(TAG, "Failed to load profile", t);
            }
        });
    }

    private void prefillForm(Profile profile) {
        if (profile.getFullName() != null) {
            edtRecipientName.setText(profile.getFullName());
        }
        if (profile.getPhone() != null) {
            edtRecipientPhone.setText(profile.getPhone());
        }
        if (profile.getDefaultAddress() != null) {
            edtShippingAddress.setText(profile.getDefaultAddress());
        }
    }

    /**
     * Load tóm tắt giỏ hàng để hiển thị tổng tiền
     */
    private void loadCartSummary() {
        String select = "user_id,product_id,quantity," +
                "product:products(id,name,price,is_active,stock_quantity)";
        String userIdFilter = "eq." + userId;

        cartCall = dbService.getCartItems(authHeader, select, userIdFilter, null);
        cartCall.enqueue(new Callback<List<CartItem>>() {
            @Override
            public void onResponse(Call<List<CartItem>> call, Response<List<CartItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    calculateTotal(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<CartItem>> call, Throwable t) {
                Log.e(TAG, "Failed to load cart", t);
            }
        });
    }

    private void calculateTotal(List<CartItem> cartItems) {
        totalItems = 0;
        double subtotal = 0;

        for (CartItem item : cartItems) {
            if (item.getProduct() != null) {
                totalItems += item.getQuantity();
                subtotal += item.getProduct().getPrice() * item.getQuantity();
            }
        }

        totalAmount = subtotal; // + shipping fee nếu có

        txtProductsSummary.setText(getString(R.string.cart_item_count, totalItems));
        txtSubtotal.setText(formatter.format(subtotal));
        txtShippingFee.setText(R.string.cart_shipping_free);
        txtTotal.setText(formatter.format(totalAmount));
    }

    /**
     * Validate form và đặt hàng
     */
    private void validateAndPlaceOrder() {
        String recipientName = edtRecipientName.getText().toString().trim();
        String recipientPhone = edtRecipientPhone.getText().toString().trim();
        String shippingAddress = edtShippingAddress.getText().toString().trim();
        String customerNote = edtCustomerNote.getText().toString().trim();
        boolean saveAddress = cbSaveAddress.isChecked();

        // Validation
        if (TextUtils.isEmpty(recipientName)) {
            edtRecipientName.setError(getString(R.string.checkout_name_required));
            edtRecipientName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(recipientPhone)) {
            edtRecipientPhone.setError(getString(R.string.checkout_phone_required));
            edtRecipientPhone.requestFocus();
            return;
        }

        if (!PHONE_PATTERN.matcher(recipientPhone).matches()) {
            edtRecipientPhone.setError(getString(R.string.checkout_phone_invalid));
            edtRecipientPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(shippingAddress)) {
            edtShippingAddress.setError(getString(R.string.checkout_address_required));
            edtShippingAddress.requestFocus();
            return;
        }

        // Gọi RPC checkout_cod
        placeOrder(recipientName, recipientPhone, shippingAddress, customerNote, saveAddress);
    }

    private void placeOrder(String recipientName, String recipientPhone, 
                           String shippingAddress, String customerNote, boolean saveAddress) {
        
        showLoading(true);
        btnPlaceOrder.setEnabled(false);

        // Tạo request body cho RPC
        CheckoutRequest request = new CheckoutRequest(
            recipientName,
            recipientPhone,
            shippingAddress,
            customerNote,
            saveAddress
        );

        Call<List<CheckoutResponse>> call = dbService.checkoutCod(authHeader, request);
        call.enqueue(new Callback<List<CheckoutResponse>>() {
            @Override
            public void onResponse(Call<List<CheckoutResponse>> call, Response<List<CheckoutResponse>> response) {
                showLoading(false);
                btnPlaceOrder.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    CheckoutResponse result = response.body().get(0);
                    
                    Log.d(TAG, "Order placed successfully: " + result.getOrderCode());
                    
                    // Chuyển sang màn hình thành công
                    Intent intent = new Intent(CheckoutActivity.this, OrderSuccessActivity.class);
                    intent.putExtra("order_id", result.getOrderId());
                    intent.putExtra("order_code", result.getOrderCode());
                    intent.putExtra("total_amount", result.getTotalAmount());
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    // Parse error message từ response
                    String errorMessage = "Đặt hàng thất bại";
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            if (errorBody.contains("hết hàng") || errorBody.contains("stock")) {
                                errorMessage = "Một số sản phẩm đã hết hàng. Vui lòng kiểm tra lại giỏ hàng.";
                            } else if (errorBody.contains("message")) {
                                // Parse JSON error nếu có
                                errorMessage = errorBody;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error body", e);
                    }
                    
                    Toast.makeText(CheckoutActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Checkout failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<CheckoutResponse>> call, Throwable t) {
                showLoading(false);
                btnPlaceOrder.setEnabled(true);
                
                Toast.makeText(CheckoutActivity.this, R.string.common_network_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error during checkout", t);
            }
        });
    }

    private void showLoading(boolean show) {
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cartCall != null && !cartCall.isCanceled()) {
            cartCall.cancel();
        }
        if (profileCall != null && !profileCall.isCanceled()) {
            profileCall.cancel();
        }
    }
}
