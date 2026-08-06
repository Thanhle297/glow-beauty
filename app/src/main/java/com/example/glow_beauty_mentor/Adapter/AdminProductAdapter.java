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
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.google.android.material.imageview.ShapeableImageView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder> {

    private final Context context;
    private List<Product> productList;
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

        // Tên thương hiệu và danh mục lấy từ quan hệ được nhúng trong response PostgREST.
        String brandName = product.getBrandName();
        String displayBrand = TextUtils.isEmpty(brandName)
                ? context.getString(R.string.admin_value_not_selected)
                : brandName;
        holder.txtProductBrand.setText(context.getString(R.string.admin_label_brand, displayBrand));

        String categoryName = product.getCategoryName();
        String displayCategory = TextUtils.isEmpty(categoryName)
                ? context.getString(R.string.admin_value_not_selected)
                : categoryName;
        holder.txtProductCategory.setText(context.getString(R.string.admin_label_category, displayCategory));

        // Price formatting
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        holder.txtProductPrice.setText(currencyFormat.format(product.getPrice()));

        // Stock quantity
        holder.txtProductStock.setText(context.getString(
                R.string.admin_label_stock,
                product.getStockQuantity()
        ));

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
