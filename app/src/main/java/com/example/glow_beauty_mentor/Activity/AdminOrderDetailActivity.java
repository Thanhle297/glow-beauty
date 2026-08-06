package com.example.glow_beauty_mentor.Activity;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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
import com.google.gson.JsonObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity chi tiết đơn hàng cho admin với các chức năng cập nhật trạng thái
 */
public class AdminOrderDetailActivity extends AppCompatActivity {

    private static final String TAG = "AdminOrderDetailActivity";

    // UI Components
    private ImageView btnBack;
    private ProgressBar progressBar;
    private LinearLayout layoutContent, layoutActions;
    private TextView txtError;
    
    private TextView txtOrderCode, txtOrderDate, txtOrderStatus, txtPaymentStatus;
    private TextView txtRecipientName, txtRecipientPhone, txtShippingAddress, txtCustomerNote;
    private RecyclerView rvOrderProducts;
    private TextView txtSubtotal, txtShippingFee, txtTotal;
    
    private Button btnConfirmOrder, btnStartShipping, btnCompleteOrder, btnCancelOrder;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String orderId;
    private Order currentOrder;

    private OrderItemAdapter adapter;
    private List<OrderItem> orderItems;

    private DecimalFormat formatter = new DecimalFormat("#,###đ");
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Request tracking
    private Call<List<Order>> orderCall;
    private Call<List<OrderItem>> orderItemsCall;
    private Call<Void> updateCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        // Kiểm tra session và quyền admin
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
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
        setupActionButtons();

        // Load chi tiết đơn hàng
        loadOrderDetail();
        loadOrderItems();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        layoutContent = findViewById(R.id.layoutContent);
        layoutActions = findViewById(R.id.layoutActions);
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
        
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);
        btnStartShipping = findViewById(R.id.btnStartShipping);
        btnCompleteOrder = findViewById(R.id.btnCompleteOrder);
        btnCancelOrder = findViewById(R.id.btnCancelOrder);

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

    private void setupActionButtons() {
        btnConfirmOrder.setOnClickListener(v -> confirmUpdateStatus("confirmed", "Xác nhận đơn hàng?"));
        btnStartShipping.setOnClickListener(v -> confirmUpdateStatus("shipping", "Bắt đầu giao hàng?"));
        btnCompleteOrder.setOnClickListener(v -> confirmUpdateStatus("delivered", "Xác nhận đã giao hàng?"));
        btnCancelOrder.setOnClickListener(v -> confirmUpdateStatus("cancelled", "Hủy đơn hàng này?"));
    }

    private void loadOrderDetail() {
        showLoading();

        String select = "*";
        String idFilter = "eq." + orderId;

        orderCall = dbService.getOrderById(authHeader, select, idFilter);
        orderCall.enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentOrder = response.body().get(0);
                    displayOrderInfo(currentOrder);
                    updateActionButtons(currentOrder.getStatus());
                    showContent();
                    
                    Log.d(TAG, "Loaded order detail: " + currentOrder.getOrderCode());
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

        orderItemsCall = dbService.getOrderItems(authHeader, select, orderIdFilter, null);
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
        String statusText = order.getStatusLabel();
        int statusColor = getStatusColor(order.getStatus());
        txtOrderStatus.setText(statusText);
        txtOrderStatus.setBackgroundColor(statusColor);

        // Trạng thái thanh toán
        txtPaymentStatus.setText(order.getPaymentStatusLabel());

        // Thông tin người nhận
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
            txtShippingFee.setTextColor(getColor(R.color.text_primary));
        } else {
            txtShippingFee.setText("Miễn phí");
            txtShippingFee.setTextColor(getColor(R.color.status_green));
        }
        
        txtTotal.setText(formatter.format(order.getTotalAmount()));
    }

    private void updateActionButtons(String status) {
        // Ẩn tất cả buttons trước
        btnConfirmOrder.setVisibility(View.GONE);
        btnStartShipping.setVisibility(View.GONE);
        btnCompleteOrder.setVisibility(View.GONE);
        btnCancelOrder.setVisibility(View.GONE);

        if (status == null) return;

        switch (status.toLowerCase()) {
            case "pending":
                // Chờ xác nhận -> có thể xác nhận hoặc hủy
                btnConfirmOrder.setVisibility(View.VISIBLE);
                btnCancelOrder.setVisibility(View.VISIBLE);
                break;
            case "confirmed":
                // Đã xác nhận -> có thể bắt đầu giao hoặc hủy
                btnStartShipping.setVisibility(View.VISIBLE);
                btnCancelOrder.setVisibility(View.VISIBLE);
                break;
            case "shipping":
                // Đang giao -> có thể hoàn thành
                btnCompleteOrder.setVisibility(View.VISIBLE);
                break;
            case "delivered":
            case "cancelled":
                // Đã giao hoặc đã hủy -> không có action
                break;
        }
    }

    private void confirmUpdateStatus(String newStatus, String message) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> updateOrderStatus(newStatus))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateOrderStatus(String newStatus) {
        if (updateCall != null && !updateCall.isCanceled()) {
            updateCall.cancel();
        }

        // Build update body
        JsonObject updates = new JsonObject();
        updates.addProperty("status", newStatus);

        // Build filter
        String idFilter = "eq." + orderId;

        updateCall = dbService.updateOrderStatus(authHeader, idFilter, updates);
        updateCall.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AdminOrderDetailActivity.this, 
                            "Cập nhật trạng thái thành công", Toast.LENGTH_SHORT).show();
                    
                    // Reload order detail
                    loadOrderDetail();
                    
                    Log.d(TAG, "Updated order status to: " + newStatus);
                } else {
                    Log.e(TAG, "Failed to update order: " + response.code());
                    Toast.makeText(AdminOrderDetailActivity.this, 
                            "Không thể cập nhật trạng thái", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Network error updating order", t);
                Toast.makeText(AdminOrderDetailActivity.this, 
                        "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status.toLowerCase()) {
            case "pending":
                return Color.parseColor("#FFA500"); // Cam
            case "confirmed":
                return Color.parseColor("#2196F3"); // Xanh dương
            case "shipping":
                return Color.parseColor("#FF9800"); // Cam đậm
            case "delivered":
                return Color.parseColor("#4CAF50"); // Xanh lá
            case "cancelled":
                return Color.parseColor("#F44336"); // Đỏ
            default:
                return Color.GRAY;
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
        if (updateCall != null && !updateCall.isCanceled()) {
            updateCall.cancel();
        }
    }
}
