package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.CartAdapter;
import com.example.glow_beauty_mentor.Models.CartItem;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.gson.JsonObject;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity hiển thị và quản lý giỏ hàng
 */
public class CartActivity extends AppCompatActivity {

    private static final String TAG = "CartActivity";

    // UI Components
    private ImageView btnBack;
    private TextView txtItemCount;
    private RecyclerView rvCart;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty, layoutSummary;
    private TextView txtError, btnContinueShopping;
    private TextView txtSubtotal, txtShippingFee, txtTotal;
    private TextView btnCheckout;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String userId;

    private CartAdapter adapter;
    private List<CartItem> cartItems;
    private DecimalFormat formatter = new DecimalFormat("#,###đ");

    // Request tracking
    private Call<List<CartItem>> cartCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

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
        setupRecyclerView();

        // Load giỏ hàng
        loadCart();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        txtItemCount = findViewById(R.id.txtItemCount);
        rvCart = findViewById(R.id.rvCart);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        layoutSummary = findViewById(R.id.layoutSummary);
        txtError = findViewById(R.id.txtError);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtShippingFee = findViewById(R.id.txtShippingFee);
        txtTotal = findViewById(R.id.txtTotal);
        btnCheckout = findViewById(R.id.btnCheckout);

        btnBack.setOnClickListener(v -> finish());
        txtError.setOnClickListener(v -> loadCart());
        btnContinueShopping.setOnClickListener(v -> finish());
        
        btnCheckout.setOnClickListener(v -> {
            // Kiểm tra giỏ hàng có sản phẩm hợp lệ không
            if (hasInvalidItems()) {
                Toast.makeText(this, R.string.checkout_out_of_stock_error, Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Chuyển sang màn hình checkout
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(this, cartItems);

        adapter.setOnCartActionListener(new CartAdapter.OnCartActionListener() {
            @Override
            public void onQuantityIncrease(CartItem item) {
                updateCartQuantity(item, item.getQuantity() + 1);
            }

            @Override
            public void onQuantityDecrease(CartItem item) {
                updateCartQuantity(item, item.getQuantity() - 1);
            }

            @Override
            public void onRemoveItem(CartItem item) {
                removeFromCart(item);
            }
        });

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(adapter);
    }

    private void loadCart() {
        // Hủy request cũ
        if (cartCall != null && !cartCall.isCanceled()) {
            cartCall.cancel();
        }

        showLoading();

        // Build select query với quan hệ product
        String select = "user_id,product_id,quantity,created_at,updated_at," +
                "product:products(" + Constants.PRODUCT_SELECT_WITH_RELATIONS + ")";
        String userIdFilter = "eq." + userId;
        String order = "created_at.desc";

        cartCall = dbService.getCartItems(authHeader, select, userIdFilter, order);
        cartCall.enqueue(new Callback<List<CartItem>>() {
            @Override
            public void onResponse(Call<List<CartItem>> call, Response<List<CartItem>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    cartItems.clear();
                    cartItems.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    
                    updateSummary();
                    showResult();
                    
                    Log.d(TAG, "Loaded " + cartItems.size() + " cart items");
                } else {
                    Log.e(TAG, "Failed to load cart: " + response.code());
                    showError();
                }
            }

            @Override
            public void onFailure(Call<List<CartItem>> call, Throwable t) {
                if (call.isCanceled()) return;
                
                Log.e(TAG, "Network error loading cart", t);
                showError();
            }
        });
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ bằng RPC
     */
    private void updateCartQuantity(CartItem item, int newQuantity) {
        Product product = item.getProduct();
        if (product == null) return;

        // Kiểm tra tồn kho
        if (newQuantity > product.getStockQuantity()) {
            Toast.makeText(this, 
                getString(R.string.cart_stock_limit, product.getStockQuantity()), 
                Toast.LENGTH_SHORT).show();
            return;
        }

        // Gọi RPC set_cart_quantity
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("p_product_id", item.getProductId());
        requestBody.addProperty("p_quantity", newQuantity);

        Call<List<CartItem>> call = dbService.setCartQuantity(authHeader, requestBody);
        call.enqueue(new Callback<List<CartItem>>() {
            @Override
            public void onResponse(Call<List<CartItem>> call, Response<List<CartItem>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // Cập nhật số lượng local
                    item.setQuantity(newQuantity);
                    adapter.notifyDataSetChanged();
                    updateSummary();
                    
                    Log.d(TAG, "Updated quantity to " + newQuantity);
                } else {
                    Toast.makeText(CartActivity.this, R.string.cart_update_error, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to update quantity: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<CartItem>> call, Throwable t) {
                Toast.makeText(CartActivity.this, R.string.cart_update_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error updating quantity", t);
            }
        });
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     */
    private void removeFromCart(CartItem item) {
        String userIdFilter = "eq." + userId;
        String productIdFilter = "eq." + item.getProductId();

        Call<Void> call = dbService.removeFromCart(authHeader, userIdFilter, productIdFilter);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful() || response.code() == 204) {
                    // Xóa khỏi danh sách local
                    cartItems.remove(item);
                    adapter.notifyDataSetChanged();
                    
                    updateSummary();
                    
                    if (cartItems.isEmpty()) {
                        showEmpty();
                    }
                    
                    Toast.makeText(CartActivity.this, 
                        "Đã xóa sản phẩm khỏi giỏ hàng", Toast.LENGTH_SHORT).show();
                    
                    Log.d(TAG, "Removed product " + item.getProductId() + " from cart");
                } else {
                    Toast.makeText(CartActivity.this, R.string.cart_remove_error, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to remove from cart: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(CartActivity.this, R.string.cart_remove_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error removing from cart", t);
            }
        });
    }

    /**
     * Kiểm tra có sản phẩm không hợp lệ (hết hàng, ngừng bán, vượt tồn kho)
     */
    private boolean hasInvalidItems() {
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product == null || !product.isActive() || 
                product.getStockQuantity() <= 0 || 
                item.getQuantity() > product.getStockQuantity()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Cập nhật phần tóm tắt giá
     */
    private void updateSummary() {
        int totalItems = 0;
        double subtotal = 0;

        for (CartItem item : cartItems) {
            if (item.getProduct() != null) {
                totalItems += item.getQuantity();
                subtotal += item.getProduct().getPrice() * item.getQuantity();
            }
        }

        // Cập nhật số lượng sản phẩm
        txtItemCount.setText(getString(R.string.cart_item_count, totalItems));

        // Cập nhật giá
        txtSubtotal.setText(formatter.format(subtotal));
        
        // Phí vận chuyển miễn phí trong MVP
        txtShippingFee.setText(R.string.cart_shipping_free);
        
        double total = subtotal; // + shipping fee nếu có
        txtTotal.setText(formatter.format(total));
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvCart.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutSummary.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
    }

    private void showResult() {
        progressBar.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);

        if (cartItems.isEmpty()) {
            showEmpty();
        } else {
            rvCart.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
            layoutSummary.setVisibility(View.VISIBLE);
        }
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        rvCart.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
        layoutSummary.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        
        txtItemCount.setText(getString(R.string.cart_item_count, 0));
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        rvCart.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutSummary.setVisibility(View.GONE);
        txtError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload cart khi quay lại màn hình
        loadCart();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Hủy request khi Activity bị hủy
        if (cartCall != null && !cartCall.isCanceled()) {
            cartCall.cancel();
        }
    }
}
