package com.example.glow_beauty_mentor;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.example.glow_beauty_mentor.Adapter.ProductAdapter;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // 1. Khai báo các đối tượng View để ánh xạ từ XML
    private ImageView imgUserAvatar;
    private TextView txtUserName;
    private long avatarCacheSignature = System.currentTimeMillis();
    private ImageView btnNotification, btnCart, btnFilter;
    private EditText edtSearch;
    
    // Banner & Categories
    private CardView cardPromoBanner;
    private TextView btnViewAllCategories;
    private LinearLayout btnCatSkincare, btnCatMakeup, btnCatHaircare, btnCatPerfume, btnCatLipstick;
    
    // AI Skin Mentor
    private CardView cardSkinMentor;
    private AppCompatButton btnStartSkinAnalysis;
    
    // Flash Sale Section & Best Sellers Section (Đã nâng cấp lên RecyclerView)
    private TextView btnViewAllFlashSale;
    private TextView txtHour, txtMinute, txtSecond;
    private TextView btnViewAllBestSellers;

    private RecyclerView rvFlashSale;
    private RecyclerView rvBestSellers;
    private ProductAdapter flashSaleAdapter;
    private ProductAdapter bestSellerAdapter;
    private final List<Product> flashSaleProducts = new ArrayList<>();
    private final List<Product> bestSellerProducts = new ArrayList<>();
    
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

        // 4. Tải danh sách sản phẩm động từ API hoặc Mock nếu lỗi
        loadProductsData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        avatarCacheSignature = System.currentTimeMillis(); // Làm mới cache signature khi quay lại màn hình
        loadUserData();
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

        // Khởi tạo các RecyclerView và Adapter
        rvFlashSale = findViewById(R.id.rvFlashSale);
        rvBestSellers = findViewById(R.id.rvBestSellers);

        // Cài đặt rvFlashSale nằm ngang
        rvFlashSale.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        flashSaleAdapter = new ProductAdapter(this, flashSaleProducts);
        rvFlashSale.setAdapter(flashSaleAdapter);

        // Cài đặt rvBestSellers dạng lưới 2 cột
        rvBestSellers.setLayoutManager(new GridLayoutManager(this, 2));
        bestSellerAdapter = new ProductAdapter(this, bestSellerProducts);
        // Ngăn RecyclerView tự cuộn, NestedScrollView sẽ xử lý việc cuộn chính
        rvBestSellers.setNestedScrollingEnabled(false);
        rvBestSellers.setAdapter(bestSellerAdapter);

        // Bottom Navigation Bar
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    /**
     * Tải danh sách sản phẩm động từ API của Supabase
     * Trong trường hợp API gặp lỗi hoặc chưa seed dữ liệu, sẽ kích hoạt dữ liệu mock dự phòng
     */
    private void loadProductsData() {
        com.example.glow_beauty_mentor.Utils.SessionManager sessionManager =
            new com.example.glow_beauty_mentor.Utils.SessionManager(this);
        String token = sessionManager.getAccessToken();
        String authHeader = "Bearer " + token;

        SupabaseDbService dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        // 1. Tải sản phẩm Flash Sale
        dbService.getProducts(authHeader, Constants.PRODUCT_SELECT_WITH_RELATIONS,
                "eq.true", null, null, null).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call, @NonNull Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    flashSaleProducts.clear();
                    flashSaleProducts.addAll(response.body());
                    flashSaleAdapter.notifyDataSetChanged();
                } else {
                    setupMockFlashSaleProducts();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                setupMockFlashSaleProducts();
            }
        });

        // 2. Tải sản phẩm Bán Chạy Nhất (Best Sellers)
        dbService.getProducts(authHeader, Constants.PRODUCT_SELECT_WITH_RELATIONS,
                null, "eq.true", null, null).enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call, @NonNull Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    bestSellerProducts.clear();
                    bestSellerProducts.addAll(response.body());
                    bestSellerAdapter.notifyDataSetChanged();
                } else {
                    setupMockBestSellerProducts();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                setupMockBestSellerProducts();
            }
        });
    }

    /**
     * Dữ liệu mẫu dự phòng cho Flash Sale
     */
    private void setupMockFlashSaleProducts() {
        flashSaleProducts.clear();
        flashSaleProducts.add(new Product(1, "Tinh Chất Trị Mụn BHA 2%", "Tinh chất hỗ trợ giảm mụn, tẩy tế bào chết hóa học sâu dưới lỗ chân lông giúp làm sạch bã nhờn, se khít lỗ chân lông hiệu quả.", 249000, 390000, "https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?q=80&w=300&auto=format&fit=crop", "Paula's Choice", "skincare", "oily", true, false, 4.8, 120));
        flashSaleProducts.add(new Product(2, "Kem Dưỡng Ẩm Ultra Facial Cream", "Kem dưỡng ẩm chuyên sâu cung cấp nước suốt 24h cho làn da mềm mịn, giảm tình trạng bong tróc và khô ráp.", 680000, 850000, "https://images.unsplash.com/photo-1601049541289-9b1b7bbbfe19?q=80&w=300&auto=format&fit=crop", "Kiehl's", "skincare", "dry", true, false, 4.9, 85));
        flashSaleProducts.add(new Product(3, "Son Kem Lỳ Rouge Velvet Lipstick", "Son kem lỳ mịn mượt như nhung, màu sắc thời thượng, lâu trôi lên tới 12 giờ liên tục mà không gây khô môi.", 168000, 280000, "https://images.unsplash.com/photo-1586495777744-4413f21062fa?q=80&w=300&auto=format&fit=crop", "Bourjois", "lipstick", "all", true, false, 4.7, 340));
        flashSaleAdapter.notifyDataSetChanged();
    }

    /**
     * Dữ liệu mẫu dự phòng cho Best Sellers
     */
    private void setupMockBestSellerProducts() {
        bestSellerProducts.clear();
        bestSellerProducts.add(new Product(4, "Kem Chống Nắng Anthelios XL", "Kem chống nắng kiểm soát dầu vượt trội, bảo vệ da khỏi tia UVA/UVB với chỉ số SPF 50+ cực cao, phù hợp cho da dầu mụn nhạy cảm.", 359000, 450000, "https://images.unsplash.com/photo-1598440947619-2c35fc9aa908?q=80&w=300&auto=format&fit=crop", "La Roche-Posay", "skincare", "oily", false, true, 4.9, 1250));
        bestSellerProducts.add(new Product(5, "Nước Tẩy Trang Sensibio H2O", "Nước tẩy trang dịu nhẹ cho mọi loại da, đặc biệt là da nhạy cảm. Giúp làm sạch bụi bẩn và lớp trang điểm mà không cần rửa lại với nước.", 395000, 480000, "https://images.unsplash.com/photo-1556229174-5e42a09e45af?q=80&w=300&auto=format&fit=crop", "Bioderma", "skincare", "sensitive", false, true, 4.8, 850));
        bestSellerProducts.add(new Product(6, "Serum Hyaluronic Acid (HA) Cấp Nước", "Tinh chất cấp ẩm chuyên sâu, chứa hàm lượng lớn HA giúp làn da căng bóng mịn màng, hỗ trợ giảm nếp nhăn li ti.", 290000, 390000, "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?q=80&w=300&auto=format&fit=crop", "L'Oreal", "skincare", "combination", false, true, 4.9, 420));
        bestSellerProducts.add(new Product(7, "Mặt Nạ Giấy Nhau Thai Cừu", "Mặt nạ phục hồi da hư tổn, làm dịu da tức thì sau điều trị mụn hoặc laser, mang lại làn da trắng sáng mịn màng.", 45000, 60000, "https://images.unsplash.com/photo-1512290923902-8a9f81dc236c?q=80&w=300&auto=format&fit=crop", "Rwine Beauty", "skincare", "all", false, true, 4.7, 98));
        bestSellerAdapter.notifyDataSetChanged();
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
        btnCart.setOnClickListener(v -> showToast("Chuyển tới màn hình Giỏ hàng"));
        btnFilter.setOnClickListener(v -> showToast("Mở bộ lọc nâng cao (Loại da, Thương hiệu, Giá cả)"));

        // Click Banner
        cardPromoBanner.setOnClickListener(v -> showToast("Xem chi tiết chương trình: Đại Tiệc Skincare - Giảm đến 50%"));

        // Click Danh mục (Categories)
        btnViewAllCategories.setOnClickListener(v -> showToast("Hiển thị tất cả danh mục mỹ phẩm"));
        btnCatSkincare.setOnClickListener(v -> showToast("Danh mục: Chăm sóc da (Serum, Toner, Sữa rửa mặt...)"));
        btnCatMakeup.setOnClickListener(v -> showToast("Danh mục: Trang điểm (Phấn nước, Cushion, Má hồng...)"));
        btnCatHaircare.setOnClickListener(v -> showToast("Danh mục: Chăm sóc tóc (Dầu gội, Tinh dầu phục hồi...)"));
        btnCatPerfume.setOnClickListener(v -> showToast("Danh mục: Nước hoa (EDP, EDT từ Pháp, Hàn Quốc...)"));
        btnCatLipstick.setOnClickListener(v -> showToast("Danh mục: Son môi (Son kem lỳ, Son tint, Son dưỡng...)"));

        // AI Skin Mentor
        btnStartSkinAnalysis.setOnClickListener(v -> 
            showToast("Đang kích hoạt Camera... Khởi động tính năng AI Mentor Quét & Phân tích da mặt."));

        // Flash Sale Section
        btnViewAllFlashSale.setOnClickListener(v -> showToast("Xem toàn bộ sản phẩm Flash Sale đang diễn ra"));

        // Best Sellers Section
        btnViewAllBestSellers.setOnClickListener(v -> showToast("Xem danh sách toàn bộ Sản phẩm Bán chạy nhất"));

        // Bottom Navigation Bar Listener (Sự kiện chuyển đổi Tab dưới đáy màn hình)
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    showToast("Bạn đang ở trang chủ");
                    return true;
                } else if (id == R.id.nav_categories) {
                    showToast("Mở màn hình phân loại danh mục sản phẩm");
                    return true;
                } else if (id == R.id.nav_mentor) {
                    showToast("Mở chức năng AI Skin Mentor - Trợ lý phân tích da cá nhân");
                    return true;
                } else if (id == R.id.nav_wishlist) {
                    showToast("Mở danh sách sản phẩm yêu thích của bạn");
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

    /**
     * Hàm tiện ích giúp hiển thị nhanh các thông báo ngắn khi người dùng tương tác
     */
    private void showToast(String message) {
        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}