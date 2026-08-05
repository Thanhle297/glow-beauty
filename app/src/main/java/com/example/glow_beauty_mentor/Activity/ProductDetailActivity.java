package com.example.glow_beauty_mentor.Activity;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;

import java.text.DecimalFormat;

public class    ProductDetailActivity extends AppCompatActivity {

    private ImageView btnBack, btnToolbarCart, imgProductLarge, btnDetailWishlist;
    private TextView txtToolbarTitle, txtDetailSaleBadge, txtDetailBrand, txtDetailSkinType;
    private TextView txtDetailProductName, txtDetailRating, txtDetailPrice, txtDetailOriginalPrice, txtDetailDescription;
    private AppCompatButton btnAddToCart;

    private Product product;
    private boolean isWishlisted = false;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Ánh xạ các view
        initViews();

        // 2. Nhận và hiển thị dữ liệu sản phẩm
        product = (Product) getIntent().getSerializableExtra("product");
        if (product != null) {
            displayProductDetails();
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        }

        // 3. Thiết lập các click listeners
        setupClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnToolbarCart = findViewById(R.id.btnToolbarCart);
        imgProductLarge = findViewById(R.id.imgProductLarge);
        btnDetailWishlist = findViewById(R.id.btnDetailWishlist);
        txtToolbarTitle = findViewById(R.id.txtToolbarTitle);
        txtDetailSaleBadge = findViewById(R.id.txtDetailSaleBadge);
        txtDetailBrand = findViewById(R.id.txtDetailBrand);
        txtDetailSkinType = findViewById(R.id.txtDetailSkinType);
        txtDetailProductName = findViewById(R.id.txtDetailProductName);
        txtDetailRating = findViewById(R.id.txtDetailRating);
        txtDetailPrice = findViewById(R.id.txtDetailPrice);
        txtDetailOriginalPrice = findViewById(R.id.txtDetailOriginalPrice);
        txtDetailDescription = findViewById(R.id.txtDetailDescription);
        btnAddToCart = findViewById(R.id.btnAddToCart);
    }

    private void displayProductDetails() {
        // Toolbar Title
        txtToolbarTitle.setText(product.getName());

        // Tên và thương hiệu
        txtDetailProductName.setText(product.getName());
        txtDetailBrand.setText(product.getBrandName());

        // Mô tả sản phẩm
        txtDetailDescription.setText(product.getDescription());

        // Điểm đánh giá
        txtDetailRating.setText(" " + product.getRating() + " (" + product.getReviewCount() + " lượt đánh giá)");

        // Giá bán và giá gốc
        txtDetailPrice.setText(formatter.format(product.getPrice()));

        if (product.getOriginalPrice() > product.getPrice()) {
            txtDetailOriginalPrice.setText(formatter.format(product.getOriginalPrice()));
            txtDetailOriginalPrice.setPaintFlags(txtDetailOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            txtDetailOriginalPrice.setVisibility(View.VISIBLE);

            // Tính phần trăm giảm giá
            int discount = (int) Math.round((1.0 - (product.getPrice() / product.getOriginalPrice())) * 100);
            if (discount > 0) {
                txtDetailSaleBadge.setText("-" + discount + "%");
                txtDetailSaleBadge.setVisibility(View.VISIBLE);
            } else {
                txtDetailSaleBadge.setVisibility(View.GONE);
            }
        } else {
            txtDetailOriginalPrice.setVisibility(View.GONE);
            txtDetailSaleBadge.setVisibility(View.GONE);
        }

        // Badge loại da phù hợp
        String skinType = product.getSkinType();
        if (skinType != null && !skinType.isEmpty()) {
            txtDetailSkinType.setVisibility(View.VISIBLE);
            switch (skinType.toLowerCase()) {
                case Constants.SKIN_TYPE_OILY:
                    txtDetailSkinType.setText("Phù hợp: Da dầu");
                    break;
                case Constants.SKIN_TYPE_DRY:
                    txtDetailSkinType.setText("Phù hợp: Da khô");
                    break;
                case Constants.SKIN_TYPE_COMBINATION:
                    txtDetailSkinType.setText("Phù hợp: Da hỗn hợp");
                    break;
                case Constants.SKIN_TYPE_SENSITIVE:
                    txtDetailSkinType.setText("Phù hợp: Da nhạy cảm");
                    break;
                default:
                    txtDetailSkinType.setText("Phù hợp: Mọi loại da");
                    break;
            }
        } else {
            txtDetailSkinType.setVisibility(View.GONE);
        }

        // Tải ảnh sản phẩm bằng Glide
        Glide.with(this)
                .load(product.getThumbnailUrl())
                .placeholder(R.drawable.bg_product_placeholder)
                .error(R.drawable.bg_product_placeholder)
                .into(imgProductLarge);
    }

    private void setupClickListeners() {
        // Quay lại
        btnBack.setOnClickListener(v -> finish());

        // Giỏ hàng trên Toolbar
        btnToolbarCart.setOnClickListener(v ->
            Toast.makeText(ProductDetailActivity.this, "Chuyển tới màn hình Giỏ hàng", Toast.LENGTH_SHORT).show()
        );

        // Nút thêm vào giỏ hàng
        btnAddToCart.setOnClickListener(v ->
            Toast.makeText(ProductDetailActivity.this, "Đã thêm \"" + product.getName() + "\" vào giỏ hàng thành công!", Toast.LENGTH_SHORT).show()
        );

        // Nút Yêu thích (Wishlist)
        btnDetailWishlist.setOnClickListener(v -> {
            isWishlisted = !isWishlisted;
            if (isWishlisted) {
                btnDetailWishlist.setImageResource(R.drawable.ic_heart);
                btnDetailWishlist.setColorFilter(getResources().getColor(R.color.primary_pink));
                Toast.makeText(ProductDetailActivity.this, "Đã thêm vào danh sách yêu thích", Toast.LENGTH_SHORT).show();
            } else {
                btnDetailWishlist.setImageResource(R.drawable.ic_heart);
                btnDetailWishlist.setColorFilter(getResources().getColor(R.color.text_secondary));
                Toast.makeText(ProductDetailActivity.this, "Đã xóa khỏi danh sách yêu thích", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
