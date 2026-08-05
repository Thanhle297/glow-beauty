package com.example.glow_beauty_mentor.Activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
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

import com.example.glow_beauty_mentor.Adapter.AdminCategoryAdapter;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminCategoryManagerActivity extends AppCompatActivity implements AdminCategoryAdapter.OnCategoryActionListener {

    private ImageButton btnBack;
    private EditText edtSearchCategory;
    private RecyclerView rvAdminCategories;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAddCategory;

    private AdminCategoryAdapter adapter;
    private List<Category> fullCategoryList = new ArrayList<>();
    private SupabaseDbService dbService;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_category_manager);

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
        loadCategories();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtSearchCategory = findViewById(R.id.edtSearchCategory);
        rvAdminCategories = findViewById(R.id.rvAdminCategories);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAddCategory = findViewById(R.id.fabAddCategory);
    }

    private void setupRecyclerView() {
        rvAdminCategories.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminCategoryAdapter(this, new ArrayList<>(), this);
        rvAdminCategories.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        fabAddCategory.setOnClickListener(v -> showAddEditCategoryDialog(null));

        edtSearchCategory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCategories(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadCategories() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        String authHeader = "Bearer " + token;
        dbService.getCategories(authHeader, "*", "id.asc").enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    fullCategoryList = response.body();
                    filterCategories(edtSearchCategory.getText().toString());
                } else {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(AdminCategoryManagerActivity.this, "Không thể tải danh mục", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterCategories(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.updateData(fullCategoryList);
            layoutEmpty.setVisibility(fullCategoryList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        String lowerQuery = query.trim().toLowerCase();
        List<Category> filteredList = new ArrayList<>();

        for (Category category : fullCategoryList) {
            boolean nameMatch = category.getName() != null && category.getName().toLowerCase().contains(lowerQuery);
            boolean slugMatch = category.getSlug() != null && category.getSlug().toLowerCase().contains(lowerQuery);

            if (nameMatch || slugMatch) {
                filteredList.add(category);
            }
        }

        adapter.updateData(filteredList);
        layoutEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddEditCategoryDialog(Category categoryToEdit) {
        boolean isEdit = categoryToEdit != null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Cập Nhật Danh Mục" : "Thêm Danh Mục Mới");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final TextInputEditText edtName = new TextInputEditText(this);
        edtName.setHint("Tên danh mục *");
        layout.addView(edtName);

        final TextInputEditText edtSlug = new TextInputEditText(this);
        edtSlug.setHint("Slug (URL) *");
        layout.addView(edtSlug);

        final TextInputEditText edtOrder = new TextInputEditText(this);
        edtOrder.setHint("Thứ tự hiển thị (Ví dụ: 1)");
        edtOrder.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtOrder);

        if (isEdit) {
            edtName.setText(categoryToEdit.getName());
            edtSlug.setText(categoryToEdit.getSlug());
            edtOrder.setText(String.valueOf(categoryToEdit.getDisplayOrder()));
        } else {
            edtName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    edtSlug.setText(generateSlug(s.toString()));
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        builder.setView(layout);

        builder.setPositiveButton(isEdit ? "Cập nhật" : "Thêm", (dialog, which) -> {
            String name = edtName.getText().toString().trim();
            String slug = edtSlug.getText().toString().trim();
            String orderStr = edtOrder.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Tên danh mục không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(slug)) {
                slug = generateSlug(name);
            }
            int order = TextUtils.isEmpty(orderStr) ? 0 : Integer.parseInt(orderStr);

            Category category = isEdit ? categoryToEdit : new Category();
            category.setName(name);
            category.setSlug(slug);
            category.setDisplayOrder(order);
            category.setActive(true);

            saveCategoryToDb(category, isEdit);
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void saveCategoryToDb(Category category, boolean isEdit) {
        progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + token;

        if (isEdit) {
            String idFilter = "eq." + category.getId();
            dbService.updateCategory(authHeader, idFilter, category).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminCategoryManagerActivity.this, "Đã cập nhật danh mục thành công", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi cập nhật danh mục (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            dbService.createCategory(authHeader, category).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminCategoryManagerActivity.this, "Thêm mới danh mục thành công", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi thêm danh mục (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onEditCategory(Category category) {
        showAddEditCategoryDialog(category);
    }

    @Override
    public void onDeleteCategory(Category category) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa danh mục \"" + category.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteCategoryFromDb(category))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteCategoryFromDb(Category category) {
        progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + token;
        String idFilter = "eq." + category.getId();

        dbService.deleteCategory(authHeader, idFilter).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminCategoryManagerActivity.this, "Đã xóa danh mục thành công", Toast.LENGTH_SHORT).show();
                    loadCategories();
                } else {
                    Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi xóa danh mục (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminCategoryManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String generateSlug(String input) {
        if (input == null || input.isEmpty()) return "";
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String noAccent = pattern.matcher(normalized).replaceAll("").replace('đ', 'd').replace('Đ', 'd');
        return noAccent.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
