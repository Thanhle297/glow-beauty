package com.example.glow_beauty_mentor.Activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.request.ProductRequest;
import com.example.glow_beauty_mentor.Models.response.UploadResponse;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;
import com.example.glow_beauty_mentor.Utils.SessionManager;
import com.example.glow_beauty_mentor.api.RetrofitClient;
import com.example.glow_beauty_mentor.api.SupabaseDbService;
import com.example.glow_beauty_mentor.api.SupabaseStorageService;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminAddEditProductActivity extends AppCompatActivity {

    private static final String TAG = "AdminAddEditProduct";

    private ImageButton btnBack;
    private TextView txtFormTitle;
    private ShapeableImageView imgProductPreview;
    private Button btnSelectImage, btnCancel, btnSaveProduct;

    private TextInputEditText edtProductName, edtProductSlug, edtProductPrice, edtProductOriginalPrice;
    private TextInputEditText edtProductStock, edtProductVolume;
    private TextInputEditText edtProductDescription, edtProductIngredients, edtProductHowToUse;

    private Spinner spinnerCategory, spinnerBrand, spinnerSkinType;
    private MaterialCheckBox cbIsActive, cbIsBestSeller;

    private SupabaseDbService dbService;
    private SupabaseStorageService storageService;
    private String token;

    private Product currentProduct = null;
    private boolean isEditMode = false;
    private String uploadedThumbnailUrl = "";

    private List<Category> categoryList = new ArrayList<>();
    private List<Brand> brandList = new ArrayList<>();
    private final List<String> skinTypeList = new ArrayList<>();

    private ActivityResultLauncher<String> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_product);

        dbService = RetrofitClient.getClient().create(SupabaseDbService.class);
        storageService = RetrofitClient.getClient().create(SupabaseStorageService.class);

        SessionManager sessionManager = new SessionManager(this);
        token = sessionManager.getAccessToken();
        if (token == null || token.isEmpty()) {
            token = Constants.API_KEY;
        }

        if (getIntent().hasExtra("product")) {
            currentProduct = (Product) getIntent().getSerializableExtra("product");
            isEditMode = currentProduct != null;
        }

        initViews();
        setupImagePicker();
        setupSkinTypeSpinner();
        setupListeners();
        loadCategoriesAndBrands();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        txtFormTitle = findViewById(R.id.txtFormTitle);
        imgProductPreview = findViewById(R.id.imgProductPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnCancel = findViewById(R.id.btnCancel);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);

        edtProductName = findViewById(R.id.edtProductName);
        edtProductSlug = findViewById(R.id.edtProductSlug);
        edtProductPrice = findViewById(R.id.edtProductPrice);
        edtProductOriginalPrice = findViewById(R.id.edtProductOriginalPrice);
        edtProductStock = findViewById(R.id.edtProductStock);
        edtProductVolume = findViewById(R.id.edtProductVolume);
        edtProductDescription = findViewById(R.id.edtProductDescription);
        edtProductIngredients = findViewById(R.id.edtProductIngredients);
        edtProductHowToUse = findViewById(R.id.edtProductHowToUse);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerBrand = findViewById(R.id.spinnerBrand);
        spinnerSkinType = findViewById(R.id.spinnerSkinType);

        cbIsActive = findViewById(R.id.cbIsActive);
        cbIsBestSeller = findViewById(R.id.cbIsBestSeller);

        txtFormTitle.setText(isEditMode
                ? R.string.admin_product_form_edit
                : R.string.admin_product_form_new);
    }

    private void setupSkinTypeSpinner() {
        skinTypeList.clear();
        skinTypeList.add("Mọi loại da");
        skinTypeList.add("Da dầu");
        skinTypeList.add("Da khô");
        skinTypeList.add("Da hỗn hợp");
        skinTypeList.add("Da nhạy cảm");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, skinTypeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSkinType.setAdapter(adapter);
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        uploadProductImageToSupabase(uri);
                    }
                }
        );
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        btnSaveProduct.setOnClickListener(v -> saveProductData());

        edtProductName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isEditMode) {
                    edtProductSlug.setText(generateSlug(s.toString()));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadCategoriesAndBrands() {
        String authHeader = "Bearer " + token;

        dbService.getCategories(authHeader, "*", "id.asc").enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    categoryList = response.body();
                    ArrayAdapter<Category> categoryAdapter = new ArrayAdapter<>(AdminAddEditProductActivity.this,
                            android.R.layout.simple_spinner_item, categoryList);
                    categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerCategory.setAdapter(categoryAdapter);
                }
                loadBrandsForSpinner();
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                loadBrandsForSpinner();
            }
        });
    }

    private void loadBrandsForSpinner() {
        String authHeader = "Bearer " + token;

        dbService.getBrands(authHeader, "*", "id.asc").enqueue(new Callback<List<Brand>>() {
            @Override
            public void onResponse(Call<List<Brand>> call, Response<List<Brand>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    brandList = response.body();
                    ArrayAdapter<Brand> brandAdapter = new ArrayAdapter<>(AdminAddEditProductActivity.this,
                            android.R.layout.simple_spinner_item, brandList);
                    brandAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerBrand.setAdapter(brandAdapter);
                }
                populateProductDataIfEditing();
            }

            @Override
            public void onFailure(Call<List<Brand>> call, Throwable t) {
                populateProductDataIfEditing();
            }
        });
    }

    private void populateProductDataIfEditing() {
        if (!isEditMode || currentProduct == null) return;

        edtProductName.setText(currentProduct.getName());
        edtProductSlug.setText(currentProduct.getSlug());
        edtProductPrice.setText(String.valueOf((long) currentProduct.getPrice()));
        if (currentProduct.getOriginalPrice() > 0) {
            edtProductOriginalPrice.setText(String.valueOf((long) currentProduct.getOriginalPrice()));
        }
        edtProductStock.setText(String.valueOf(currentProduct.getStockQuantity()));
        edtProductVolume.setText(currentProduct.getVolume());
        edtProductDescription.setText(currentProduct.getDescription());
        edtProductIngredients.setText(currentProduct.getIngredients());
        edtProductHowToUse.setText(currentProduct.getHowToUse());

        cbIsActive.setChecked(currentProduct.isActive());
        cbIsBestSeller.setChecked(currentProduct.isBestSeller());

        uploadedThumbnailUrl = currentProduct.getThumbnailUrl();
        if (!TextUtils.isEmpty(uploadedThumbnailUrl)) {
            Glide.with(this)
                    .load(uploadedThumbnailUrl)
                    .placeholder(R.drawable.bg_product_placeholder)
                    .into(imgProductPreview);
        }

        if (currentProduct.getCategoryId() != null && categoryList != null) {
            for (int i = 0; i < categoryList.size(); i++) {
                if (Objects.equals(categoryList.get(i).getId(), currentProduct.getCategoryId())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        if (currentProduct.getBrandId() != null && brandList != null) {
            for (int i = 0; i < brandList.size(); i++) {
                if (Objects.equals(brandList.get(i).getId(), currentProduct.getBrandId())) {
                    spinnerBrand.setSelection(i);
                    break;
                }
            }
        }

        spinnerSkinType.setSelection(getSkinTypePosition(currentProduct.getSkinType()));
    }

    private int getSkinTypePosition(String skinType) {
        if (Constants.SKIN_TYPE_OILY.equalsIgnoreCase(skinType)) return 1;
        if (Constants.SKIN_TYPE_DRY.equalsIgnoreCase(skinType)) return 2;
        if (Constants.SKIN_TYPE_COMBINATION.equalsIgnoreCase(skinType)) return 3;
        if (Constants.SKIN_TYPE_SENSITIVE.equalsIgnoreCase(skinType)) return 4;
        return 0;
    }

    private String getSelectedSkinTypeValue() {
        switch (spinnerSkinType.getSelectedItemPosition()) {
            case 1:
                return Constants.SKIN_TYPE_OILY;
            case 2:
                return Constants.SKIN_TYPE_DRY;
            case 3:
                return Constants.SKIN_TYPE_COMBINATION;
            case 4:
                return Constants.SKIN_TYPE_SENSITIVE;
            default:
                return Constants.SKIN_TYPE_ALL;
        }
    }

    private void uploadProductImageToSupabase(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            if (inputStream == null) {
                Toast.makeText(this, "Không thể đọc hình ảnh", Toast.LENGTH_SHORT).show();
                return;
            }

            byte[] bytes = new byte[inputStream.available()];
            int read = inputStream.read(bytes);
            inputStream.close();

            if (read <= 0) {
                Toast.makeText(this, "File ảnh rỗng", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSelectImage.setEnabled(false);
            btnSaveProduct.setEnabled(false);
            btnSelectImage.setText(R.string.admin_uploading_image);

            String fileName = "prod_" + System.currentTimeMillis() + ".jpg";
            String filePath = "products/" + fileName;
            String authHeader = "Bearer " + token;

            RequestBody requestBody = RequestBody.create(bytes, MediaType.parse("image/jpeg"));

            storageService.uploadAvatar(
                    authHeader,
                    "true",
                    "max-age=3600",
                    "product-images",
                    filePath,
                    requestBody
            ).enqueue(new Callback<UploadResponse>() {
                @Override
                public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                    btnSelectImage.setEnabled(true);
                    btnSaveProduct.setEnabled(true);
                    btnSelectImage.setText(R.string.admin_select_image);

                    if (response.isSuccessful()) {
                        uploadedThumbnailUrl = Constants.SUPABASE_URL + "storage/v1/object/public/product-images/" + filePath;
                        Glide.with(AdminAddEditProductActivity.this)
                                .load(uploadedThumbnailUrl)
                                .placeholder(R.drawable.bg_product_placeholder)
                                .into(imgProductPreview);
                        Toast.makeText(AdminAddEditProductActivity.this, "Tải ảnh thành công!", Toast.LENGTH_SHORT).show();
                    } else {
                        String errorMsg = parseErrorBody(response);
                        Toast.makeText(AdminAddEditProductActivity.this, "Lỗi upload ảnh (" + errorMsg + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<UploadResponse> call, Throwable t) {
                    btnSelectImage.setEnabled(true);
                    btnSaveProduct.setEnabled(true);
                    btnSelectImage.setText(R.string.admin_select_image);
                    Toast.makeText(AdminAddEditProductActivity.this, "Lỗi mạng upload ảnh: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Read image error", e);
            Toast.makeText(this, "Lỗi đọc file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProductData() {
        String name = edtProductName.getText().toString().trim();
        String slug = edtProductSlug.getText().toString().trim();
        String priceStr = edtProductPrice.getText().toString().trim();
        String originalPriceStr = edtProductOriginalPrice.getText().toString().trim();
        String stockStr = edtProductStock.getText().toString().trim();
        String volume = edtProductVolume.getText().toString().trim();
        String description = edtProductDescription.getText().toString().trim();
        String ingredients = edtProductIngredients.getText().toString().trim();
        String howToUse = edtProductHowToUse.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            edtProductName.setError("Vui lòng nhập tên sản phẩm");
            return;
        }
        if (TextUtils.isEmpty(slug)) {
            slug = generateSlug(name);
        }
        if (TextUtils.isEmpty(priceStr)) {
            edtProductPrice.setError("Vui lòng nhập giá bán");
            return;
        }

        double price;
        double originalPrice;
        int stock;
        try {
            price = Double.parseDouble(priceStr);
            originalPrice = TextUtils.isEmpty(originalPriceStr) ? price : Double.parseDouble(originalPriceStr);
            stock = TextUtils.isEmpty(stockStr) ? 10 : Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá hoặc số lượng tồn kho không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price <= 0) {
            edtProductPrice.setError("Giá bán phải lớn hơn 0");
            return;
        }
        if (originalPrice < price) {
            edtProductOriginalPrice.setError("Giá gốc không được nhỏ hơn giá bán");
            return;
        }
        if (stock < 0) {
            edtProductStock.setError("Số lượng tồn kho không được âm");
            return;
        }

        Integer categoryId = null;
        if (spinnerCategory.getSelectedItem() instanceof Category) {
            Category selectedCategory = (Category) spinnerCategory.getSelectedItem();
            categoryId = selectedCategory.getId();
        }

        Integer brandId = null;
        if (spinnerBrand.getSelectedItem() instanceof Brand) {
            Brand selectedBrand = (Brand) spinnerBrand.getSelectedItem();
            brandId = selectedBrand.getId();
        }

        String skinType = getSelectedSkinTypeValue();

        ProductRequest request = new ProductRequest();
        request.setName(name);
        request.setSlug(slug);
        request.setPrice(price);
        request.setOriginalPrice(originalPrice);
        request.setStockQuantity(stock);
        request.setVolume(volume);
        request.setDescription(description);
        request.setIngredients(ingredients);
        request.setHowToUse(howToUse);
        request.setSkinType(skinType);
        request.setCategoryId(categoryId);
        request.setBrandId(brandId);
        request.setActive(cbIsActive.isChecked());
        request.setBestSeller(cbIsBestSeller.isChecked());

        if (!TextUtils.isEmpty(uploadedThumbnailUrl)) {
            request.setThumbnailUrl(uploadedThumbnailUrl);
        }

        btnSaveProduct.setEnabled(false);
        btnSaveProduct.setText(R.string.admin_saving);

        String authHeader = "Bearer " + token;

        if (isEditMode) {
            String idFilter = "eq." + currentProduct.getId();
            dbService.updateProduct(authHeader, idFilter, request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    btnSaveProduct.setEnabled(true);
                    btnSaveProduct.setText(R.string.admin_save);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminAddEditProductActivity.this, "Cập nhật sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = parseErrorBody(response);
                        Log.e(TAG, "Update product error: " + errorMsg);
                        Toast.makeText(AdminAddEditProductActivity.this, "Lỗi cập nhật (" + errorMsg + ")", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    btnSaveProduct.setEnabled(true);
                    btnSaveProduct.setText(R.string.admin_save);
                    Toast.makeText(AdminAddEditProductActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            dbService.createProduct(authHeader, "return=minimal", request).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    btnSaveProduct.setEnabled(true);
                    btnSaveProduct.setText(R.string.admin_save);
                    if (response.isSuccessful()) {
                        Toast.makeText(AdminAddEditProductActivity.this, "Thêm mới sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        String errorMsg = parseErrorBody(response);
                        Log.e(TAG, "Create product error: " + errorMsg);
                        Toast.makeText(AdminAddEditProductActivity.this, "Lỗi thêm sản phẩm (" + errorMsg + ")", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    btnSaveProduct.setEnabled(true);
                    btnSaveProduct.setText(R.string.admin_save);
                    Toast.makeText(AdminAddEditProductActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private String parseErrorBody(Response<?> response) {
        String msg = "HTTP " + response.code();
        try {
            if (response.errorBody() != null) {
                msg += ": " + response.errorBody().string();
            }
        } catch (Exception e) {
            Log.e(TAG, "Parse error body failed", e);
        }
        return msg;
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
