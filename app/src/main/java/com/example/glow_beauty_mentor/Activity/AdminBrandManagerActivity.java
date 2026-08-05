package com.example.glow_beauty_mentor.Activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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

import com.example.glow_beauty_mentor.Adapter.AdminBrandAdapter;
import com.example.glow_beauty_mentor.Models.Brand;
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

public class AdminBrandManagerActivity extends AppCompatActivity implements AdminBrandAdapter.OnBrandActionListener {

    private ImageButton btnBack;
    private EditText edtSearchBrand;
    private RecyclerView rvAdminBrands;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAddBrand;

    private AdminBrandAdapter adapter;
    private List<Brand> fullBrandList = new ArrayList<>();
    private SupabaseDbService dbService;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_brand_manager);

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
        loadBrands();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        edtSearchBrand = findViewById(R.id.edtSearchBrand);
        rvAdminBrands = findViewById(R.id.rvAdminBrands);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAddBrand = findViewById(R.id.fabAddBrand);
    }

    private void setupRecyclerView() {
        rvAdminBrands.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminBrandAdapter(this, new ArrayList<>(), this);
        rvAdminBrands.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        fabAddBrand.setOnClickListener(v -> showAddEditBrandDialog(null));

        edtSearchBrand.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBrands(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadBrands() {
        progressBar.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        String authHeader = "Bearer " + token;
        dbService.getBrands(authHeader, "*", "id.asc").enqueue(new Callback<List<Brand>>() {
            @Override
            public void onResponse(Call<List<Brand>> call, Response<List<Brand>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    fullBrandList = response.body();
                    filterBrands(edtSearchBrand.getText().toString());
                } else {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(AdminBrandManagerActivity.this, "Không thể tải danh sách thương hiệu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Brand>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(AdminBrandManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterBrands(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.updateData(fullBrandList);
            layoutEmpty.setVisibility(fullBrandList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        String lowerQuery = query.trim().toLowerCase();
        List<Brand> filteredList = new ArrayList<>();

        for (Brand brand : fullBrandList) {
            boolean nameMatch = brand.getName() != null && brand.getName().toLowerCase().contains(lowerQuery);
            boolean countryMatch = brand.getCountry() != null && brand.getCountry().toLowerCase().contains(lowerQuery);

            if (nameMatch || countryMatch) {
                filteredList.add(brand);
            }
        }

        adapter.updateData(filteredList);
        layoutEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAddEditBrandDialog(Brand brandToEdit) {
        boolean isEdit = brandToEdit != null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Cập Nhật Thương Hiệu" : "Thêm Thương Hiệu Mới");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final TextInputEditText edtName = new TextInputEditText(this);
        edtName.setHint("Tên thương hiệu *");
        layout.addView(edtName);

        final TextInputEditText edtSlug = new TextInputEditText(this);
        edtSlug.setHint("Slug (URL) *");
        layout.addView(edtSlug);

        final TextInputEditText edtCountry = new TextInputEditText(this);
        edtCountry.setHint("Xuất xứ (Ví dụ: Pháp, Hàn Quốc)");
        layout.addView(edtCountry);

        if (isEdit) {
            edtName.setText(brandToEdit.getName());
            edtSlug.setText(brandToEdit.getSlug());
            edtCountry.setText(brandToEdit.getCountry());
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
            String country = edtCountry.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Tên thương hiệu không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(slug)) {
                slug = generateSlug(name);
            }

            Brand brand = isEdit ? brandToEdit : new Brand();
            brand.setName(name);
            brand.setSlug(slug);
            brand.setCountry(country);
            brand.setActive(true);

            saveBrandToDb(brand, isEdit);
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void saveBrandToDb(Brand brand, boolean isEdit) {
        progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + token;

        if (isEdit) {
            String idFilter = "eq." + brand.getId();
            dbService.updateBrand(authHeader, idFilter, brand).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminBrandManagerActivity.this, "Đã cập nhật thương hiệu thành công", Toast.LENGTH_SHORT).show();
                        loadBrands();
                    } else {
                        Toast.makeText(AdminBrandManagerActivity.this, "Lỗi cập nhật thương hiệu (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AdminBrandManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            dbService.createBrand(authHeader, brand).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminBrandManagerActivity.this, "Thêm mới thương hiệu thành công", Toast.LENGTH_SHORT).show();
                        loadBrands();
                    } else {
                        Toast.makeText(AdminBrandManagerActivity.this, "Lỗi thêm thương hiệu (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AdminBrandManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onEditBrand(Brand brand) {
        showAddEditBrandDialog(brand);
    }

    @Override
    public void onDeleteBrand(Brand brand) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa thương hiệu \"" + brand.getName() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> deleteBrandFromDb(brand))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteBrandFromDb(Brand brand) {
        progressBar.setVisibility(View.VISIBLE);
        String authHeader = "Bearer " + token;
        String idFilter = "eq." + brand.getId();

        dbService.deleteBrand(authHeader, idFilter).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(AdminBrandManagerActivity.this, "Đã xóa thương hiệu thành công", Toast.LENGTH_SHORT).show();
                    loadBrands();
                } else {
                    Toast.makeText(AdminBrandManagerActivity.this, "Lỗi xóa thương hiệu (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminBrandManagerActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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
