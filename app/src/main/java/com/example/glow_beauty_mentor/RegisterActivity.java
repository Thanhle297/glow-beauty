package com.example.glow_beauty_mentor;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFullName, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private CheckBox chkAgreeTerms;
    private AppCompatButton btnRegister;
    private TextView btnGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Tránh tràn viền đè nội dung hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        chkAgreeTerms = findViewById(R.id.chkAgreeTerms);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);
    }

    private void setupClickListeners() {
        // Nút Đăng ký tài khoản
        btnRegister.setOnClickListener(v -> {
            String fullName = edtFullName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();
            String confirmPassword = edtConfirmPassword.getText().toString().trim();

            if (TextUtils.isEmpty(fullName)) {
                showToast("Vui lòng nhập Họ và tên");
                return;
            }

            if (TextUtils.isEmpty(email)) {
                showToast("Vui lòng nhập Địa chỉ Email");
                return;
            }

            if (TextUtils.isEmpty(phone)) {
                showToast("Vui lòng nhập Số điện thoại");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                showToast("Vui lòng nhập Mật khẩu");
                return;
            }

            if (TextUtils.isEmpty(confirmPassword)) {
                showToast("Vui lòng xác nhận lại Mật khẩu");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showToast("Mật khẩu xác nhận không khớp!");
                return;
            }

            if (!chkAgreeTerms.isChecked()) {
                showToast("Bạn phải đồng ý với Điều khoản dịch vụ để tiếp tục");
                return;
            }

            // Giả lập Đăng ký thành công, đưa người dùng quay lại Đăng nhập
            showToast("Đăng ký tài khoản thành công! Hãy đăng nhập.");
            finish(); // Đóng màn hình đăng ký để quay lại màn hình Login trước đó
        });

        // Quay lại màn hình Đăng nhập
        btnGoToLogin.setOnClickListener(v -> {
            finish(); // Tự động đóng RegisterActivity và quay lại LoginActivity trên Task Stack
        });
    }

    private void showToast(String message) {
        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
