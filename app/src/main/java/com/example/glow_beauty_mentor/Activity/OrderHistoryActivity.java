package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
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

import com.example.glow_beauty_mentor.Adapter.OrderAdapter;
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
 * Activity hiển thị lịch sử đơn hàng của người dùng
 */
public class OrderHistoryActivity extends AppCompatActivity {

    private static final String TAG = "OrderHistoryActivity";

    // UI Components
    private ImageView btnBack;
    private RecyclerView rvOrders;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextView txtError;

    // Data
    private SessionManager sessionManager;
    private SupabaseDbService dbService;
    private String authHeader;
    private String userId;

    private OrderAdapter adapter;
    private List<Order> orders;

    // Request tracking
    private Call<List<Order>> ordersCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        // Kiểm tra session
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, R.string.common_login_required, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = sessionManager.getUserId();
        String accessToken = sessionManager.getAccessToken();
        authHeader = "Bearer " + accessToken;
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        // Khởi tạo UI
        initViews();
        setupRecyclerView();

        // Load lịch sử đơn hàng
        loadOrders();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvOrders = findViewById(R.id.rvOrders);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        txtError = findViewById(R.id.txtError);

        btnBack.setOnClickListener(v -> finish());
        txtError.setOnClickListener(v -> loadOrders());
    }

    private void setupRecyclerView() {
        orders = new ArrayList<>();
        adapter = new OrderAdapter(this, orders);

        adapter.setOnOrderClickListener(order -> {
            // Mở chi tiết đơn hàng
            Intent intent = new Intent(OrderHistoryActivity.this, OrderDetailActivity.class);
            intent.putExtra("order_id", order.getId());
            startActivity(intent);
        });

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);
    }

    private void loadOrders() {
        // Hủy request cũ
        if (ordersCall != null && !ordersCall.isCanceled()) {
            ordersCall.cancel();
        }

        showLoading();

        // Build query
        String select = "id,order_code,user_id,status,payment_status,payment_method," +
                "subtotal,shipping_fee,total_amount,created_at,updated_at";
        String userIdFilter = "eq." + userId;
        String order = "created_at.desc"; // Mới nhất trước

        ordersCall = dbService.getOrders(authHeader, select, userIdFilter, order);
        ordersCall.enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    orders.clear();
                    orders.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    showResult();

                    Log.d(TAG, "Loaded " + orders.size() + " orders");
                } else {
                    Log.e(TAG, "Failed to load orders: " + response.code());
                    showError();
                }
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                if (call.isCanceled()) return;

                Log.e(TAG, "Network error loading orders", t);
                showError();
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        rvOrders.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
    }

    private void showResult() {
        progressBar.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);

        if (orders.isEmpty()) {
            showEmpty();
        } else {
            rvOrders.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        rvOrders.setVisibility(View.GONE);
        txtError.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        rvOrders.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        txtError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ordersCall != null && !ordersCall.isCanceled()) {
            ordersCall.cancel();
        }
    }
}
