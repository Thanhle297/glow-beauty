package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;
import com.example.glow_beauty_mentor.api.SupabaseAPI;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private EditText edtFullName, edtEmail, edtPhone, edtPassword, edtConfirmPassword;
    private CheckBox chkAgreeTerms;
    private AppCompatButton btnRegister;
    private TextView btnGoToLogin;

    // Khai báo đối tượng SupabaseAPI (Retrofit)
    private SupabaseAPI supabaseAPI;

    // Khai báo các view mới cho chức năng bảo mật mật khẩu
    private ImageView imgTogglePassword, imgToggleConfirmPassword;
    private TextView txtReqLength, txtReqUppercase, txtReqLowercase, txtReqNumber, txtReqSpecial;
    private TextView txtPasswordMatchStatus;
    private FrameLayout layoutLoading;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;
    private boolean isPasswordValid = false;

    // Launcher nhận kết quả xác thực OTP từ VerifyOtpActivity
    private final androidx.activity.result.ActivityResultLauncher<Intent> verifyOtpLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            showToast("Xác thực tài khoản thành công! Bạn có thể đăng nhập ngay bây giờ.");
                            finish();
                        }
                    });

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

        // Khởi tạo SupabaseAPI
        supabaseAPI = new SupabaseAPI();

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

        // Khởi tạo các view ẩn/hiện và gợi ý mật khẩu
        imgTogglePassword = findViewById(R.id.imgTogglePassword);
        imgToggleConfirmPassword = findViewById(R.id.imgToggleConfirmPassword);
        txtReqLength = findViewById(R.id.txtReqLength);
        txtReqUppercase = findViewById(R.id.txtReqUppercase);
        txtReqLowercase = findViewById(R.id.txtReqLowercase);
        txtReqNumber = findViewById(R.id.txtReqNumber);
        txtReqSpecial = findViewById(R.id.txtReqSpecial);
        txtPasswordMatchStatus = findViewById(R.id.txtPasswordMatchStatus);
        layoutLoading = findViewById(R.id.layoutLoading);
    }

    private void setupClickListeners() {
        // Nút ẩn/hiện mật khẩu chính
        imgTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                imgTogglePassword.setImageResource(R.drawable.ic_visibility_off);
            } else {
                edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                imgTogglePassword.setImageResource(R.drawable.ic_visibility);
            }
            isPasswordVisible = !isPasswordVisible;
            edtPassword.setSelection(edtPassword.getText().length());
        });

        // Nút ẩn/hiện xác nhận mật khẩu
        imgToggleConfirmPassword.setOnClickListener(v -> {
            if (isConfirmPasswordVisible) {
                edtConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                imgToggleConfirmPassword.setImageResource(R.drawable.ic_visibility_off);
            } else {
                edtConfirmPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                imgToggleConfirmPassword.setImageResource(R.drawable.ic_visibility);
            }
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            edtConfirmPassword.setSelection(edtConfirmPassword.getText().length());
        });

        // Lắng nghe thay đổi nội dung mật khẩu để kiểm tra độ mạnh yếu
        edtPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePassword(s.toString());
                checkPasswordMatch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Lắng nghe thay đổi xác nhận mật khẩu để so sánh mức độ khớp
        edtConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkPasswordMatch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Validate mật khẩu trống khi vừa tạo để hiển thị các gợi ý
        validatePassword("");

        // Nút Đăng ký tài khoản — gọi API Supabase qua Retrofit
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

            if (!isPasswordValid) {
                showToast("Mật khẩu chưa đáp ứng đầy đủ yêu cầu bảo mật!");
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

            // Hiển thị hiệu ứng chờ đăng ký
            layoutLoading.setVisibility(View.VISIBLE);
            btnRegister.setEnabled(false);
            btnRegister.setText("Đang đăng ký...");

            // Gọi API đăng ký qua Retrofit
            supabaseAPI.register(email, password, fullName, phone, new SupabaseAPI.AuthApiCallback() {
                @Override
                public void onSuccess(AuthResponse response) {
                    Log.d(TAG, "Register success");

                    runOnUiThread(() -> {
                        layoutLoading.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        btnRegister.setText("Đăng ký");

                        // Chuyển sang màn hình xác thực OTP dùng chung
                        Intent intent = new Intent(RegisterActivity.this, VerifyOtpActivity.class);
                        intent.putExtra("email", email);
                        intent.putExtra("type", "signup");
                        verifyOtpLauncher.launch(intent);

                        showToast("Đăng ký thành công! Vui lòng nhập mã OTP đã được gửi đến email của bạn.");
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Register error: " + errorMessage);

                    runOnUiThread(() -> {
                        layoutLoading.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        btnRegister.setText("Đăng ký");

                        showToast("Đăng ký thất bại: " + errorMessage);
                    });
                }
            });
        });

        // Quay lại màn hình Đăng nhập
        btnGoToLogin.setOnClickListener(v -> {
            finish(); // Tự động đóng RegisterActivity và quay lại LoginActivity trên Task Stack
        });
    }

    private void validatePassword(String password) {
        // 1. Độ dài >= 8 ký tự
        boolean hasMinLength = password.length() >= 8;
        // 2. Chữ hoa
        boolean hasUppercase = password.matches(".*[A-Z].*");
        // 3. Chữ thường
        boolean hasLowercase = password.matches(".*[a-z].*");
        // 4. Số
        boolean hasDigit = password.matches(".*[0-9].*");
        // 5. Ký tự đặc biệt
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\",.<>/?\\\\|`~].*");

        // Cập nhật trạng thái hiển thị động của các quy tắc
        updateRequirementState(txtReqLength, "Ít nhất 8 ký tự", hasMinLength);
        updateRequirementState(txtReqUppercase, "Có ít nhất 1 chữ hoa", hasUppercase);
        updateRequirementState(txtReqLowercase, "Có ít nhất 1 chữ thường", hasLowercase);
        updateRequirementState(txtReqNumber, "Có ít nhất 1 chữ số", hasDigit);
        updateRequirementState(txtReqSpecial, "Có ít nhất 1 ký tự đặc biệt", hasSpecial);

        isPasswordValid = hasMinLength && hasUppercase && hasLowercase && hasDigit && hasSpecial;
    }

    private void updateRequirementState(TextView tv, String requirementText, boolean isMet) {
        if (tv == null) return;
        if (isMet) {
            tv.setText("✓ " + requirementText);
            tv.setTextColor(ContextCompat.getColor(this, R.color.status_green));
        } else {
            tv.setText("✕ " + requirementText);
            tv.setTextColor(ContextCompat.getColor(this, R.color.status_red));
        }
    }

    private void checkPasswordMatch() {
        String password = edtPassword.getText().toString();
        String confirmPassword = edtConfirmPassword.getText().toString();

        if (txtPasswordMatchStatus == null) return;

        if (password.isEmpty() && confirmPassword.isEmpty()) {
            txtPasswordMatchStatus.setVisibility(View.GONE);
            return;
        }

        txtPasswordMatchStatus.setVisibility(View.VISIBLE);
        if (password.equals(confirmPassword)) {
            txtPasswordMatchStatus.setText("✓ Mật khẩu trùng khớp");
            txtPasswordMatchStatus.setTextColor(ContextCompat.getColor(this, R.color.status_green));
        } else {
            txtPasswordMatchStatus.setText("✕ Mật khẩu không trùng khớp");
            txtPasswordMatchStatus.setTextColor(ContextCompat.getColor(this, R.color.status_red));
        }
    }

    private void showToast(String message) {
        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
