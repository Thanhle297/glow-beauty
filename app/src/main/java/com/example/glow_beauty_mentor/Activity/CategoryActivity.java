package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.CategoryAdapter;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_SLUG = "category_slug";

    private static final String TAG = "CategoryActivity";
    private static final String STATE_REQUESTED_CATEGORY_SLUG = "requested_category_slug";
    private static final String POSTGREST_TRUE_FILTER = "eq.true";
    private static final String CATEGORY_SELECT_FIELDS =
        "id,name,slug,icon_url,description,display_order,is_active";
    private static final String CATEGORY_ORDER = "display_order.asc,name.asc";

    private final List<Category> categories = new ArrayList<>();

    private RecyclerView rvCategories;
    private ProgressBar progressCategories;
    private TextView txtCategoryState;
    private CategoryAdapter categoryAdapter;
    private SupabaseDbService dbService;
    private String authHeader;
    private String requestedCategorySlug;
    private Call<List<Category>> categoryRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        if (savedInstanceState != null) {
            requestedCategorySlug = savedInstanceState.getString(STATE_REQUESTED_CATEGORY_SLUG);
        } else {
            requestedCategorySlug = getIntent().getStringExtra(EXTRA_CATEGORY_SLUG);
            getIntent().removeExtra(EXTRA_CATEGORY_SLUG);
        }
        authHeader = "Bearer " + sessionManager.getAccessToken();
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        initViews();
        loadCategories();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btn_category_back);
        rvCategories = findViewById(R.id.rv_category_list);
        progressCategories = findViewById(R.id.progress_category_list);
        txtCategoryState = findViewById(R.id.txt_category_state);

        rvCategories.setLayoutManager(new GridLayoutManager(this, 2));
        categoryAdapter = new CategoryAdapter(this, categories, this::openCategoryProducts);
        rvCategories.setAdapter(categoryAdapter);

        btnBack.setOnClickListener(v -> finish());
        txtCategoryState.setOnClickListener(v -> loadCategories());
    }

    private void loadCategories() {
        showLoading();
        if (categoryRequest != null) {
            categoryRequest.cancel();
        }

        categoryRequest = dbService.getActiveCategories(
            authHeader,
            CATEGORY_SELECT_FIELDS,
            POSTGREST_TRUE_FILTER,
            CATEGORY_ORDER
        );
        categoryRequest.enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(@NonNull Call<List<Category>> call,
                                   @NonNull Response<List<Category>> response) {
                if (call.isCanceled()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    categories.clear();
                    for (Category category : response.body()) {
                        if (category != null
                            && category.getId() != null
                            && Boolean.TRUE.equals(category.isActive())) {
                            categories.add(category);
                        }
                    }
                    categoryAdapter.notifyDataSetChanged();
                    showResult();
                    openRequestedCategoryIfAvailable();
                } else {
                    showError();
                    Log.e(TAG, "Tải danh mục thất bại, HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Category>> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                showError();
                Log.e(TAG, "Không thể kết nối khi tải danh mục", t);
            }
        });
    }

    private void openRequestedCategoryIfAvailable() {
        if (TextUtils.isEmpty(requestedCategorySlug)) {
            return;
        }

        String targetSlug = requestedCategorySlug.trim();
        requestedCategorySlug = null;
        for (Category category : categories) {
            if (category.getSlug() != null && category.getSlug().equalsIgnoreCase(targetSlug)) {
                openCategoryProducts(category);
                return;
            }
        }
    }

    private void openCategoryProducts(Category category) {
        if (category.getId() == null) {
            Log.e(TAG, "Không thể mở danh mục chưa có ID");
            return;
        }

        Intent intent = new Intent(this, ProductListActivity.class);
        intent.putExtra(ProductListActivity.EXTRA_PRODUCT_SECTION, ProductListActivity.SECTION_CATEGORY);
        intent.putExtra(ProductListActivity.EXTRA_CATEGORY_ID, category.getId());
        intent.putExtra(ProductListActivity.EXTRA_CATEGORY_NAME, category.getName());
        startActivity(intent);
    }

    private void showLoading() {
        progressCategories.setVisibility(View.VISIBLE);
        txtCategoryState.setVisibility(View.GONE);
        rvCategories.setVisibility(View.GONE);
    }

    private void showResult() {
        progressCategories.setVisibility(View.GONE);
        if (categories.isEmpty()) {
            txtCategoryState.setText(R.string.category_empty);
            txtCategoryState.setVisibility(View.VISIBLE);
            rvCategories.setVisibility(View.GONE);
        } else {
            txtCategoryState.setVisibility(View.GONE);
            rvCategories.setVisibility(View.VISIBLE);
        }
    }

    private void showError() {
        categories.clear();
        categoryAdapter.notifyDataSetChanged();
        progressCategories.setVisibility(View.GONE);
        rvCategories.setVisibility(View.GONE);
        txtCategoryState.setText(R.string.category_load_error);
        txtCategoryState.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_REQUESTED_CATEGORY_SLUG, requestedCategorySlug);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (categoryRequest != null) {
            categoryRequest.cancel();
        }
        super.onDestroy();
    }
}
