package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.glow_beauty_mentor.MainActivity;
import com.example.glow_beauty_mentor.R;

import java.text.DecimalFormat;

/**
 * Activity hiển thị thông báo đặt hàng thành công
 */
public class OrderSuccessActivity extends AppCompatActivity {

    private TextView txtOrderCode, txtTotalAmount;
    private TextView btnViewDetail, btnContinueShopping;

    private String orderId;
    private String orderCode;
    private double totalAmount;

    private DecimalFormat formatter = new DecimalFormat("#,###đ");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        // Nhận thông tin đơn hàng từ Intent
        orderId = getIntent().getStringExtra("order_id");
        orderCode = getIntent().getStringExtra("order_code");
        totalAmount = getIntent().getDoubleExtra("total_amount", 0);

        initViews();
        displayOrderInfo();
    }

    private void initViews() {
        txtOrderCode = findViewById(R.id.txtOrderCode);
        txtTotalAmount = findViewById(R.id.txtTotalAmount);
        btnViewDetail = findViewById(R.id.btnViewDetail);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);

        btnViewDetail.setOnClickListener(v -> {
            // Chuyển sang màn hình chi tiết đơn hàng
            Intent intent = new Intent(OrderSuccessActivity.this, OrderDetailActivity.class);
            intent.putExtra("order_id", orderId);
            startActivity(intent);
            finish();
        });

        btnContinueShopping.setOnClickListener(v -> {
            // Quay về trang chủ
            Intent intent = new Intent(OrderSuccessActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void displayOrderInfo() {
        txtOrderCode.setText(orderCode);
        txtTotalAmount.setText(formatter.format(totalAmount));
    }

    @Override
    public void onBackPressed() {
        // Chặn nút back, chỉ cho phép dùng 2 nút trong màn hình
        // Để tránh quay lại checkout
    }
}
