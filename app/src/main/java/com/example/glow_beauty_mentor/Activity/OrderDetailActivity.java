package com.example.glow_beauty_mentor.Activity;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.OrderItemAdapter;
import com.example.glow_beauty_mentor.Models.Order;
import com.example.glow_beauty_mentor.Models.OrderItem;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity hiển thị chi tiết đơn hàng
 */
public class OrderDetailActivity extends AppCompatActivity {

    private static final String TAG = "OrderDetailActivity";

    // UI Components
    private ImageView btnBack;
    private ProgressBar progressBar;
    private LinearLayout layoutContent;
    private TextView txtError;
    
    private TextView txtOrderCode, txtOrderDate, txtOrderStatus, txtPaymentStatus;
    private TextView txtRecipientName, txtRecipientPhone, txtShippingAddress, txtCustomerNote;
    private RecyclerView rvOrderProducts;
    private TextView txtSubtotal, txtShippingFee, txtTotal;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String orderId;

    private OrderItemAdapter adapter;
    private List<OrderItem> orderItems;

    private DecimalFormat formatter = new DecimalFormat("#,###đ");
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Request tracking
    private Call<List<Order>> orderCall;
    private Call<List<OrderItem>> orderItemsCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        // Kiểm tra session
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String accessToken = sessionManager.getAccessToken();
        authHeader = "Bearer " + accessToken;
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        // Nhận order_id từ Intent
        orderId = getIntent().getStringExtra("order_id");
        if (orderId == null) {
            Toast.makeText(this, "Không tìm thấy thông tin đơn hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Khởi tạo UI
        initViews();
        setupRecyclerView();

        // Load chi tiết đơn hàng
        loadOrderDetail();
        loadOrderItems();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        layoutContent = findViewById(R.id.layoutContent);
        txtError = findViewById(R.id.txtError);
        
        txtOrderCode = findViewById(R.id.txtOrderCode);
        txtOrderDate = findViewById(R.id.txtOrderDate);
        txtOrderStatus = findViewById(R.id.txtOrderStatus);
        txtPaymentStatus = findViewById(R.id.txtPaymentStatus);
        
        txtRecipientName = findViewById(R.id.txtRecipientName);
        txtRecipientPhone = findViewById(R.id.txtRecipientPhone);
        txtShippingAddress = findViewById(R.id.txtShippingAddress);
        txtCustomerNote = findViewById(R.id.txtCustomerNote);
        
        rvOrderProducts = findViewById(R.id.rvOrderProducts);
        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtShippingFee = findViewById(R.id.txtShippingFee);
        txtTotal = findViewById(R.id.txtTotal);

        btnBack.setOnClickListener(v -> finish());
        txtError.setOnClickListener(v -> {
            loadOrderDetail();
            loadOrderItems();
        });
    }

    private void setupRecyclerView() {
        orderItems = new ArrayList<>();
        adapter = new OrderItemAdapter(this, orderItems);
        rvOrderProducts.setLayoutManager(new LinearLayoutManager(this));
        rvOrderProducts.setAdapter(adapter);
    }

    private void loadOrderDetail() {
        showLoading();

        String select = "*";
        String orderIdFilter = "eq." + orderId;

        orderCall = dbService.getOrderById(authHeader, select, orderIdFilter);
        orderCall.enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Order order = response.body().get(0);
                    displayOrderInfo(order);
                    showContent();
                    
                    Log.d(TAG, "Loaded order detail: " + order.getOrderCode());
                } else {
                    Log.e(TAG, "Failed to load order: " + response.code());
                    showError();
                }
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                Log.e(TAG, "Network error loading order", t);
                showError();
            }
        });
    }

    private void loadOrderItems() {
        String select = "*";
        String orderIdFilter = "eq." + orderId;

        orderItemsCall = dbService.getOrderItems(authHeader, select, orderIdFilter, "created_at.asc");
        orderItemsCall.enqueue(new Callback<List<OrderItem>>() {
            @Override
            public void onResponse(Call<List<OrderItem>> call, Response<List<OrderItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    orderItems.clear();
                    orderItems.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    
                    Log.d(TAG, "Loaded " + orderItems.size() + " order items");
                }
            }

            @Override
            public void onFailure(Call<List<OrderItem>> call, Throwable t) {
                Log.e(TAG, "Network error loading order items", t);
            }
        });
    }

    private void displayOrderInfo(Order order) {
        // Mã đơn hàng
        txtOrderCode.setText(order.getOrderCode());

        // Ngày đặt
        if (order.getCreatedAt() != null) {
            try {
                // Parse ISO 8601 string từ Supabase
                String isoDate = order.getCreatedAt();
                // Lấy phần ngày và giờ (yyyy-MM-ddTHH:mm:ss)
                String datePart = isoDate.substring(0, 10);
                String timePart = isoDate.length() > 10 ? isoDate.substring(11, 16) : "";
                // Chuyển từ yyyy-MM-dd sang dd/MM/yyyy
                String[] parts = datePart.split("-");
                String displayDate = parts[2] + "/" + parts[1] + "/" + parts[0];
                if (!timePart.isEmpty()) {
                    displayDate += " " + timePart;
                }
                txtOrderDate.setText("Ngày đặt: " + displayDate);
            } catch (Exception e) {
                txtOrderDate.setText("Ngày đặt: " + order.getCreatedAt());
            }
        }

        // Trạng thái đơn hàng
        String statusText = getStatusText(order.getStatus());
        int statusColor = getStatusColor(order.getStatus());
        txtOrderStatus.setText(statusText);
        txtOrderStatus.setBackgroundColor(statusColor);

        // Trạng thái thanh toán
        String paymentStatusText = getPaymentStatusText(order.getPaymentStatus());
        txtPaymentStatus.setText(paymentStatusText);

        // Thông tin nhận hàng
        txtRecipientName.setText("Người nhận: " + order.getRecipientName());
        txtRecipientPhone.setText("Số điện thoại: " + order.getRecipientPhone());
        txtShippingAddress.setText("Địa chỉ: " + order.getShippingAddress());

        // Ghi chú
        if (order.getCustomerNote() != null && !order.getCustomerNote().isEmpty()) {
            txtCustomerNote.setVisibility(View.VISIBLE);
            txtCustomerNote.setText("Ghi chú: " + order.getCustomerNote());
        } else {
            txtCustomerNote.setVisibility(View.GONE);
        }

        // Tổng tiền
        txtSubtotal.setText(formatter.format(order.getSubtotal()));
        
        if (order.getShippingFee() > 0) {
            txtShippingFee.setText(formatter.format(order.getShippingFee()));
        } else {
            txtShippingFee.setText(R.string.cart_shipping_free);
        }
        
        txtTotal.setText(formatter.format(order.getTotalAmount()));
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status.toLowerCase()) {
            case "pending":
                return getString(R.string.order_status_pending);
            case "confirmed":
                return getString(R.string.order_status_confirmed);
            case "shipping":
                return getString(R.string.order_status_shipping);
            case "delivered":
                return getString(R.string.order_status_delivered);
            case "cancelled":
                return getString(R.string.order_status_cancelled);
            default:
                return status;
        }
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status.toLowerCase()) {
            case "pending":
                return getColor(R.color.order_pending);
            case "confirmed":
                return getColor(R.color.order_confirmed);
            case "shipping":
                return getColor(R.color.order_shipping);
            case "delivered":
                return getColor(R.color.order_delivered);
            case "cancelled":
                return getColor(R.color.order_cancelled);
            default:
                return Color.GRAY;
        }
    }

    private String getPaymentStatusText(String status) {
        if (status == null) return "";
        switch (status.toLowerCase()) {
            case "unpaid":
                return getString(R.string.order_payment_unpaid);
            case "paid":
                return getString(R.string.order_payment_paid);
            case "failed":
                return getString(R.string.order_payment_failed);
            default:
                return status;
        }
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
    }

    private void showContent() {
        progressBar.setVisibility(View.GONE);
        layoutContent.setVisibility(View.VISIBLE);
        txtError.setVisibility(View.GONE);
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        layoutContent.setVisibility(View.GONE);
        txtError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderCall != null && !orderCall.isCanceled()) {
            orderCall.cancel();
        }
        if (orderItemsCall != null && !orderItemsCall.isCanceled()) {
            orderItemsCall.cancel();
        }
    }
}
