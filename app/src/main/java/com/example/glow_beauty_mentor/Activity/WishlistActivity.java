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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.ProductAdapter;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.WishlistItem;
import com.example.glow_beauty_mentor.Models.request.WishlistRequest;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity hiển thị danh sách sản phẩm yêu thích của người dùng
 */
public class WishlistActivity extends AppCompatActivity {

    private static final String TAG = "WishlistActivity";

    // UI Components
    private ImageView btnBack;
    private RecyclerView rvWishlist;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextView txtError;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String userId;

    private ProductAdapter adapter;
    private List<Product> productList;
    private Set<Integer> wishlistedProductIds;

    // Request tracking
    private Call<List<WishlistItem>> wishlistCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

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
        
        // Load danh sách yêu thích
        loadWishlist();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvWishlist = findViewById(R.id.rvWishlist);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        txtError = findViewById(R.id.txtError);

        btnBack.setOnClickListener(v -> finish());

        // Click retry khi lỗi
        txtError.setOnClickListener(v -> loadWishlist());
    }

    private void setupRecyclerView() {
        productList = new ArrayList<>();
        wishlistedProductIds = new HashSet<>();

        adapter = new ProductAdapter(this, productList);
        adapter.setWishlistedProductIds(wishlistedProductIds);
        
        // Đặt listener cho các thao tác
        adapter.setOnProductActionListener(new ProductAdapter.OnProductActionListener() {
            @Override
            public void onProductClick(Product product) {
                // Mở chi tiết sản phẩm
                Intent intent = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onWishlistToggle(Product product, boolean isCurrentlyWishlisted) {
                // Xóa khỏi wishlist
                removeFromWishlist(product);
            }
        });

        rvWishlist.setLayoutManager(new GridLayoutManager(this, 2));
        rvWishlist.setAdapter(adapter);
    }

    private void loadWishlist() {
        // Hủy request cũ nếu đang chạy
        if (wishlistCall != null && !wishlistCall.isCanceled()) {
            wishlistCall.cancel();
        }

        showLoading();

        // Build select query với quan hệ product
        String select = "user_id,product_id,created_at," +
                "product:products(" + Constants.PRODUCT_SELECT_WITH_RELATIONS + ")";
        String userIdFilter = "eq." + userId;
        String order = "created_at.desc";

        wishlistCall = dbService.getWishlists(authHeader, select, userIdFilter, order);
        wishlistCall.enqueue(new Callback<List<WishlistItem>>() {
            @Override
            public void onResponse(Call<List<WishlistItem>> call, Response<List<WishlistItem>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    List<WishlistItem> items = response.body();
                    
                    // Chuyển đổi WishlistItem thành Product
                    productList.clear();
                    wishlistedProductIds.clear();
                    
                    for (WishlistItem item : items) {
                        if (item.getProduct() != null) {
                            productList.add(item.getProduct());
                            wishlistedProductIds.add(item.getProductId());
                        }
                    }

                    adapter.setWishlistedProductIds(wishlistedProductIds);
                    adapter.notifyDataSetChanged();
                    showResult();
                    
                    Log.d(TAG, "Loaded " + productList.size() + " wishlist items");
                } else {
                    Log.e(TAG, "Failed to load wishlist: " + response.code());
                    showError();
                }
            }

            @Override
            public void onFailure(Call<List<WishlistItem>> call, Throwable t) {
                if (call.isCanceled()) return;
                
                Log.e(TAG, "Network error loading wishlist", t);
                showError();
            }
        });
    }

    /**
     * Xóa sản phẩm khỏi wishlist
     */
    private void removeFromWishlist(Product product) {
        String userIdFilter = "eq." + userId;
        String productIdFilter = "eq." + product.getId();

        Call<Void> call = dbService.removeFromWishlist(authHeader, userIdFilter, productIdFilter);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful() || response.code() == 204) {
                    // Xóa khỏi danh sách local
                    productList.remove(product);
                    wishlistedProductIds.remove(product.getId());
                    
                    adapter.setWishlistedProductIds(wishlistedProductIds);
                    adapter.notifyDataSetChanged();
                    
                    // Cập nhật trạng thái hiển thị
                    if (productList.isEmpty()) {
                        showEmpty();
                    }
                    
                    Toast.makeText(WishlistActivity.this, 
                        R.string.wishlist_remove_success, Toast.LENGTH_SHORT).show();
                    
                    Log.d(TAG, "Removed product " + product.getId() + " from wishlist");
                } else {
                    Toast.makeText(WishlistActivity.this, 
                        R.string.wishlist_remove_error, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to remove from wishlist: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(WishlistActivity.this, 
                    R.string.wishlist_remove_error, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Network error removing from wishlist", t);
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvWishlist.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
    }

    private void showResult() {
        progressBar.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
        
        if (productList.isEmpty()) {
            showEmpty();
        } else {
            rvWishlist.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        rvWishlist.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        rvWishlist.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        txtError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload wishlist khi quay lại màn hình
        loadWishlist();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Hủy request khi Activity bị hủy
        if (wishlistCall != null && !wishlistCall.isCanceled()) {
            wishlistCall.cancel();
        }
    }
}
