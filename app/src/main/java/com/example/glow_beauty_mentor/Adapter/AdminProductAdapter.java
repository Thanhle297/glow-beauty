package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {

    private final Context context;
    private List<Product> productList;
    private Map<Integer, String> categoryMap;
    private Map<Integer, String> brandMap;
    private final OnProductActionListener actionListener;

    public interface OnProductActionListener {
        void onEditProduct(Product product);
        void onDeleteProduct(Product product);
    }

    public AdminProductAdapter(Context context, List<Product> productList, OnProductActionListener actionListener) {
        this.context = context;
        this.productList = productList != null ? productList : new ArrayList<>();
        this.actionListener = actionListener;
    }

    public void updateData(List<Product> newList) {
        this.productList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setCategoryAndBrandMaps(Map<Integer, String> categoryMap, Map<Integer, String> brandMap) {
        this.categoryMap = categoryMap;
        this.brandMap = brandMap;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.txtProductName.setText(product.getName() != null ? product.getName() : "");

        // Brand resolution
        String brandName = "";
        if (brandMap != null && product.getBrandId() != null && brandMap.containsKey(product.getBrandId())) {
            brandName = brandMap.get(product.getBrandId());
        } else if (!TextUtils.isEmpty(product.getBrand())) {
            brandName = product.getBrand();
        }
        holder.txtProductBrand.setText("Thương hiệu: " + (TextUtils.isEmpty(brandName) ? "Chưa chọn" : brandName));

        // Category resolution
        String categoryName = "";
        if (categoryMap != null && product.getCategoryId() != null && categoryMap.containsKey(product.getCategoryId())) {
            categoryName = categoryMap.get(product.getCategoryId());
        } else if (!TextUtils.isEmpty(product.getCategory())) {
            categoryName = product.getCategory();
        }
        holder.txtProductCategory.setText("Danh mục: " + (TextUtils.isEmpty(categoryName) ? "Chưa chọn" : categoryName));

        // Price formatting
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.txtProductPrice.setText(currencyFormat.format(product.getPrice()));

        // Stock quantity
        holder.txtProductStock.setText("Kho: " + product.getStockQuantity());

        // Thumbnail Image
        String imageUrl = product.getThumbnailUrl();
        if (!TextUtils.isEmpty(imageUrl)) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.bg_product_placeholder)
                    .error(R.drawable.bg_product_placeholder)
                    .into(holder.imgProduct);
        } else {
            holder.imgProduct.setImageResource(R.drawable.bg_product_placeholder);
        }

        // Action click listeners
        holder.btnEdit.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onEditProduct(product);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onDeleteProduct(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ShapeableImageView imgProduct;
        TextView txtProductName, txtProductBrand, txtProductCategory, txtProductPrice, txtProductStock;
        ImageButton btnEdit, btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtProductBrand = itemView.findViewById(R.id.txtProductBrand);
            txtProductCategory = itemView.findViewById(R.id.txtProductCategory);
            txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
            txtProductStock = itemView.findViewById(R.id.txtProductStock);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
