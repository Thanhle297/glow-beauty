package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.AdminOrderAdapter;
import com.example.glow_beauty_mentor.Models.Order;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity quản lý đơn hàng cho admin
 */
public class AdminOrderActivity extends AppCompatActivity {

    private static final String TAG = "AdminOrderActivity";

    // UI Components
    private ImageButton btnBack;
    private Button btnFilterAll, btnFilterPending, btnFilterConfirmed;
    private Button btnFilterShipping, btnFilterDelivered, btnFilterCancelled;
    private RecyclerView rvOrders;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;

    private AdminOrderAdapter adapter;
    private List<Order> allOrders;
    private List<Order> filteredOrders;
    private String currentFilter = "all"; // all, pending, confirmed, shipping, delivered, cancelled

    // Request tracking
    private Call<List<Order>> ordersCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order);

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

        // Khởi tạo UI
        initViews();
        setupRecyclerView();
        setupFilterButtons();

        // Load tất cả đơn hàng
        loadAllOrders();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterPending = findViewById(R.id.btnFilterPending);
        btnFilterConfirmed = findViewById(R.id.btnFilterConfirmed);
        btnFilterShipping = findViewById(R.id.btnFilterShipping);
        btnFilterDelivered = findViewById(R.id.btnFilterDelivered);
        btnFilterCancelled = findViewById(R.id.btnFilterCancelled);
        rvOrders = findViewById(R.id.rvOrders);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        allOrders = new ArrayList<>();
        filteredOrders = new ArrayList<>();
        adapter = new AdminOrderAdapter(this, filteredOrders);

        adapter.setOnOrderClickListener(order -> {
            // Mở chi tiết đơn hàng admin
            Intent intent = new Intent(AdminOrderActivity.this, AdminOrderDetailActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        });

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void setupFilterButtons() {
        btnFilterAll.setOnClickListener(v -> applyFilter("all"));
        btnFilterPending.setOnClickListener(v -> applyFilter("pending"));
        btnFilterConfirmed.setOnClickListener(v -> applyFilter("confirmed"));
        btnFilterShipping.setOnClickListener(v -> applyFilter("shipping"));
        btnFilterDelivered.setOnClickListener(v -> applyFilter("delivered"));
        btnFilterCancelled.setOnClickListener(v -> applyFilter("cancelled"));
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        updateFilterButtonStyles();

        filteredOrders.clear();

        if ("all".equals(filter)) {
            filteredOrders.addAll(allOrders);
        } else {
            for (Order order : allOrders) {
                if (filter.equals(order.getStatus())) {
                    filteredOrders.add(order);
                }
            }
        }

        adapter.notifyDataSetChanged();
        showResult();

        Log.d(TAG, "Filter applied: " + filter + ", showing " + filteredOrders.size() + " orders");
    }

    private void updateFilterButtonStyles() {
        // Reset tất cả về màu mặc định
        int defaultColor = getColor(R.color.text_secondary);
        int activeColor = getColor(R.color.primary_pink);

        btnFilterAll.setTextColor(defaultColor);
        btnFilterPending.setTextColor(defaultColor);
        btnFilterConfirmed.setTextColor(defaultColor);
        btnFilterShipping.setTextColor(defaultColor);
        btnFilterDelivered.setTextColor(defaultColor);
        btnFilterCancelled.setTextColor(defaultColor);

        // Đổi màu button đang active
        switch (currentFilter) {
            case "all":
                btnFilterAll.setTextColor(activeColor);
                break;
            case "pending":
                btnFilterPending.setTextColor(activeColor);
                break;
            case "confirmed":
                btnFilterConfirmed.setTextColor(activeColor);
                break;
            case "shipping":
                btnFilterShipping.setTextColor(activeColor);
                break;
            case "delivered":
                btnFilterDelivered.setTextColor(activeColor);
                break;
            case "cancelled":
                btnFilterCancelled.setTextColor(activeColor);
                break;
        }
    }

    private void loadAllOrders() {
        // Hủy request cũ
        if (ordersCall != null && !ordersCall.isCanceled()) {
            ordersCall.cancel();
        }

        showLoading();

        // Build query - lấy tất cả orders, không filter theo user_id
        String select = "id,order_code,user_id,recipient_name,recipient_phone,status," +
                "payment_status,payment_method,subtotal,shipping_fee,total_amount,created_at,updated_at";
        String order = "created_at.desc"; // Mới nhất trước

        ordersCall = dbService.getAllOrders(authHeader, select, order);
        ordersCall.enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    allOrders.clear();
                    allOrders.addAll(response.body());

                    // Apply filter hiện tại
                    applyFilter(currentFilter);

                    Log.d(TAG, "Loaded " + allOrders.size() + " orders");
                } else {
                    Log.e(TAG, "Failed to load orders: " + response.code());
                    Toast.makeText(AdminOrderActivity.this, 
                            "Không thể tải danh sách đơn hàng", Toast.LENGTH_SHORT).show();
                    showEmpty();
                }
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                if (call.isCanceled()) return;

                Log.e(TAG, "Network error loading orders", t);
                Toast.makeText(AdminOrderActivity.this, 
                        "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show();
                showEmpty();
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvOrders.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void showResult() {
        progressBar.setVisibility(View.GONE);

        if (filteredOrders.isEmpty()) {
            showEmpty();
        } else {
            rvOrders.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        rvOrders.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload orders khi quay lại (sau khi update status ở detail)
        loadAllOrders();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ordersCall != null && !ordersCall.isCanceled()) {
            ordersCall.cancel();
        }
    }
}
