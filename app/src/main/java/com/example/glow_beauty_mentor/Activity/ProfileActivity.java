package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.glow_beauty_mentor.Activity.LoginActivity;
import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.response.UploadResponse;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.api.SupabaseStorageService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import okhttp3.MediaType;
import okhttp3.RequestBody;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ImageView imgProfileAvatar;
    private View btnChangeAvatar;
    private TextView txtProfileName, txtProfileRole;
    private EditText edtProfileEmail, edtProfileFullName, edtProfilePhone;
    private AppCompatButton btnSaveProfile, btnLogout;
    private View btnMyOrders;
    private FrameLayout layoutLoading;

    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String token;
    private String userId;
    private boolean isNewProfile = false;
    private String currentAvatarUrl;
    private ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher;
    private long avatarCacheSignature = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // Tránh tràn viền đè thanh hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(this);

        // Kiểm tra trạng thái đăng nhập
        if (!sessionManager.isLoggedIn()) {
            goToLogin();
            return;
        }

        token = sessionManager.getAccessToken();
        userId = sessionManager.getUserId();

        // Khởi tạo Retrofit service
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        // Đăng ký nhận hình ảnh từ PhotoPicker
        pickMediaLauncher = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(),
            uri -> {
                if (uri != null) {
                    // Đã chọn ảnh thành công -> tiến hành upload lên server
                    uploadAvatarToServer(uri);
                } else {
                    showToast("Chưa chọn hình ảnh nào.");
                }
            }
        );

        initViews();
        setupClickListeners();
        loadProfileData();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        imgProfileAvatar = findViewById(R.id.imgProfileAvatar);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileRole = findViewById(R.id.txtProfileRole);
        edtProfileEmail = findViewById(R.id.edtProfileEmail);
        edtProfileFullName = findViewById(R.id.edtProfileFullName);
        edtProfilePhone = findViewById(R.id.edtProfilePhone);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnMyOrders = findViewById(R.id.btnMyOrders);
        layoutLoading = findViewById(R.id.layoutLoading);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        // Đổi avatar - mở PhotoPicker hệ thống để chọn hình ảnh
        btnChangeAvatar.setOnClickListener(v -> {
            pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
        });

        // Lưu thông tin
        btnSaveProfile.setOnClickListener(v -> updateProfileData());

        // Đơn hàng của tôi
        btnMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });

        // Đăng xuất
        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            showToast("Đã đăng xuất thành công!");
            goToLogin();
        });
    }

    // Tải thông tin Profile từ Supabase
    private void loadProfileData() {
        showLoading(true);
        android.util.Log.d("ProfileDebug", "Token hiện tại: " + (token != null ? token.substring(0, Math.min(token.length(), 15)) + "..." : "null"));
        android.util.Log.d("ProfileDebug", "UserId hiện tại: " + userId);
        android.util.Log.d("ProfileDebug", "UserEmail hiện tại: " + sessionManager.getUserEmail());

        String authHeader = "Bearer " + token;
        String idFilter = "eq." + userId;

        dbService.getProfile(authHeader, idFilter).enqueue(new Callback<List<Profile>>() {
            @Override
            public void onResponse(@NonNull Call<List<Profile>> call, @NonNull Response<List<Profile>> response) {
                showLoading(false);
                android.util.Log.d("ProfileDebug", "HTTP Status: " + response.code());
                
                if (response.isSuccessful() && response.body() != null) {
                    android.util.Log.d("ProfileDebug", "Số lượng profile trả về: " + response.body().size());
                    if (!response.body().isEmpty()) {
                        isNewProfile = false;
                        Profile profile = response.body().get(0);
                        android.util.Log.d("ProfileDebug", "Tải thành công profile của: " + profile.getFullName());
                        updateUI(profile);
                    } else {
                        // Mảng rỗng - tức là user chưa có record trong bảng profiles
                        isNewProfile = true;
                        Profile emptyProfile = new Profile();
                        emptyProfile.setId(userId);
                        emptyProfile.setEmail(sessionManager.getUserEmail());
                        emptyProfile.setFullName("");
                        emptyProfile.setPhone("");
                        emptyProfile.setRole("customer");
                        updateUI(emptyProfile);
                        showToast("Không tìm thấy dữ liệu cho User ID: " + userId + ". Hãy hoàn tất thông tin.");
                    }
                } else {
                    String errorBodyStr = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBodyStr = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    android.util.Log.e("ProfileDebug", "Lỗi API: " + response.code() + ", Error: " + errorBodyStr);
                    showToast("Lỗi tải thông tin (HTTP " + response.code() + "). Chi tiết xem Logcat.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Profile>> call, @NonNull Throwable t) {
                showLoading(false);
                android.util.Log.e("ProfileDebug", "Lỗi kết nối mạng", t);
                showToast("Lỗi kết nối mạng: " + t.getMessage());
            }
        });
    }

    // Cập nhật thông tin UI
    private void updateUI(Profile profile) {
        String fullName = profile.getFullName();
        String email = profile.getEmail() != null ? profile.getEmail() : sessionManager.getUserEmail();
        String phone = profile.getPhone();
        String role = profile.getRole();
        currentAvatarUrl = profile.getAvatarUrl();

        txtProfileName.setText(TextUtils.isEmpty(fullName) ? "Người dùng Glow Beauty" : fullName);
        edtProfileEmail.setText(email);
        edtProfileFullName.setText(fullName);
        edtProfilePhone.setText(phone);

        // Hiển thị ảnh đại diện bằng Glide (sử dụng signature để kiểm soát cache)
        if (!TextUtils.isEmpty(currentAvatarUrl)) {
            Glide.with(ProfileActivity.this)
                .load(currentAvatarUrl)
                .signature(new com.bumptech.glide.signature.ObjectKey(String.valueOf(avatarCacheSignature)))
                .placeholder(R.drawable.bg_avatar_placeholder)
                .error(R.drawable.bg_avatar_placeholder)
                .circleCrop()
                .into(imgProfileAvatar);
        } else {
            imgProfileAvatar.setImageResource(R.drawable.bg_avatar_placeholder);
        }

        // Hiển thị vai trò phù hợp và chỉ bật điều hướng khi người dùng là admin.
        txtProfileRole.setOnClickListener(null);
        txtProfileRole.setFocusable(false);
        txtProfileRole.setBackgroundResource(R.drawable.bg_category);
        txtProfileRole.setBackgroundTintList(getColorStateList(R.color.primary_pink_light));
        txtProfileRole.setTextColor(getColor(R.color.primary_pink_dark));

        if ("mentor".equalsIgnoreCase(role)) {
            txtProfileRole.setText("Người tư vấn (Mentor)");
            txtProfileRole.setBackgroundResource(R.drawable.bg_category);
            txtProfileRole.setBackgroundTintList(getColorStateList(R.color.rose_gold));
        } else if ("admin".equalsIgnoreCase(role)) {
            txtProfileRole.setText(R.string.admin_open_dashboard);
            txtProfileRole.setBackgroundTintList(getColorStateList(R.color.admin_primary_container));
            txtProfileRole.setTextColor(getColor(R.color.admin_primary));
            txtProfileRole.setFocusable(true);
            txtProfileRole.setOnClickListener(v -> {
                Intent adminIntent = new Intent(ProfileActivity.this, AdminDashboardActivity.class);
                startActivity(adminIntent);
            });
        } else {
            txtProfileRole.setText("Khách hàng (Customer)");
        }
    }

    // Gửi request PATCH cập nhật hoặc POST tạo mới hồ sơ cá nhân lên Supabase
    private void updateProfileData() {
        String fullName = edtProfileFullName.getText().toString().trim();
        String phone = edtProfilePhone.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            showToast("Họ tên không được để trống");
            return;
        }

        showLoading(true);
        String authHeader = "Bearer " + token;

        if (isNewProfile) {
            // Trường hợp tài khoản chưa có record trong profiles DB -> Gửi POST để tạo mới
            Profile newProfile = new Profile();
            newProfile.setId(userId);
            newProfile.setEmail(edtProfileEmail.getText().toString().trim());
            newProfile.setFullName(fullName);
            newProfile.setPhone(phone);
            newProfile.setRole("customer"); // mặc định là customer

            dbService.createProfile(authHeader, newProfile).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    showLoading(false);
                    if (response.isSuccessful()) {
                        isNewProfile = false; // Đã tạo thành công, từ giờ sẽ là update
                        showToast("Khởi tạo thông tin cá nhân thành công!");
                        txtProfileName.setText(fullName);
                    } else {
                        showToast("Khởi tạo thất bại (Mã lỗi " + response.code() + ")");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    showLoading(false);
                    showToast("Lỗi kết nối mạng: " + t.getMessage());
                }
            });
        } else {
            // Trường hợp đã có record -> Gửi PATCH để cập nhật
            String idFilter = "eq." + userId;
            Profile updatedProfile = new Profile(fullName, phone, currentAvatarUrl);

            dbService.updateProfile(authHeader, idFilter, updatedProfile).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    showLoading(false);
                    if (response.isSuccessful()) {
                        showToast("Cập nhật thông tin thành công!");
                        txtProfileName.setText(fullName);
                    } else {
                        showToast("Cập nhật thất bại (Mã lỗi " + response.code() + ")");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    showLoading(false);
                    showToast("Lỗi kết nối mạng: " + t.getMessage());
                }
            });
        }
    }

    private void showLoading(boolean isLoading) {
        layoutLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    private void showToast(String message) {
        Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private void goToLogin() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Đọc dữ liệu nhị phân từ URI và nén ảnh
    private byte[] getBytesFromUri(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        if (inputStream == null) return null;
        
        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        
        // Nén ảnh JPEG ở chất lượng 80% để giảm dung lượng tải lên
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    // Tải ảnh đại diện lên Supabase Storage và cập nhật URL
    private void uploadAvatarToServer(Uri imageUri) {
        try {
            byte[] imageBytes = getBytesFromUri(imageUri);
            if (imageBytes == null) {
                showToast("Không thể đọc tệp ảnh!");
                return;
            }

            showLoading(true);
            
            // Khởi tạo Supabase Storage Service
            SupabaseStorageService storageService = RetrofitClient.getClient().create(SupabaseStorageService.class);
            
            // Định dạng tên file cố định: user_uuid/avatar.jpg theo yêu cầu của user
            String fileName = userId + "/avatar.jpg";
            
            // Tạo RequestBody nhị phân
            RequestBody requestBody = RequestBody.create(imageBytes, MediaType.parse("image/jpeg"));
            String authHeader = "Bearer " + token;

            // Gọi API tải lên bucket 'avatars'
            storageService.uploadAvatar(authHeader, "true", "3600", "avatars", fileName, requestBody).enqueue(new Callback<UploadResponse>() {
                @Override
                public void onResponse(@NonNull Call<UploadResponse> call, @NonNull Response<UploadResponse> response) {
                    if (response.isSuccessful()) {

                        String publicUrl = Constants.SUPABASE_URL
                                + "storage/v1/object/public/avatars/" + fileName
                                + "?t=" + System.currentTimeMillis();

                        updateAvatarUrlInDatabase(publicUrl);

                    } else {

                        showLoading(false);
                        String errorMsg = "";
                        try {
                            if (response.errorBody() != null) {
                                errorMsg = response.errorBody().string();
                            }
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        android.util.Log.e("ProfileActivity", "Upload Storage error (" + response.code() + "): " + errorMsg);
                        showToast("Tải ảnh lên Storage thất bại (HTTP " + response.code() + "): " + errorMsg);

                    }
                }

                @Override
                public void onFailure(@NonNull Call<UploadResponse> call, @NonNull Throwable t) {
                    showLoading(false);
                    android.util.Log.e("ProfileActivity", "Upload Storage failure", t);
                    showToast("Lỗi kết nối khi tải ảnh: " + t.getMessage());
                }
            });

        } catch (IOException e) {
            e.printStackTrace();
            showToast("Đã xảy ra lỗi khi xử lý hình ảnh.");
        }
    }

    // Cập nhật trường avatar_url trong bảng profiles của Supabase DB
    private void updateAvatarUrlInDatabase(String publicUrl) {
        String authHeader = "Bearer " + token;
        String idFilter = "eq." + userId;
        
        Profile profileUpdate = new Profile();
        profileUpdate.setAvatarUrl(publicUrl);

        dbService.updateProfile(authHeader, idFilter, profileUpdate).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    showToast("Cập nhật ảnh đại diện thành công!");
                    currentAvatarUrl = publicUrl; // Cập nhật URL hiện tại
                    avatarCacheSignature = System.currentTimeMillis(); // Làm mới cache signature
                    
                    // Hiển thị ảnh đại diện mới qua Glide và làm mới cache
                    Glide.with(ProfileActivity.this)
                        .load(publicUrl)
                        .signature(new com.bumptech.glide.signature.ObjectKey(String.valueOf(avatarCacheSignature)))
                        .placeholder(R.drawable.bg_avatar_placeholder)
                        .error(R.drawable.bg_avatar_placeholder)
                        .circleCrop()
                        .into(imgProfileAvatar);
                        
                } else {
                    showToast("Cập nhật đường dẫn ảnh thất bại (HTTP " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                showLoading(false);
                showToast("Lỗi kết nối cập nhật cơ sở dữ liệu: " + t.getMessage());
            }
        });
    }
}
