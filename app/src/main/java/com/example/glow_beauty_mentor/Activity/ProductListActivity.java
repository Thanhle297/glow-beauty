package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Adapter.ProductAdapter;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductListActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_SECTION = "product_section";
    public static final String EXTRA_SEARCH_QUERY = "search_query";
    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_CATEGORY_NAME = "category_name";
    public static final String SECTION_FLASH_SALE = "flash_sale";
    public static final String SECTION_BEST_SELLER = "best_seller";
    public static final String SECTION_ALL_PRODUCTS = "all_products";
    public static final String SECTION_SEARCH = "search";
    public static final String SECTION_CATEGORY = "category";

    private static final String TAG = "ProductListActivity";
    private static final String POSTGREST_TRUE_FILTER = "eq.true";
    private static final String PRODUCT_ORDER_NEWEST = "created_at.desc";
    private static final String PRODUCT_ORDER_BEST_SELLER = "rating.desc,review_count.desc";

    private TextView txtTitle;
    private TextView txtState;
    private ProgressBar progressBar;
    private RecyclerView rvProducts;

    private final List<Product> products = new ArrayList<>();
    private ProductAdapter productAdapter;
    private SupabaseDbService dbService;
    private Call<List<Product>> productRequest;
    private String authHeader;
    private String section;
    private String searchQuery;
    private int categoryId;
    private String categoryName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        section = getIntent().getStringExtra(EXTRA_PRODUCT_SECTION);
        String queryExtra = getIntent().getStringExtra(EXTRA_SEARCH_QUERY);
        String categoryNameExtra = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);
        searchQuery = queryExtra == null ? "" : queryExtra.trim();
        categoryId = getIntent().getIntExtra(EXTRA_CATEGORY_ID, -1);
        categoryName = categoryNameExtra == null ? "" : categoryNameExtra.trim();
        boolean isInvalidSearch = SECTION_SEARCH.equals(section) && searchQuery.isEmpty();
        boolean isInvalidCategory = SECTION_CATEGORY.equals(section) && categoryId <= 0;
        if (!isSupportedSection(section) || isInvalidSearch || isInvalidCategory) {
            Log.e(TAG, "Thông tin danh sách sản phẩm không hợp lệ");
            finish();
            return;
        }

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        authHeader = "Bearer " + sessionManager.getAccessToken();
        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);

        initViews();
        setupContent();
        loadProducts();
    }

    private void initViews() {
        ImageButton btnBack = findViewById(R.id.btn_product_list_back);
        txtTitle = findViewById(R.id.txt_product_list_title);
        txtState = findViewById(R.id.txt_product_list_state);
        progressBar = findViewById(R.id.progress_product_list);
        rvProducts = findViewById(R.id.rv_product_list);

        btnBack.setOnClickListener(v -> finish());
        txtState.setOnClickListener(v -> loadProducts());
    }

    private void setupContent() {
        int titleRes;
        if (SECTION_SEARCH.equals(section)) {
            txtTitle.setText(getString(R.string.product_search_title, searchQuery));
        } else if (SECTION_CATEGORY.equals(section)) {
            String displayName = categoryName.isEmpty()
                ? getString(R.string.category_title)
                : categoryName;
            txtTitle.setText(getString(R.string.category_products_title, displayName));
        } else {
            if (SECTION_FLASH_SALE.equals(section)) {
                titleRes = R.string.product_list_flash_sale_title;
            } else if (SECTION_BEST_SELLER.equals(section)) {
                titleRes = R.string.product_list_best_seller_title;
            } else {
                titleRes = R.string.home_all_products_title;
            }
            txtTitle.setText(titleRes);
        }

        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        productAdapter = new ProductAdapter(this, products);
        rvProducts.setAdapter(productAdapter);
    }

    private void loadProducts() {
        showLoading();
        if (productRequest != null) {
            productRequest.cancel();
        }

        Call<List<Product>> request;
        if (SECTION_SEARCH.equals(section)) {
            request = dbService.searchProducts(
                authHeader,
                Constants.PRODUCT_SELECT_WITH_RELATIONS,
                POSTGREST_TRUE_FILTER,
                "ilike.*" + searchQuery + "*",
                PRODUCT_ORDER_NEWEST
            );
        } else {
            boolean isFlashSale = SECTION_FLASH_SALE.equals(section);
            boolean isBestSeller = SECTION_BEST_SELLER.equals(section);
            boolean isCategory = SECTION_CATEGORY.equals(section);
            String flashSaleFilter = isFlashSale ? POSTGREST_TRUE_FILTER : null;
            String bestSellerFilter = isBestSeller ? POSTGREST_TRUE_FILTER : null;
            String categoryFilter = isCategory ? "eq." + categoryId : null;
            String order = isBestSeller ? PRODUCT_ORDER_BEST_SELLER : PRODUCT_ORDER_NEWEST;

            request = dbService.getProducts(
                authHeader,
                Constants.PRODUCT_SELECT_WITH_RELATIONS,
                POSTGREST_TRUE_FILTER,
                flashSaleFilter,
                bestSellerFilter,
                categoryFilter,
                null,
                order,
                null
            );
        }

        productRequest = request;
        productRequest.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(@NonNull Call<List<Product>> call,
                                   @NonNull Response<List<Product>> response) {
                if (call.isCanceled()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    products.clear();
                    products.addAll(response.body());
                    productAdapter.notifyDataSetChanged();
                    showResult();
                } else {
                    showError();
                    Log.e(TAG, "Tải danh sách sản phẩm thất bại, HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Product>> call, @NonNull Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                showError();
                Log.e(TAG, "Không thể kết nối khi tải danh sách sản phẩm", t);
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        txtState.setVisibility(View.GONE);
        rvProducts.setVisibility(View.GONE);
    }

    private void showResult() {
        progressBar.setVisibility(View.GONE);
        if (products.isEmpty()) {
            int emptyMessageRes;
            if (SECTION_SEARCH.equals(section)) {
                txtState.setText(getString(R.string.product_search_empty, searchQuery));
            } else if (SECTION_CATEGORY.equals(section)) {
                String displayName = categoryName.isEmpty()
                    ? getString(R.string.category_title)
                    : categoryName;
                txtState.setText(getString(R.string.category_products_empty, displayName));
            } else {
                if (SECTION_FLASH_SALE.equals(section)) {
                    emptyMessageRes = R.string.product_list_flash_sale_empty;
                } else if (SECTION_BEST_SELLER.equals(section)) {
                    emptyMessageRes = R.string.product_list_best_seller_empty;
                } else {
                    emptyMessageRes = R.string.home_products_empty;
                }
                txtState.setText(emptyMessageRes);
            }
            txtState.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            txtState.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }
    }

    private void showError() {
        products.clear();
        productAdapter.notifyDataSetChanged();
        progressBar.setVisibility(View.GONE);
        rvProducts.setVisibility(View.GONE);
        txtState.setText(R.string.home_products_load_error);
        txtState.setVisibility(View.VISIBLE);
    }

    private boolean isSupportedSection(String value) {
        return SECTION_FLASH_SALE.equals(value)
            || SECTION_BEST_SELLER.equals(value)
            || SECTION_ALL_PRODUCTS.equals(value)
            || SECTION_SEARCH.equals(value)
            || SECTION_CATEGORY.equals(value);
    }

    @Override
    protected void onDestroy() {
        if (productRequest != null) {
            productRequest.cancel();
        }
        super.onDestroy();
    }
}
