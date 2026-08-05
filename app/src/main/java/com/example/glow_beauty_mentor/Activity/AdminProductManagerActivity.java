package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.AdminProductAdapter;
import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminProductManagerActivity extends AppCompatActivity implements AdminProductAdapter.OnProductActionListener {

    private ImageButton btnBack;
    private EditText edtSearchProduct;
    private RecyclerView rvAdminProducts;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAddProduct;

    private AdminProductAdapter adapter;
    private List<Product> fullProductList = new ArrayList<>();
    private SupabaseDbService dbService;
    private String token;

    private final Map<Integer, String> categoryMap = new HashMap<>();
    private final Map<Integer, String> brandMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_product_manager);

        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
        SessionManager sessionManager = new SessionManager(this);
        token = sessionManager.getAccessToken();
        if (token == null || token.isEmpty()) {
            token = Constants.API_KEY;
        }

        initViews();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategoriesAndBrands();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtSearchProduct = findViewById(R.id.edtSearchProduct);
        rvAdminProducts = findViewById(R.id.rvAdminProducts);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAddProduct = findViewById(R.id.fabAddProduct);
    }

    private void setupRecyclerView() {
        rvAdminProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this, new ArrayList<>(), this);
        rvAdminProducts.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        fabAddProduct.setOnClickListener(v -> {
            Intent intent = new Intent(AdminProductManagerActivity.this, AdminAddEditProductActivity.class);
            startActivity(intent);
        });

        edtSearchProduct.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadCategoriesAndBrands() {
        String authHeader = "Bearer " + token;

        // Fetch categories first
        dbService.getCategories(authHeader, "*", "id.asc").enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryMap.clear();
                    for (Category cat : response.body()) {
                        categoryMap.put(cat.getId(), cat.getName());
                    }
                }
                loadBrands();
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                loadBrands();
            }
        });
    }

    private void loadBrands() {
        String authHeader = "Bearer " + token;

        dbService.getBrands(authHeader, "*", "id.asc").enqueue(new Callback<List<Brand>>() {
            @Override
            public void onResponse(Call<List<Brand>> call, Response<List<Brand>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    brandMap.clear();
                    for (Brand b : response.body()) {
                        brandMap.put(b.getId(), b.getName());
                    }
                }
                adapter.setCategoryAndBrandMaps(categoryMap, brandMap);
                loadProducts();
            }

            @Override
            public void onFailure(Call<List<Brand>> call, Throwable t) {
                adapter.setCategoryAndBrandMaps(categoryMap, brandMap);
                loadProducts();
            }
        });
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        String authHeader = "Bearer " + token;
        dbService.getProducts(authHeader, "*", "id.desc").enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    fullProductList = response.body();
                    filterProducts(edtSearchProduct.getText().toString());
                } else {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(AdminProductManagerActivity.this, "Không thể tải danh sách sản phẩm", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(AdminProductManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.updateData(fullProductList);
            layoutEmpty.setVisibility(fullProductList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        String lowerQuery = query.trim().toLowerCase();
        List<Product> filteredList = new ArrayList<>();

        for (Product product : fullProductList) {
            boolean nameMatch = product.getName() != null && product.getName().toLowerCase().contains(lowerQuery);
            boolean brandMatch = product.getBrand() != null && product.getBrand().toLowerCase().contains(lowerQuery);
            boolean categoryMatch = product.getCategory() != null && product.getCategory().toLowerCase().contains(lowerQuery);

            if (nameMatch || brandMatch || categoryMatch) {
                filteredList.add(product);
            }
        }

        adapter.updateData(filteredList);
        layoutEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEditProduct(Product product) {
        Intent intent = new Intent(this, AdminAddEditProductActivity.class);
        intent.putExtra("product", product);
        startActivity(intent);
    }

    @Override
    public void onDeleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa sản phẩm \"" + product.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteProductFromDb(product))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteProductFromDb(Product product) {
        progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + token;
        String idFilter = "eq." + product.getId();

        dbService.deleteProduct(authHeader, idFilter).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminProductManagerActivity.this, "Đã xóa sản phẩm thành công", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(AdminProductManagerActivity.this, "Lỗi xóa sản phẩm (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminProductManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
