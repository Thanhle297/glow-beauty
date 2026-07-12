package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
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

public class OtpVerifyActivity extends AppCompatActivity {

    private static final String TAG = "OtpVerifyActivity";

    private TextView txtOtpDescription, txtResendOtp, txtCountdown;
    private EditText edtOtp1, edtOtp2, edtOtp3, edtOtp4, edtOtp5, edtOtp6;
    private AppCompatButton btnVerifyOtp;

    private String email;
    private String otpType;        // "signup" hoặc "email"
    private String accessToken;    // chỉ có khi login (lưu tạm)

    private SupabaseAPI supabaseAPI;
    private CountDownTimer countDownTimer;
    private boolean canResend = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_otp_verify);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Nhận dữ liệu từ Intent
        email = getIntent().getStringExtra("email");
        otpType = getIntent().getStringExtra("otp_type");
        accessToken = getIntent().getStringExtra("access_token");

        supabaseAPI = new SupabaseAPI();

        initViews();
        setupOtpInputs();
        setupClickListeners();
        startCountdown();
    }

    private void initViews() {
        txtOtpDescription = findViewById(R.id.txtOtpDescription);
        txtResendOtp = findViewById(R.id.txtResendOtp);
        txtCountdown = findViewById(R.id.txtCountdown);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);

        edtOtp1 = findViewById(R.id.edtOtp1);
        edtOtp2 = findViewById(R.id.edtOtp2);
        edtOtp3 = findViewById(R.id.edtOtp3);
        edtOtp4 = findViewById(R.id.edtOtp4);
        edtOtp5 = findViewById(R.id.edtOtp5);
        edtOtp6 = findViewById(R.id.edtOtp6);

        if (email != null) {
            txtOtpDescription.setText("Mã xác thực 6 số đã được gửi tới\n" + email);
        }
    }

    private void setupOtpInputs() {
        EditText[] fields = {
                edtOtp1, edtOtp2, edtOtp3,
                edtOtp4, edtOtp5, edtOtp6
        };

        for (int i = 0; i < fields.length; i++) {
            final int idx = i;

            // Đổi background khi focus thay đổi
            fields[i].setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    v.setBackgroundResource(R.drawable.bg_otp_input_focused);
                } else {
                    v.setBackgroundResource(R.drawable.bg_otp_input);
                }
            });

            fields[i].addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                public void onTextChanged(CharSequence s, int st, int b, int c) {
                    if (s.length() == 1 && idx < fields.length - 1) {
                        fields[idx + 1].requestFocus();
                    }
                    if (idx == fields.length - 1 && s.length() == 1) {
                        verifyOtp(); // Auto-submit khi đủ 6 số
                    }
                }
                public void afterTextChanged(Editable s) {}
            });

            fields[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL
                        && event.getAction() == KeyEvent.ACTION_DOWN
                        && fields[idx].getText().length() == 0
                        && idx > 0) {
                    fields[idx - 1].requestFocus();
                    fields[idx - 1].setText("");
                    return true;
                }
                return false;
            });
        }
        edtOtp1.requestFocus();
    }

    private void setupClickListeners() {
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
        txtResendOtp.setOnClickListener(v -> {
            if (canResend) {
                resendOtp();
            }
        });
    }

    // ====== XÁC THỰC OTP ======
    private void verifyOtp() {
        String code = getOtpCode();
        if (code.length() < 6) {
            showToast("Vui lòng nhập đủ 6 số OTP");
            return;
        }

        btnVerifyOtp.setEnabled(false);
        btnVerifyOtp.setText("Đang xác thực...");

        supabaseAPI.verifyOtp(email, code, otpType, new SupabaseAPI.AuthApiCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                runOnUiThread(() -> {
                    btnVerifyOtp.setEnabled(true);
                    btnVerifyOtp.setText("Xác nhận OTP");

                    if ("signup".equals(otpType)) {
                        showToast("Xác thực thành công! Hãy đăng nhập.");
                        finish();
                    } else {
                        showToast("Chào mừng tới Glow Beauty!");
                        Intent intent = new Intent(OtpVerifyActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    btnVerifyOtp.setEnabled(true);
                    btnVerifyOtp.setText("Xác nhận OTP");
                    clearOtpFields();
                    showToast("Mã OTP không đúng hoặc đã hết hạn!");
                });
            }
        });
    }

    // ====== GỬI LẠI OTP ======
    private void resendOtp() {
        txtResendOtp.setEnabled(false);

        supabaseAPI.resendOtp(email, otpType, new SupabaseAPI.AuthApiCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                runOnUiThread(() -> {
                    showToast("Đã gửi lại mã OTP tới " + email);
                    clearOtpFields();
                    startCountdown();
                });
            }

            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    txtResendOtp.setEnabled(true);
                    showToast("Gửi lại thất bại: " + errorMessage);
                });
            }
        });
    }

    // ====== ĐẾM NGƯỢC 60s ======
    private void startCountdown() {
        canResend = false;
        txtResendOtp.setEnabled(false);
        txtResendOtp.setTextColor(getColor(R.color.text_secondary));

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(60000, 1000) {
            public void onTick(long ms) {
                txtCountdown.setText("Gửi lại mã sau " + (ms / 1000) + "s");
            }
            public void onFinish() {
                canResend = true;
                txtCountdown.setText("");
                txtResendOtp.setEnabled(true);
                txtResendOtp.setText("Gửi lại mã OTP");
                txtResendOtp.setTextColor(getColor(R.color.primary_pink));
            }
        }.start();
    }

    // ====== TIỆN ÍCH ======
    private String getOtpCode() {
        return edtOtp1.getText().toString()
                + edtOtp2.getText().toString()
                + edtOtp3.getText().toString()
                + edtOtp4.getText().toString()
                + edtOtp5.getText().toString()
                + edtOtp6.getText().toString();
    }

    private void clearOtpFields() {
        edtOtp1.setText("");
        edtOtp2.setText("");
        edtOtp3.setText("");
        edtOtp4.setText("");
        edtOtp5.setText("");
        edtOtp6.setText("");
        edtOtp1.requestFocus();
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
