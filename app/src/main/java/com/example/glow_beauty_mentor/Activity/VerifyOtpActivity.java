package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Models.response.AuthResponse;
import com.example.glow_beauty_mentor.api.SupabaseAPI;

public class VerifyOtpActivity extends AppCompatActivity {

    private static final String TAG = "VerifyOtpActivity";

    private ImageView btnBack;
    private TextView txtOtpDescription;
    private EditText edtOtp1, edtOtp2, edtOtp3, edtOtp4, edtOtp5, edtOtp6;
    private EditText[] otpInputs;
    private TextView txtErrorMessage;
    private TextView btnResendOtp;
    private TextView txtCountdown;
    private AppCompatButton btnVerifyOtp;

    private SupabaseAPI supabaseAPI;
    private String email = "";
    private String type = "";

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_verify_otp);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
          });

        supabaseAPI = new SupabaseAPI();

        // Lấy dữ liệu truyền từ Activity trước đó
        if (getIntent() != null) {
            email = getIntent().getStringExtra("email");
            type = getIntent().getStringExtra("type");
        }

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(type)) {
            Toast.makeText(this, "Thông tin xác thực không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupOtpInputs();
        setupClickListeners();
        startResendTimer();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        txtOtpDescription = findViewById(R.id.txtOtpDescription);
        edtOtp1 = findViewById(R.id.edtOtp1);
        edtOtp2 = findViewById(R.id.edtOtp2);
        edtOtp3 = findViewById(R.id.edtOtp3);
        edtOtp4 = findViewById(R.id.edtOtp4);
        edtOtp5 = findViewById(R.id.edtOtp5);
        edtOtp6 = findViewById(R.id.edtOtp6);
        txtErrorMessage = findViewById(R.id.txtErrorMessage);
        btnResendOtp = findViewById(R.id.btnResendOtp);
        txtCountdown = findViewById(R.id.txtCountdown);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);

        otpInputs = new EditText[]{edtOtp1, edtOtp2, edtOtp3, edtOtp4, edtOtp5, edtOtp6};

        txtOtpDescription.setText("Mã xác thực OTP đã được gửi đến email: " + email + ". Vui lòng kiểm tra hộp thư đến và nhập mã.");
    }

    private void setupOtpInputs() {
        for (int i = 0; i < otpInputs.length; i++) {
            final int index = i;
            otpInputs[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) {
                        if (index < otpInputs.length - 1) {
                            otpInputs[index + 1].requestFocus();
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                    txtErrorMessage.setVisibility(View.GONE);
                }
            });

            otpInputs[i].setOnKeyListener(new View.OnKeyListener() {
                @Override
                public boolean onKey(View v, int keyCode, KeyEvent event) {
                    if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                        if (otpInputs[index].getText().toString().isEmpty()) {
                            if (index > 0) {
                                otpInputs[index - 1].requestFocus();
                                otpInputs[index - 1].setText("");
                                return true;
                            }
                        }
                    }
                    return false;
                }
            });
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnVerifyOtp.setOnClickListener(v -> verifyOTP());

        btnResendOtp.setOnClickListener(v -> resendOTP());
    }

    private void verifyOTP() {
        StringBuilder otpBuilder = new StringBuilder();
        for (EditText edt : otpInputs) {
            otpBuilder.append(edt.getText().toString().trim());
        }
        String otp = otpBuilder.toString();

        if (otp.length() < 6) {
            showError("Vui lòng nhập đầy đủ mã OTP 6 chữ số");
            return;
        }

        btnVerifyOtp.setEnabled(false);
        btnVerifyOtp.setText("Đang xác thực...");

        supabaseAPI.verifyOTP(email, otp, type, new SupabaseAPI.AuthApiCallback() {
            @Override
            public void onSuccess(AuthResponse response) {
                Log.d(TAG, "Verify OTP success");
                runOnUiThread(() -> {
                    btnVerifyOtp.setEnabled(true);
                    btnVerifyOtp.setText("Xác thực");
                    
                    Intent data = new Intent();
                    data.putExtra("recovery_token", response.getAccessToken());
                    data.putExtra("email", email);
                    setResult(RESULT_OK, data);
                    finish();
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Verify OTP error: " + errorMessage);
                runOnUiThread(() -> {
                    btnVerifyOtp.setEnabled(true);
                    btnVerifyOtp.setText("Xác thực");
                    showError("Mã xác thực không đúng hoặc đã hết hạn");
                });
            }
        });
    }

    private void resendOTP() {
        if (isTimerRunning) return;

        btnResendOtp.setEnabled(false);
        btnResendOtp.setText("Đang gửi...");

        if ("recovery".equals(type)) {
            supabaseAPI.resetPassword(email, new SupabaseAPI.AuthApiCallback() {
                @Override
                public void onSuccess(AuthResponse response) {
                    Log.d(TAG, "Resend OTP success");
                    runOnUiThread(() -> {
                        btnResendOtp.setEnabled(true);
                        btnResendOtp.setText("Gửi lại mã");
                        startResendTimer();
                        Toast.makeText(VerifyOtpActivity.this, "Đã gửi lại mã OTP", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Resend OTP error: " + errorMessage);
                    runOnUiThread(() -> {
                        btnResendOtp.setEnabled(true);
                        btnResendOtp.setText("Gửi lại mã");
                        showError("Gửi lại mã thất bại: " + errorMessage);
                    });
                }
            });
        } else {
            supabaseAPI.resendOTP(email, type, new SupabaseAPI.AuthApiCallback() {
                @Override
                public void onSuccess(AuthResponse response) {
                    Log.d(TAG, "Resend OTP success");
                    runOnUiThread(() -> {
                        btnResendOtp.setEnabled(true);
                        btnResendOtp.setText("Gửi lại mã");
                        startResendTimer();
                        Toast.makeText(VerifyOtpActivity.this, "Đã gửi lại mã OTP", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Resend OTP error: " + errorMessage);
                    runOnUiThread(() -> {
                        btnResendOtp.setEnabled(true);
                        btnResendOtp.setText("Gửi lại mã");
                        showError("Gửi lại mã thất bại: " + errorMessage);
                    });
                }
            });
        }
    }

    private void startResendTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        btnResendOtp.setEnabled(false);
        btnResendOtp.setTextColor(getResources().getColor(R.color.text_secondary));
        txtCountdown.setVisibility(View.VISIBLE);
        isTimerRunning = true;

        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                txtCountdown.setText("(" + (millisUntilFinished / 1000) + "s)");
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                btnResendOtp.setEnabled(true);
                btnResendOtp.setTextColor(getResources().getColor(R.color.primary_pink));
                txtCountdown.setVisibility(View.GONE);
            }
        }.start();
    }

    private void showError(String message) {
        txtErrorMessage.setText(message);
        txtErrorMessage.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        super.onDestroy();
    }
}
