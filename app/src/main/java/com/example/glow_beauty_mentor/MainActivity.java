package com.example.glow_beauty_mentor;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Activity.CategoryActivity;
import com.example.glow_beauty_mentor.Activity.ProductListActivity;
import com.example.glow_beauty_mentor.Adapter.ProductAdapter;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.Models.WishlistItem;
import com.example.glow_beauty_mentor.Models.request.WishlistRequest;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String POSTGREST_TRUE_FILTER = "eq.true";
    private static final String PRODUCT_ORDER_NEWEST = "created_at.desc";
    private static final String PRODUCT_ORDER_BEST_SELLER = "rating.desc,review_count.desc";
    private static final int FLASH_SALE_PREVIEW_LIMIT = 5;
    private static final int BEST_SELLER_PREVIEW_LIMIT = 4;
    private static final int ALL_PRODUCTS_PREVIEW_LIMIT = 6;
    private static final String CATEGORY_SLUG_SKINCARE = "skincare";
    private static final String CATEGORY_SLUG_MAKEUP = "makeup";
    private static final String CATEGORY_SLUG_HAIRCARE = "haircare";
    private static final String CATEGORY_SLUG_PERFUME = "perfume";
    private static final String CATEGORY_SLUG_LIPSTICK = "lipstick";

    // 1. Khai báo các đối tượng View để ánh xạ từ XML
    private ImageView imgUserAvatar;
    private TextView txtUserName;
    private long avatarCacheSignature = System.currentTimeMillis();
    private ImageView btnNotification, btnCart, btnSearch, btnFilter;
    private EditText edtSearch;
    
    // Banner & Categories
    private CardView cardPromoBanner;
    private TextView btnViewAllCategories;
    private LinearLayout btnCatSkincare, btnCatMakeup, btnCatHaircare, btnCatPerfume, btnCatLipstick;
    
    // AI Skin Mentor
    private CardView cardSkinMentor;
    private AppCompatButton btnStartSkinAnalysis;
    
    // Các khu vực sản phẩm
    private TextView btnViewAllFlashSale;
    private TextView txtHour, txtMinute, txtSecond;
    private TextView btnViewAllBestSellers;
    private TextView btnViewAllProducts;
    private TextView txtAllProductsState;
    private ProgressBar progressAllProducts;

    private RecyclerView rvFlashSale;
    private RecyclerView rvBestSellers;
    private RecyclerView rvAllProducts;
    private ProductAdapter flashSaleAdapter;
    private ProductAdapter bestSellerAdapter;
    private ProductAdapter allProductsAdapter;
    private final List<Product> flashSaleProducts = new ArrayList<>();
    private final List<Product> bestSellerProducts = new ArrayList<>();
    private final List<Product> allProducts = new ArrayList<>();
    
    // Wishlist tracking
    private final Set<Integer> wishlistedProductIds = new HashSet<>();
    
    // Bottom Navigation Bar
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Hỗ trợ hiển thị tràn viền (Edge-to-Edge) cho các thiết bị Android mới
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Cấu hình padding tự động tránh bị đè bởi thanh hệ thống (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Kiểm tra session đăng nhập
        com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
            new com.example.glow_beauty_mentor.Utils.SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, com.example.glow_beauty_mentor.Activity.LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // 2. Gọi hàm ánh xạ các View từ XML sang Java
        initViews();

        // 3. Cài đặt các sự kiện Click (Listeners)
        setupClickListeners();

        // 4. Tải danh sách sản phẩm đang mở bán từ Supabase
        loadProductsData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        avatarCacheSignature = System.currentTimeMillis(); // Làm mới cache signature khi quay lại màn hình
        if (bottomNavigation != null && bottomNavigation.getSelectedItemId() != R.id.nav_home) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
        loadUserData();
        loadWishlistStatus(); // Tải trạng thái wishlist mỗi khi quay lại màn hình
    }

    private void loadUserData() {
        com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
            new com.example.glow_beauty_mentor.Utils.SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            String token = sessionManager.getAccessToken();
            String userId = sessionManager.getUserId();
            
            SupabaseDbService dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
            dbService.getProfile("Bearer " + token, "eq." + userId).enqueue(new Callback<List<Profile>>() {
                @Override
                public void onResponse(@NonNull Call<List<Profile>> call, @NonNull Response<List<Profile>> response) {
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        Profile profile = response.body().get(0);
                        if (profile.getFullName() != null && !profile.getFullName().isEmpty()) {
                            txtUserName.setText("Hi, " + profile.getFullName() + "!");
                        } else {
                            txtUserName.setText("Hi, Người dùng!");
                        }
                        
                        // Hiển thị ảnh đại diện của người dùng bằng Glide
                        String avatarUrl = profile.getAvatarUrl();
                        if (avatarUrl != null && !avatarUrl.isEmpty()) {
                            Glide.with(MainActivity.this)
                                .load(avatarUrl)
                                .signature(new com.bumptech.glide.signature.ObjectKey(String.valueOf(avatarCacheSignature)))
                                .placeholder(R.drawable.bg_avatar_placeholder)
                                .error(R.drawable.bg_avatar_placeholder)
                                .circleCrop()
                                .into(imgUserAvatar);
                        } else {
                            imgUserAvatar.setImageResource(R.drawable.bg_avatar_placeholder);
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<Profile>> call, @NonNull Throwable t) {
                    // Bỏ qua lỗi kết nối ở trang chủ để tránh ảnh hưởng trải nghiệm người dùng
                }
            });
        }
    }

    /**
     * Hàm dùng để ánh xạ toàn bộ các view từ layout XML (findViewById)
     */
    private void initViews() {
        // Header & User Info
        imgUserAvatar = findViewById(R.id.imgUserAvatar);
        txtUserName = findViewById(R.id.txtUserName);
        btnNotification = findViewById(R.id.btnNotification);
        btnCart = findViewById(R.id.btnCart);
        btnSearch = findViewById(R.id.btnSearch);
        btnFilter = findViewById(R.id.btnFilter);
        edtSearch = findViewById(R.id.edtSearch);

        // Banner & Categories
        cardPromoBanner = findViewById(R.id.cardPromoBanner);
        btnViewAllCategories = findViewById(R.id.btnViewAllCategories);
        btnCatSkincare = findViewById(R.id.btnCatSkincare);
        btnCatMakeup = findViewById(R.id.btnCatMakeup);
        btnCatHaircare = findViewById(R.id.btnCatHaircare);
        btnCatPerfume = findViewById(R.id.btnCatPerfume);
        btnCatLipstick = findViewById(R.id.btnCatLipstick);

        // AI Skin Mentor
        cardSkinMentor = findViewById(R.id.cardSkinMentor);
        btnStartSkinAnalysis = findViewById(R.id.btnStartSkinAnalysis);

        // Flash Sale Section
        btnViewAllFlashSale = findViewById(R.id.btnViewAllFlashSale);
        txtHour = findViewById(R.id.txtHour);
        txtMinute = findViewById(R.id.txtMinute);
        txtSecond = findViewById(R.id.txtSecond);

        // Best Sellers Section
        btnViewAllBestSellers = findViewById(R.id.btnViewAllBestSellers);

        // Khu vực tất cả sản phẩm
        btnViewAllProducts = findViewById(R.id.btnViewAllProducts);
        txtAllProductsState = findViewById(R.id.txtAllProductsState);
        progressAllProducts = findViewById(R.id.progressAllProducts);

        // Khởi tạo các RecyclerView và Adapter
        rvFlashSale = findViewById(R.id.rvFlashSale);
        rvBestSellers = findViewById(R.id.rvBestSellers);
        rvAllProducts = findViewById(R.id.rvAllProducts);

        // Cài đặt rvFlashSale nằm ngang
        rvFlashSale.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        flashSaleAdapter = new ProductAdapter(this, flashSaleProducts);
        flashSaleAdapter.setWishlistedProductIds(wishlistedProductIds);
        flashSaleAdapter.setOnProductActionListener(createProductActionListener());
        rvFlashSale.setAdapter(flashSaleAdapter);

        // Cài đặt các danh sách dạng lưới 2 cột
        rvBestSellers.setLayoutManager(new GridLayoutManager(this, 2));
        bestSellerAdapter = new ProductAdapter(this, bestSellerProducts);
        bestSellerAdapter.setWishlistedProductIds(wishlistedProductIds);
        bestSellerAdapter.setOnProductActionListener(createProductActionListener());
        rvBestSellers.setNestedScrollingEnabled(false);
        rvBestSellers.setAdapter(bestSellerAdapter);

        rvAllProducts.setLayoutManager(new GridLayoutManager(this, 2));
        allProductsAdapter = new ProductAdapter(this, allProducts);
        allProductsAdapter.setWishlistedProductIds(wishlistedProductIds);
        allProductsAdapter.setOnProductActionListener(createProductActionListener());
        rvAllProducts.setNestedScrollingEnabled(false);
        rvAllProducts.setAdapter(allProductsAdapter);

        // Bottom Navigation Bar
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    /**
     * Tải các danh sách sản phẩm đang được mở bán từ Supabase.
     */
    private void loadProductsData() {
        com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
            new com.example.glow_beauty_mentor.Utils.SessionManager(this);
        String token = sessionManager.getAccessToken();
        String authHeader = "Bearer " + token;
        SupabaseDbService dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        loadFlashSaleProducts(dbService, authHeader);
        loadBestSellerProducts(dbService, authHeader);
        loadAllProducts(dbService, authHeader);
    }

    private void loadFlashSaleProducts(SupabaseDbService dbService, String authHeader) {
        dbService.getProducts(authHeader, Constants.PRODUCT_SELECT_WITH_RELATIONS,
                POSTGREST_TRUE_FILTER, POSTGREST_TRUE_FILTER, null, null, null,
                PRODUCT_ORDER_NEWEST, FLASH_SALE_PREVIEW_LIMIT)
            .enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(@NonNull Call<List<Product>> call,
                                       @NonNull Response<List<Product>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        updateProductList(
                            flashSaleProducts,
                            response.body(),
                            flashSaleAdapter,
                            rvFlashSale
                        );
                    } else {
                        clearProductList(flashSaleProducts, flashSaleAdapter, rvFlashSale);
                        Log.e(TAG, "Tải sản phẩm Flash Sale thất bại, HTTP " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                    clearProductList(flashSaleProducts, flashSaleAdapter, rvFlashSale);
                    Log.e(TAG, "Không thể kết nối khi tải sản phẩm Flash Sale", t);
                }
            });
    }

    private void loadBestSellerProducts(SupabaseDbService dbService, String authHeader) {
        dbService.getProducts(authHeader, Constants.PRODUCT_SELECT_WITH_RELATIONS,
                POSTGREST_TRUE_FILTER, null, POSTGREST_TRUE_FILTER, null, null,
                PRODUCT_ORDER_BEST_SELLER, BEST_SELLER_PREVIEW_LIMIT)
            .enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(@NonNull Call<List<Product>> call,
                                       @NonNull Response<List<Product>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        updateProductList(
                            bestSellerProducts,
                            response.body(),
                            bestSellerAdapter,
                            rvBestSellers
                        );
                    } else {
                        clearProductList(bestSellerProducts, bestSellerAdapter, rvBestSellers);
                        Log.e(TAG, "Tải sản phẩm bán chạy thất bại, HTTP " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                    clearProductList(bestSellerProducts, bestSellerAdapter, rvBestSellers);
                    Log.e(TAG, "Không thể kết nối khi tải sản phẩm bán chạy", t);
                }
            });
    }

    private void loadAllProducts(SupabaseDbService dbService, String authHeader) {
        showAllProductsLoading();
        dbService.getActiveProducts(
                authHeader,
                Constants.PRODUCT_SELECT_WITH_RELATIONS,
                POSTGREST_TRUE_FILTER,
                PRODUCT_ORDER_NEWEST,
                ALL_PRODUCTS_PREVIEW_LIMIT
            )
            .enqueue(new Callback<List<Product>>() {
                @Override
                public void onResponse(@NonNull Call<List<Product>> call,
                                       @NonNull Response<List<Product>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        allProducts.clear();
                        allProducts.addAll(response.body());
                        allProductsAdapter.notifyDataSetChanged();
                        showAllProductsResult();
                    } else {
                        showAllProductsError();
                        Log.e(TAG, "Tải tất cả sản phẩm thất bại, HTTP " + response.code());
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                    showAllProductsError();
                    Log.e(TAG, "Không thể kết nối khi tải tất cả sản phẩm", t);
                }
            });
    }

    private void updateProductList(List<Product> target,
                                   List<Product> products,
                                   ProductAdapter adapter,
                                   RecyclerView recyclerView) {
        target.clear();
        target.addAll(products);
        adapter.notifyDataSetChanged();
        recyclerView.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void clearProductList(List<Product> products,
                                  ProductAdapter adapter,
                                  RecyclerView recyclerView) {
        products.clear();
        adapter.notifyDataSetChanged();
        recyclerView.setVisibility(View.GONE);
    }

    private void showAllProductsLoading() {
        progressAllProducts.setVisibility(View.VISIBLE);
        txtAllProductsState.setVisibility(View.GONE);
        rvAllProducts.setVisibility(View.GONE);
    }

    private void showAllProductsResult() {
        progressAllProducts.setVisibility(View.GONE);
        if (allProducts.isEmpty()) {
            txtAllProductsState.setText(R.string.home_products_empty);
            txtAllProductsState.setVisibility(View.VISIBLE);
            rvAllProducts.setVisibility(View.GONE);
        } else {
            txtAllProductsState.setVisibility(View.GONE);
            rvAllProducts.setVisibility(View.VISIBLE);
        }
    }

    private void showAllProductsError() {
        allProducts.clear();
        allProductsAdapter.notifyDataSetChanged();
        progressAllProducts.setVisibility(View.GONE);
        rvAllProducts.setVisibility(View.GONE);
        txtAllProductsState.setText(R.string.home_products_load_error);
        txtAllProductsState.setVisibility(View.VISIBLE);
    }

    /**
     * Thiết lập các sự kiện click cho các View trên trang chủ
     * giúp sinh viên dễ dàng demo hoặc mở rộng chức năng sau này
     */
    private void setupClickListeners() {
        // Lời chào và Avatar
        View.OnClickListener userProfileListener = v -> {
            Intent intent = new Intent(MainActivity.this, com.example.glow_beauty_mentor.Activity.ProfileActivity.class);
            startActivity(intent);
        };
        imgUserAvatar.setOnClickListener(userProfileListener);
        txtUserName.setOnClickListener(userProfileListener);

        // Các nút trên Toolbar
        btnNotification.setOnClickListener(v -> showToast("Đang tải danh sách thông báo ưu đãi..."));
        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, com.example.glow_beauty_mentor.Activity.CartActivity.class);
            startActivity(intent);
        });
        btnSearch.setOnClickListener(v -> performProductSearch());
        edtSearch.setOnEditorActionListener((view, actionId, event) -> {
            boolean isSearchAction = actionId == EditorInfo.IME_ACTION_SEARCH;
            boolean isEnterKey = event != null
                && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                && event.getAction() == KeyEvent.ACTION_DOWN;
            if (isSearchAction || isEnterKey) {
                performProductSearch();
                return true;
            }
            return false;
        });
        btnFilter.setOnClickListener(v -> showToast("Mở bộ lọc nâng cao (Loại da, Thương hiệu, Giá cả)"));

        // Click Banner
        cardPromoBanner.setOnClickListener(v -> showToast("Xem chi tiết chương trình: Đại Tiệc Skincare - Giảm đến 50%"));

        // Mở trang danh mục hoặc đi thẳng tới danh mục được chọn bằng slug
        btnViewAllCategories.setOnClickListener(v -> openCategoryPage(null));
        btnCatSkincare.setOnClickListener(v -> openCategoryPage(CATEGORY_SLUG_SKINCARE));
        btnCatMakeup.setOnClickListener(v -> openCategoryPage(CATEGORY_SLUG_MAKEUP));
        btnCatHaircare.setOnClickListener(v -> openCategoryPage(CATEGORY_SLUG_HAIRCARE));
        btnCatPerfume.setOnClickListener(v -> openCategoryPage(CATEGORY_SLUG_PERFUME));
        btnCatLipstick.setOnClickListener(v -> openCategoryPage(CATEGORY_SLUG_LIPSTICK));

        // AI Skin Mentor
        btnStartSkinAnalysis.setOnClickListener(v -> 
            showToast("Đang kích hoạt Camera... Khởi động tính năng AI Mentor Quét & Phân tích da mặt."));

        // Mở danh sách đầy đủ theo từng khu vực sản phẩm
        btnViewAllFlashSale.setOnClickListener(v ->
            openProductList(ProductListActivity.SECTION_FLASH_SALE));
        btnViewAllBestSellers.setOnClickListener(v ->
            openProductList(ProductListActivity.SECTION_BEST_SELLER));
        btnViewAllProducts.setOnClickListener(v ->
            openProductList(ProductListActivity.SECTION_ALL_PRODUCTS));

        // Cho phép người dùng chạm vào thông báo lỗi/rỗng để tải lại dữ liệu sản phẩm
        txtAllProductsState.setOnClickListener(v -> loadProductsData());

        // Bottom Navigation Bar Listener (Sự kiện chuyển đổi Tab dưới đáy màn hình)
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    return true;
                } else if (id == R.id.nav_categories) {
                    openCategoryPage(null);
                    return true;
                } else if (id == R.id.nav_mentor) {
                    showToast("Mở chức năng AI Skin Mentor - Trợ lý phân tích da cá nhân");
                    return true;
                } else if (id == R.id.nav_wishlist) {
                    Intent intent = new Intent(MainActivity.this, com.example.glow_beauty_mentor.Activity.WishlistActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_profile) {
                    Intent intent = new Intent(MainActivity.this, com.example.glow_beauty_mentor.Activity.ProfileActivity.class);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
    }

    private void openCategoryPage(String categorySlug) {
        Intent intent = new Intent(this, CategoryActivity.class);
        if (categorySlug != null) {
            intent.putExtra(CategoryActivity.EXTRA_CATEGORY_SLUG, categorySlug);
        }
        startActivity(intent);
    }

    private void openProductList(String section) {
        Intent intent = new Intent(this, ProductListActivity.class);
        intent.putExtra(ProductListActivity.EXTRA_PRODUCT_SECTION, section);
        startActivity(intent);
    }

    private void performProductSearch() {
        String query = edtSearch.getText().toString().trim();
        if (query.isEmpty()) {
            edtSearch.setError(getString(R.string.product_search_query_required));
            edtSearch.requestFocus();
            return;
        }

        edtSearch.setError(null);
        Intent intent = new Intent(this, ProductListActivity.class);
        intent.putExtra(ProductListActivity.EXTRA_PRODUCT_SECTION, ProductListActivity.SECTION_SEARCH);
        intent.putExtra(ProductListActivity.EXTRA_SEARCH_QUERY, query);
        startActivity(intent);
    }

    /**
     * Hàm tiện ích giúp hiển thị nhanh các thông báo ngắn khi người dùng tương tác
     */
    private void showToast(String message) {
        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Tải danh sách product_id đã thêm vào wishlist của user hiện tại
     */
    private void loadWishlistStatus() {
        com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
            new com.example.glow_beauty_mentor.Utils.SessionManager(this);
        
        if (!sessionManager.isLoggedIn()) {
            return;
        }

        String token = sessionManager.getAccessToken();
        String userId = sessionManager.getUserId();
        String authHeader = "Bearer " + token;
        
        SupabaseDbService dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
        
        String select = "product_id";
        String userIdFilter = "eq." + userId;
        
        dbService.getWishlists(authHeader, select, userIdFilter, null)
            .enqueue(new Callback<List<WishlistItem>>() {
                @Override
                public void onResponse(@NonNull Call<List<WishlistItem>> call, 
                                       @NonNull Response<List<WishlistItem>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        wishlistedProductIds.clear();
                        for (WishlistItem item : response.body()) {
                            wishlistedProductIds.add(item.getProductId());
                        }
                        
                        // Cập nhật trạng thái tim trên tất cả adapter
                        if (flashSaleAdapter != null) {
                            flashSaleAdapter.setWishlistedProductIds(wishlistedProductIds);
                            flashSaleAdapter.notifyDataSetChanged();
                        }
                        if (bestSellerAdapter != null) {
                            bestSellerAdapter.setWishlistedProductIds(wishlistedProductIds);
                            bestSellerAdapter.notifyDataSetChanged();
                        }
                        if (allProductsAdapter != null) {
                            allProductsAdapter.setWishlistedProductIds(wishlistedProductIds);
                            allProductsAdapter.notifyDataSetChanged();
                        }
                        
                        Log.d(TAG, "Loaded wishlist: " + wishlistedProductIds.size() + " items");
                    }
                }
                
                @Override
                public void onFailure(@NonNull Call<List<WishlistItem>> call, @NonNull Throwable t) {
                    Log.e(TAG, "Failed to load wishlist status", t);
                }
            });
    }

    /**
     * Tạo listener cho các hành động trên card sản phẩm
     */
    private ProductAdapter.OnProductActionListener createProductActionListener() {
        return new ProductAdapter.OnProductActionListener() {
            @Override
            public void onProductClick(Product product) {
                Intent intent = new Intent(MainActivity.this, 
                    com.example.glow_beauty_mentor.Activity.ProductDetailActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }
            
            @Override
            public void onWishlistToggle(Product product, boolean isWishlisted) {
                com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
                    new com.example.glow_beauty_mentor.Utils.SessionManager(MainActivity.this);
                
                if (!sessionManager.isLoggedIn()) {
                    Toast.makeText(MainActivity.this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                
                String token = sessionManager.getAccessToken();
                String authHeader = "Bearer " + token;
                SupabaseDbService dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
                
                if (isWishlisted) {
                    // Xóa khỏi wishlist
                    String userIdFilter = "eq." + sessionManager.getUserId();
                    String productIdFilter = "eq." + product.getId();
                    dbService.removeFromWishlist(authHeader, userIdFilter, productIdFilter)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(@NonNull Call<Void> call, 
                                                   @NonNull Response<Void> response) {
                                if (response.isSuccessful()) {
                                    wishlistedProductIds.remove(product.getId());
                                    updateAllAdaptersWishlistStatus(product.getId(), false);
                                    Toast.makeText(MainActivity.this, R.string.wishlist_removed, 
                                        Toast.LENGTH_SHORT).show();
                                }
                            }
                            
                            @Override
                            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                                Toast.makeText(MainActivity.this, R.string.common_network_error, 
                                    Toast.LENGTH_SHORT).show();
                            }
                        });
                } else {
                    // Thêm vào wishlist
                    WishlistRequest request = new WishlistRequest(sessionManager.getUserId(), product.getId());
                    
                    dbService.addToWishlist(authHeader, "return=minimal", request)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(@NonNull Call<Void> call, 
                                                   @NonNull Response<Void> response) {
                                if (response.isSuccessful()) {
                                    wishlistedProductIds.add(product.getId());
                                    updateAllAdaptersWishlistStatus(product.getId(), true);
                                    Toast.makeText(MainActivity.this, R.string.wishlist_added, 
                                        Toast.LENGTH_SHORT).show();
                                }
                            }
                            
                            @Override
                            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                                Toast.makeText(MainActivity.this, R.string.common_network_error, 
                                    Toast.LENGTH_SHORT).show();
                            }
                        });
                }
            }
        };
    }

    /**
     * Cập nhật trạng thái wishlist của một sản phẩm trên tất cả adapter
     */
    private void updateAllAdaptersWishlistStatus(int productId, boolean isWishlisted) {
        if (flashSaleAdapter != null) {
            flashSaleAdapter.updateWishlistStatus(productId, isWishlisted);
        }
        if (bestSellerAdapter != null) {
            bestSellerAdapter.updateWishlistStatus(productId, isWishlisted);
        }
        if (allProductsAdapter != null) {
            allProductsAdapter.updateWishlistStatus(productId, isWishlisted);
        }
    }
}