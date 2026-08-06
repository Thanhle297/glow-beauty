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
import com.google.android.material.textfield.TextInputLayout;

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

        String lowerQuery = query.trim().toLowerCase(Locale.ROOT);
        List<Category> filteredList = new ArrayList<>();

        for (Category category : fullCategoryList) {
            boolean nameMatch = category.getName() != null && category.getName().toLowerCase(Locale.ROOT).contains(lowerQuery);
            boolean slugMatch = category.getSlug() != null && category.getSlug().toLowerCase(Locale.ROOT).contains(lowerQuery);

            if (nameMatch || slugMatch) {
                filteredList.add(category);
            }
        }

        adapter.updateData(filteredList);
        layoutEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddEditCategoryDialog(Category categoryToEdit) {
        boolean isEdit = categoryToEdit != null;
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_entity, null);

        TextInputLayout layoutName = dialogView.findViewById(R.id.layoutEntityName);
        TextInputLayout layoutExtra = dialogView.findViewById(R.id.layoutEntityExtra);
        TextInputEditText edtName = dialogView.findViewById(R.id.edtEntityName);
        TextInputEditText edtSlug = dialogView.findViewById(R.id.edtEntitySlug);
        TextInputEditText edtOrder = dialogView.findViewById(R.id.edtEntityExtra);

        layoutName.setHint(getString(R.string.admin_category_name_label));
        layoutExtra.setHint(getString(R.string.admin_category_order));
        edtOrder.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        if (isEdit) {
            edtName.setText(categoryToEdit.getName());
            edtSlug.setText(categoryToEdit.getSlug());
            edtOrder.setText(String.valueOf(categoryToEdit.getDisplayOrder()));
        } else {
            final String[] lastGeneratedSlug = {""};
            edtName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String currentSlug = String.valueOf(edtSlug.getText());
                    if (TextUtils.isEmpty(currentSlug) || currentSlug.equals(lastGeneratedSlug[0])) {
                        String generatedSlug = generateSlug(s.toString());
                        lastGeneratedSlug[0] = generatedSlug;
                        edtSlug.setText(generatedSlug);
                        edtSlug.setSelection(generatedSlug.length());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? R.string.admin_edit_category_title : R.string.admin_add_category_title)
                .setView(dialogView)
                .setNegativeButton(R.string.admin_cancel, null)
                .setPositiveButton(isEdit ? R.string.admin_update : R.string.admin_add, null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            layoutName.setError(null);
            layoutExtra.setError(null);

            String name = String.valueOf(edtName.getText()).trim();
            String slug = String.valueOf(edtSlug.getText()).trim();
            String orderStr = String.valueOf(edtOrder.getText()).trim();

            if (TextUtils.isEmpty(name)) {
                layoutName.setError(getString(R.string.admin_category_name_required));
                return;
            }
            if (TextUtils.isEmpty(slug)) {
                slug = generateSlug(name);
            }

            int order;
            try {
                order = TextUtils.isEmpty(orderStr) ? 0 : Integer.parseInt(orderStr);
            } catch (NumberFormatException e) {
                layoutExtra.setError(getString(R.string.admin_category_order_invalid));
                return;
            }

            Category category = isEdit ? categoryToEdit : new Category();
            category.setName(name);
            category.setSlug(slug);
            category.setDisplayOrder(order);
            if (!isEdit) {
                category.setActive(true);
            }

            dialog.dismiss();
            saveCategoryToDb(category, isEdit);
        }));
        dialog.show();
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
