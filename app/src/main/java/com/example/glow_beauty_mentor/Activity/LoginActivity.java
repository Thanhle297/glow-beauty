package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.glow_beauty_mentor.MainActivity;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;
import com.example.glow_beauty_mentor.api.SupabaseAPI;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText edtEmail, edtPassword;
    private CheckBox chkRememberMe;
    private TextView btnForgotPassword;
    private AppCompatButton btnLogin;
    private FrameLayout btnGoogleLogin, btnFacebookLogin;
    private TextView btnGoToRegister;

    // Khai báo đối tượng SupabaseAPI (Retrofit)
    private SupabaseAPI supabaseAPI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Tránh tràn viền đè nội dung hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Khởi tạo SupabaseAPI
        supabaseAPI = new SupabaseAPI();

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        chkRememberMe = findViewById(R.id.chkRememberMe);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        btnFacebookLogin = findViewById(R.id.btnFacebookLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
    }

    private void setupClickListeners() {
        // Nút Đăng nhập chính — gọi API Supabase qua Retrofit
        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                showToast("Vui lòng nhập Email hoặc Số điện thoại");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                showToast("Vui lòng nhập mật khẩu");
                return;
            }

            // Disable nút login để tránh bấm nhiều lần
            btnLogin.setEnabled(false);
            btnLogin.setText("Đang đăng nhập...");

            // Gọi API đăng nhập qua Retrofit
            supabaseAPI.login(email, password, new SupabaseAPI.AuthApiCallback() {
                @Override
                public void onSuccess(AuthResponse response) {
                    Log.d(TAG, "Login success, token: " + response.getAccessToken());
                    String token = response.getAccessToken();

                    // Gửi OTP xác thực bước 2
                    supabaseAPI.sendOtp(email, new SupabaseAPI.AuthApiCallback() {
                        @Override
                        public void onSuccess(AuthResponse otpResponse) {
                            runOnUiThread(() -> {
                                btnLogin.setEnabled(true);
                                btnLogin.setText("Đăng nhập");

                                // Chuyển sang OTP Verify
                                Intent intent = new Intent(LoginActivity.this, OtpVerifyActivity.class);
                                intent.putExtra("email", email);
                                intent.putExtra("otp_type", "email");
                                intent.putExtra("access_token", token);
                                startActivity(intent);
                            });
                        }

                        @Override
                        public void onError(String errorMessage) {
                            Log.e(TAG, "Send OTP error: " + errorMessage);
                            runOnUiThread(() -> {
                                btnLogin.setEnabled(true);
                                btnLogin.setText("Đăng nhập");
                                showToast("Gửi OTP thất bại: " + errorMessage);
                            });
                        }
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Login error: " + errorMessage);

                    runOnUiThread(() -> {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("Đăng nhập");

                        showToast("Đăng nhập thất bại: " + errorMessage);
                    });
                }
            });
        });

        // Chuyển hướng sang màn hình Đăng ký
        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Quên mật khẩu — gọi API reset password qua Supabase
        btnForgotPassword.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                showToast("Vui lòng nhập Email trước khi khôi phục mật khẩu");
                return;
            }

            supabaseAPI.resetPassword(email, new SupabaseAPI.AuthApiCallback() {
                @Override
                public void onSuccess(AuthResponse response) {
                    Log.d(TAG, "Reset password success");

                    runOnUiThread(() ->
                            showToast("Đã gửi email khôi phục mật khẩu tới: " + email)
                    );
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Reset password error: " + errorMessage);

                    runOnUiThread(() ->
                            showToast("Gửi email khôi phục thất bại: " + errorMessage)
                    );
                }
            });
        });

        // Đăng nhập MXH
        btnGoogleLogin.setOnClickListener(v -> showToast("Đăng nhập bằng tài khoản Google..."));
        btnFacebookLogin.setOnClickListener(v -> showToast("Đăng nhập bằng tài khoản Facebook..."));
    }

    private void showToast(String message) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
