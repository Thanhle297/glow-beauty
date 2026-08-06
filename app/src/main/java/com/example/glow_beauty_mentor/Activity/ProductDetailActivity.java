package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.CartItem;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.WishlistItem;
import com.example.glow_beauty_mentor.Models.request.WishlistRequest;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.gson.JsonObject;

import java.text.DecimalFormat;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private static final String TAG = "ProductDetailActivity";

    private ImageView btnBack, btnToolbarCart, imgProductLarge, btnDetailWishlist;
    private TextView txtToolbarTitle, txtDetailSaleBadge, txtDetailBrand, txtDetailSkinType;
    private TextView txtDetailProductName, txtDetailRating, txtDetailPrice, txtDetailOriginalPrice, txtDetailDescription;
    private AppCompatButton btnAddToCart;

    private Product product;
    private boolean isWishlisted = false;
    private boolean isAddingToCart = false;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");

    // Session và API
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String userId;

    // Request tracking
    private Call<List<WishlistItem>> checkWishlistCall;
    private Call<Void> addWishlistCall;
    private Call<Void> removeWishlistCall;
    private Call<List<CartItem>> addToCartCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Kiểm tra session
        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            userId = sessionManager.getUserId();
            String accessToken = sessionManager.getAccessToken();
            authHeader = "Bearer " + accessToken;
            dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
        }

        // 1. Ánh xạ các view
        initViews();

        // 2. Nhận và hiển thị dữ liệu sản phẩm
        product = (Product) getIntent().getSerializableExtra("product");
        if (product != null) {
            displayProductDetails();
            
            // Kiểm tra trạng thái wishlist nếu đã đăng nhập
            if (sessionManager.isLoggedIn()) {
                checkWishlistStatus();
            }
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        }

        // 3. Thiết lập các click listeners
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnToolbarCart = findViewById(R.id.btnToolbarCart);
        imgProductLarge = findViewById(R.id.imgProductLarge);
        btnDetailWishlist = findViewById(R.id.btnDetailWishlist);
        txtToolbarTitle = findViewById(R.id.txtToolbarTitle);
        txtDetailSaleBadge = findViewById(R.id.txtDetailSaleBadge);
        txtDetailBrand = findViewById(R.id.txtDetailBrand);
        txtDetailSkinType = findViewById(R.id.txtDetailSkinType);
        txtDetailProductName = findViewById(R.id.txtDetailProductName);
        txtDetailRating = findViewById(R.id.txtDetailRating);
        txtDetailPrice = findViewById(R.id.txtDetailPrice);
        txtDetailOriginalPrice = findViewById(R.id.txtDetailOriginalPrice);
        txtDetailDescription = findViewById(R.id.txtDetailDescription);
        btnAddToCart = findViewById(R.id.btnAddToCart);
    }

    private void displayProductDetails() {
        // Toolbar Title
        txtToolbarTitle.setText(product.getName());

        // Tên và thương hiệu
        txtDetailProductName.setText(product.getName());
        txtDetailBrand.setText(product.getBrandName());

        // Mô tả sản phẩm
        txtDetailDescription.setText(product.getDescription());

        // Điểm đánh giá
        txtDetailRating.setText(" " + product.getRating() + " (" + product.getReviewCount() + " lượt đánh giá)");

        // Giá bán và giá gốc
        txtDetailPrice.setText(formatter.format(product.getPrice()));

        if (product.getOriginalPrice() > product.getPrice()) {
            txtDetailOriginalPrice.setText(formatter.format(product.getOriginalPrice()));
            txtDetailOriginalPrice.setPaintFlags(txtDetailOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            txtDetailOriginalPrice.setVisibility(View.VISIBLE);

            // Tính phần trăm giảm giá
            int discount = (int) Math.round((1.0 - (product.getPrice() / product.getOriginalPrice())) * 100);
            if (discount > 0) {
                txtDetailSaleBadge.setText("-" + discount + "%");
                txtDetailSaleBadge.setVisibility(View.VISIBLE);
            } else {
                txtDetailSaleBadge.setVisibility(View.GONE);
            }
        } else {
            txtDetailOriginalPrice.setVisibility(View.GONE);
            txtDetailSaleBadge.setVisibility(View.GONE);
        }

        // Badge loại da phù hợp
        String skinType = product.getSkinType();
        if (skinType != null && !skinType.isEmpty()) {
            txtDetailSkinType.setVisibility(View.VISIBLE);
            switch (skinType.toLowerCase()) {
                case Constants.SKIN_TYPE_OILY:
                    txtDetailSkinType.setText("Phù hợp: Da dầu");
                    break;
                case Constants.SKIN_TYPE_DRY:
                    txtDetailSkinType.setText("Phù hợp: Da khô");
                    break;
                case Constants.SKIN_TYPE_COMBINATION:
                    txtDetailSkinType.setText("Phù hợp: Da hỗn hợp");
                    break;
                case Constants.SKIN_TYPE_SENSITIVE:
                    txtDetailSkinType.setText("Phù hợp: Da nhạy cảm");
                    break;
                default:
                    txtDetailSkinType.setText("Phù hợp: Mọi loại da");
                    break;
            }
        } else {
            txtDetailSkinType.setVisibility(View.GONE);
        }

        // Tải ảnh sản phẩm bằng Glide
        Glide.with(this)
                .load(product.getThumbnailUrl())
                .placeholder(R.drawable.bg_product_placeholder)
                .error(R.drawable.bg_product_placeholder)
                .into(imgProductLarge);
    }

    private void setupClickListeners() {
        // Quay lại
        btnBack.setOnClickListener(v -> finish());

        // Giỏ hàng trên Toolbar
        btnToolbarCart.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, CartActivity.class);
            startActivity(intent);
        });

        // Nút thêm vào giỏ hàng
        btnAddToCart.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (!product.isActive()) {
                Toast.makeText(this, "Sản phẩm hiện không còn bán", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (product.getStockQuantity() <= 0) {
                Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
                return;
            }
            
            addToCart();
        });

        // Nút Yêu thích (Wishlist)
        btnDetailWishlist.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
                return;
            }
            
            toggleWishlist();
        });
    }

    /**
     * Kiểm tra sản phẩm có trong wishlist không
     */
    private void checkWishlistStatus() {
        String select = "user_id,product_id";
        String userIdFilter = "eq." + userId;

        checkWishlistCall = dbService.getWishlists(authHeader, select, userIdFilter, null);
        checkWishlistCall.enqueue(new Callback<List<WishlistItem>>() {
            @Override
            public void onResponse(Call<List<WishlistItem>> call, Response<List<WishlistItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (WishlistItem item : response.body()) {
                        if (item.getProductId() == product.getId()) {
                            isWishlisted = true;
                            updateWishlistIcon();
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<List<WishlistItem>> call, Throwable t) {
                Log.e(TAG, "Failed to check wishlist status", t);
            }
        });
    }

    /**
     * Toggle trạng thái wishlist
     */
    private void toggleWishlist() {
        if (isWishlisted) {
            removeFromWishlist();
        } else {
            addToWishlist();
        }
    }

    private void addToWishlist() {
        WishlistRequest request = new WishlistRequest(userId, product.getId());

        addWishlistCall = dbService.addToWishlist(authHeader, "return=minimal", request);
        addWishlistCall.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    isWishlisted = true;
                    updateWishlistIcon();
                    Toast.makeText(ProductDetailActivity.this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Added to wishlist: " + product.getName());
                } else {
                    Toast.makeText(ProductDetailActivity.this, R.string.common_error, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to add to wishlist: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, R.string.common_network_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error adding to wishlist", t);
            }
        });
    }

    private void removeFromWishlist() {
        String userIdFilter = "eq." + userId;
        String productIdFilter = "eq." + product.getId();

        removeWishlistCall = dbService.removeFromWishlist(authHeader, userIdFilter, productIdFilter);
        removeWishlistCall.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    isWishlisted = false;
                    updateWishlistIcon();
                    Toast.makeText(ProductDetailActivity.this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Removed from wishlist: " + product.getName());
                } else {
                    Toast.makeText(ProductDetailActivity.this, R.string.common_error, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to remove from wishlist: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, R.string.common_network_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error removing from wishlist", t);
            }
        });
    }

    private void updateWishlistIcon() {
        if (isWishlisted) {
            btnDetailWishlist.setImageResource(R.drawable.ic_heart);
            btnDetailWishlist.setColorFilter(getResources().getColor(R.color.red));
        } else {
            btnDetailWishlist.setImageResource(R.drawable.ic_heart_outline);
            btnDetailWishlist.setColorFilter(getResources().getColor(R.color.text_secondary));
        }
    }

    /**
     * Thêm sản phẩm vào giỏ hàng qua RPC
     */
    private void addToCart() {
        if (isAddingToCart) return;
        
        isAddingToCart = true;
        btnAddToCart.setEnabled(false);
        btnAddToCart.setText("Đang thêm...");

        JsonObject body = new JsonObject();
        body.addProperty("p_product_id", product.getId());
        body.addProperty("p_quantity", 1);

        addToCartCall = dbService.addToCart(authHeader, body);
        addToCartCall.enqueue(new Callback<List<CartItem>>() {
            @Override
            public void onResponse(Call<List<CartItem>> call, Response<List<CartItem>> response) {
                isAddingToCart = false;
                btnAddToCart.setEnabled(true);
                btnAddToCart.setText("Thêm vào giỏ hàng");

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProductDetailActivity.this, 
                        "Đã thêm " + product.getName() + " vào giỏ hàng", 
                        Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Added to cart: " + product.getName());
                } else {
                    // Parse lỗi từ RPC
                    String errorMessage = getString(R.string.common_error);
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            if (errorBody.contains("hết hàng") || errorBody.contains("stock")) {
                                errorMessage = "Sản phẩm đã hết hàng";
                            } else if (errorBody.contains("ngừng bán") || errorBody.contains("inactive")) {
                                errorMessage = "Sản phẩm hiện không còn bán";
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error body", e);
                    }
                    
                    Toast.makeText(ProductDetailActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to add to cart: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<CartItem>> call, Throwable t) {
                isAddingToCart = false;
                btnAddToCart.setEnabled(true);
                btnAddToCart.setText("Thêm vào giỏ hàng");
                
                Toast.makeText(ProductDetailActivity.this, R.string.common_network_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error adding to cart", t);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (checkWishlistCall != null && !checkWishlistCall.isCanceled()) {
            checkWishlistCall.cancel();
        }
        if (addWishlistCall != null && !addWishlistCall.isCanceled()) {
            addWishlistCall.cancel();
        }
        if (removeWishlistCall != null && !removeWishlistCall.isCanceled()) {
            removeWishlistCall.cancel();
        }
        if (addToCartCall != null && !addToCartCall.isCanceled()) {
            addToCartCall.cancel();
        }
    }
}
