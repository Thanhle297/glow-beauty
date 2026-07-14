package com.example.glow_beauty_mentor;

import android.content.Intent;
import android.graphics.Paint;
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

import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.bumptech.glide.Glide;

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
    
    // Flash Sale Section
    private TextView btnViewAllFlashSale;
    private TextView txtHour, txtMinute, txtSecond;
    private TextView txtOriginalPriceFlash1, txtOriginalPriceFlash2, txtOriginalPriceFlash3;
    private CardView cardProductFlash1, cardProductFlash2, cardProductFlash3;
    
    // Best Sellers Section
    private TextView btnViewAllBestSellers;
    private CardView cardBestSeller1, cardBestSeller2, cardBestSeller3, cardBestSeller4;
    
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

        // 3. Cài đặt các sự kiện Click (Listeners) giả lập chức năng demo
        setupClickListeners();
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
        txtOriginalPriceFlash1 = findViewById(R.id.txtOriginalPriceFlash1);
        txtOriginalPriceFlash2 = findViewById(R.id.txtOriginalPriceFlash2);
        txtOriginalPriceFlash3 = findViewById(R.id.txtOriginalPriceFlash3);
        cardProductFlash1 = findViewById(R.id.cardProductFlash1);
        cardProductFlash2 = findViewById(R.id.cardProductFlash2);
        cardProductFlash3 = findViewById(R.id.cardProductFlash3);

        // Best Sellers Section
        btnViewAllBestSellers = findViewById(R.id.btnViewAllBestSellers);
        cardBestSeller1 = findViewById(R.id.cardBestSeller1);
        cardBestSeller2 = findViewById(R.id.cardBestSeller2);
        cardBestSeller3 = findViewById(R.id.cardBestSeller3);
        cardBestSeller4 = findViewById(R.id.cardBestSeller4);

        // Bottom Navigation Bar
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Áp dụng gạch ngang cho giá gốc Flash Sale
        applyStrikeThrough();
    }

    /**
     * Hàm áp dụng định dạng gạch ngang cho TextView giá gốc của Flash Sale
     */
    private void applyStrikeThrough() {
        if (txtOriginalPriceFlash1 != null) {
            txtOriginalPriceFlash1.setPaintFlags(txtOriginalPriceFlash1.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        if (txtOriginalPriceFlash2 != null) {
            txtOriginalPriceFlash2.setPaintFlags(txtOriginalPriceFlash2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        if (txtOriginalPriceFlash3 != null) {
            txtOriginalPriceFlash3.setPaintFlags(txtOriginalPriceFlash3.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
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
        cardProductFlash1.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Tinh Chất Trị Mụn BHA"));
        cardProductFlash2.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Kem Dưỡng Ẩm Ultra Facial"));
        cardProductFlash3.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Son Kem Lỳ Rouge Velvet"));

        // Best Sellers Section
        btnViewAllBestSellers.setOnClickListener(v -> showToast("Xem danh sách toàn bộ Sản phẩm Bán chạy nhất"));
        cardBestSeller1.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Kem Chống Nắng La Roche-Posay"));
        cardBestSeller2.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Nước Tẩy Trang Bioderma"));
        cardBestSeller3.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Serum Hyaluronic Acid (HA) cấp ẩm"));
        cardBestSeller4.setOnClickListener(v -> showToast("Chi tiết sản phẩm: Mặt Nạ Giấy Nhau Thai Cừu"));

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