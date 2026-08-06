package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;
import com.example.glow_beauty_mentor.api.SupabaseAPI;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPasswordActivity";

    // Header Views
    private ImageView btnBack;

    // Step Layouts
    private LinearLayout layoutEmailStep;
    private LinearLayout layoutPasswordStep;

    // Step 1 Views
    private EditText edtForgotEmail;
    private AppCompatButton btnSendOTP;

    // Step 3 Views
    private EditText edtNewPassword;
    private EditText edtConfirmNewPassword;
    private AppCompatButton btnChangePassword;

    // API & State
    private SupabaseAPI supabaseAPI;
    private String userEmail = "";
    private String recoveryToken = "";
    private int currentStep = 1;

    // Đăng ký nhận kết quả từ VerifyOtpActivity
    private final androidx.activity.result.ActivityResultLauncher<Intent> verifyOtpLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            recoveryToken = result.getData().getStringExtra("recovery_token");
                            showStep(3);
                            showToast("Xác thực thành công. Vui lòng nhập mật khẩu mới.");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Tránh tràn viền
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        supabaseAPI = new SupabaseAPI();

        initViews();
        setupClickListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBackNavigation();
            }
        });
    }

    private void initViews() {
        // Header
        btnBack = findViewById(R.id.btnBack);

        // Layouts
        layoutEmailStep = findViewById(R.id.layoutEmailStep);
        layoutPasswordStep = findViewById(R.id.layoutPasswordStep);

        // Step 1
        edtForgotEmail = findViewById(R.id.edtForgotEmail);
        btnSendOTP = findViewById(R.id.btnSendOTP);

        // Step 3
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmNewPassword = findViewById(R.id.edtConfirmNewPassword);
        btnChangePassword = findViewById(R.id.btnChangePassword);

        // Đảm bảo hiển thị đúng bước ban đầu
        showStep(1);

        // Nhận email truyền từ LoginActivity (nếu có)
        if (getIntent() != null && getIntent().hasExtra("email")) {
            String email = getIntent().getStringExtra("email");
            if (!TextUtils.isEmpty(email)) {
                edtForgotEmail.setText(email);
            }
        }
    }

    private void setupClickListeners() {
        // Nút quay lại ở Header
        btnBack.setOnClickListener(v -> handleBackNavigation());

        // BƯỚC 1: Gửi mã OTP
        btnSendOTP.setOnClickListener(v -> sendOTP());

        // BƯỚC 3: Đặt lại mật khẩu
        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    // Chuyển đổi hiển thị giữa các bước
    private void showStep(int step) {
        currentStep = step;
        runOnUiThread(() -> {
            layoutEmailStep.setVisibility(step == 1 ? View.VISIBLE : View.GONE);
            layoutPasswordStep.setVisibility(step == 3 ? View.VISIBLE : View.GONE);

            // Xoá nội dung cũ khi chuyển đổi
            if (step == 1) {
                recoveryToken = "";
            } else if (step == 3) {
                edtNewPassword.setText("");
                edtConfirmNewPassword.setText("");
            }
        });
    }

    // BƯỚC 1: Gửi yêu cầu OTP về Email
    private void sendOTP() {
        String email = edtForgotEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            showToast("Vui lòng nhập địa chỉ email");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Email không đúng định dạng");
            return;
        }

        btnSendOTP.setEnabled(false);
        btnSendOTP.setText("Đang gửi...");

        supabaseAPI.resetPassword(email, new SupabaseAPI.AuthApiCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                Log.d(TAG, "Gửi email OTP thành công");
                userEmail = email;

                runOnUiThread(() -> {
                    btnSendOTP.setEnabled(true);
                    btnSendOTP.setText("Gửi mã xác thực");
                    
                    // Khởi chạy VerifyOtpActivity dùng chung để xác thực OTP
                    Intent intent = new Intent(ForgotPasswordActivity.this, VerifyOtpActivity.class);
                    intent.putExtra("email", userEmail);
                    intent.putExtra("type", "recovery");
                    verifyOtpLauncher.launch(intent);

                    showToast("Đã gửi mã xác thực tới email của bạn");
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Lỗi gửi OTP: " + errorMessage);
                runOnUiThread(() -> {
                    btnSendOTP.setEnabled(true);
                    btnSendOTP.setText("Gửi mã xác thực");
                    showToast("Gửi mã thất bại: " + errorMessage);
                });
            }
        });
    }

    // BƯỚC 3: Đổi mật khẩu mới
    private void changePassword() {
        String newPassword = edtNewPassword.getText().toString().trim();
        String confirmPassword = edtConfirmNewPassword.getText().toString().trim();

        if (TextUtils.isEmpty(newPassword)) {
            showToast("Vui lòng nhập mật khẩu mới");
            return;
        }

        if (newPassword.length() < 6) {
            showToast("Mật khẩu mới phải có ít nhất 6 ký tự");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showToast("Mật khẩu xác nhận không trùng khớp");
            return;
        }

        if (TextUtils.isEmpty(recoveryToken)) {
            showToast("Phiên xác thực đã hết hạn, vui lòng thực hiện lại từ đầu");
            showStep(1);
            return;
        }

        btnChangePassword.setEnabled(false);
        btnChangePassword.setText("Đang cập nhật...");

        // Gọi API update user password
        supabaseAPI.updateUserPassword(recoveryToken, newPassword, new SupabaseAPI.AuthApiCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                Log.d(TAG, "Đổi mật khẩu thành công");
                runOnUiThread(() -> {
                    btnChangePassword.setEnabled(true);
                    btnChangePassword.setText("Đặt lại mật khẩu");
                    showToast("Đổi mật khẩu thành công! Vui lòng đăng nhập lại.");

                    // Quay về LoginActivity
                    Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Lỗi đổi mật khẩu: " + errorMessage);
                runOnUiThread(() -> {
                    btnChangePassword.setEnabled(true);
                    btnChangePassword.setText("Đặt lại mật khẩu");
                    showToast("Đổi mật khẩu thất bại: " + errorMessage);
                });
            }
        });
    }

    // Xử lý nút Back của hệ thống hoặc Header
    private void handleBackNavigation() {
        if (currentStep == 3) {
            showStep(1); // Cho phép quay lại bước 1 để làm lại luồng nếu muốn
        } else {
            finish();
        }
    }

    private void showToast(String message) {
        Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
