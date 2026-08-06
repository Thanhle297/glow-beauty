package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private MaterialCardView cardCategoryManager, cardBrandManager, cardProductManager, cardOrderManager;
    private TextView txtTotalProducts, txtTotalCategories, txtTotalBrands;

    private SupabaseDbService dbService;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
        SessionManager sessionManager = new SessionManager(this);
        token = sessionManager.getAccessToken();
        if (token == null || token.isEmpty()) {
            token = Constants.API_KEY;
        }

        initViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        cardCategoryManager = findViewById(R.id.cardCategoryManager);
        cardBrandManager = findViewById(R.id.cardBrandManager);
        cardProductManager = findViewById(R.id.cardProductManager);
        cardOrderManager = findViewById(R.id.cardOrderManager);
        txtTotalProducts = findViewById(R.id.txtTotalProducts);
        txtTotalCategories = findViewById(R.id.txtTotalCategories);
        txtTotalBrands = findViewById(R.id.txtTotalBrands);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        cardProductManager.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminProductManagerActivity.class);
            startActivity(intent);
        });

        cardCategoryManager.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminCategoryManagerActivity.class);
            startActivity(intent);
        });

        cardBrandManager.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminBrandManagerActivity.class);
            startActivity(intent);
        });

        cardOrderManager.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AdminOrderActivity.class);
            startActivity(intent);
        });
    }

    private void loadStatistics() {
        String authHeader = "Bearer " + token;

        // Fetch products count
        dbService.getProducts(authHeader, "id", "id.asc").enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    txtTotalProducts.setText(String.valueOf(response.body().size()));
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                txtTotalProducts.setText("0");
            }
        });

        // Fetch categories count
        dbService.getCategories(authHeader, "id", "id.asc").enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    txtTotalCategories.setText(String.valueOf(response.body().size()));
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                txtTotalCategories.setText("0");
            }
        });

        // Fetch brands count
        dbService.getBrands(authHeader, "id", "id.asc").enqueue(new Callback<List<Brand>>() {
            @Override
            public void onResponse(Call<List<Brand>> call, Response<List<Brand>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    txtTotalBrands.setText(String.valueOf(response.body().size()));
                }
            }

            @Override
            public void onFailure(Call<List<Brand>> call, Throwable t) {
                txtTotalBrands.setText("0");
            }
        });
    }
}
