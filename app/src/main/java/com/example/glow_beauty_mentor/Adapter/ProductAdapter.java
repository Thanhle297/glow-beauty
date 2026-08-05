package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Activity.ProductDetailActivity;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;
import com.example.glow_beauty_mentor.Utils.Constants;

import java.text.DecimalFormat;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final Context context;
    private final List<Product> productList;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        if (product == null) return;

        // 1. Tên và thương hiệu
        holder.txtProductName.setText(product.getName());
        holder.txtBrand.setText(product.getBrandName());

        // 2. Điểm đánh giá
        holder.txtRating.setText(" " + product.getRating() + " (" + product.getReviewCount() + ")");

        // 3. Giá bán và giá gốc
        holder.txtPrice.setText(formatter.format(product.getPrice()));

        if (product.getOriginalPrice() > product.getPrice()) {
            holder.txtOriginalPrice.setText(formatter.format(product.getOriginalPrice()));
            holder.txtOriginalPrice.setPaintFlags(holder.txtOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.txtOriginalPrice.setVisibility(View.VISIBLE);

            // Tính phần trăm giảm giá
            int discount = (int) Math.round((1.0 - (product.getPrice() / product.getOriginalPrice())) * 100);
            if (discount > 0) {
                holder.txtSaleBadge.setText("-" + discount + "%");
                holder.txtSaleBadge.setVisibility(View.VISIBLE);
            } else {
                holder.txtSaleBadge.setVisibility(View.GONE);
            }
        } else {
            holder.txtOriginalPrice.setVisibility(View.INVISIBLE);
            holder.txtSaleBadge.setVisibility(View.GONE);
        }

        // 4. Badge loại da phù hợp
        String skinType = product.getSkinType();
        if (skinType != null && !skinType.isEmpty()) {
            holder.txtSkinTypeBadge.setVisibility(View.VISIBLE);
            switch (skinType.toLowerCase()) {
                case Constants.SKIN_TYPE_OILY:
                    holder.txtSkinTypeBadge.setText("Da dầu");
                    break;
                case Constants.SKIN_TYPE_DRY:
                    holder.txtSkinTypeBadge.setText("Da khô");
                    break;
                case Constants.SKIN_TYPE_COMBINATION:
                    holder.txtSkinTypeBadge.setText("Da hỗn hợp");
                    break;
                case Constants.SKIN_TYPE_SENSITIVE:
                    holder.txtSkinTypeBadge.setText("Da nhạy cảm");
                    break;
                default:
                    holder.txtSkinTypeBadge.setText("Mọi loại da");
                    break;
            }
        } else {
            holder.txtSkinTypeBadge.setVisibility(View.GONE);
        }

        // 5. Ảnh sản phẩm bằng Glide
        Glide.with(context)
                .load(product.getThumbnailUrl())
                .placeholder(R.drawable.bg_product_placeholder)
                .error(R.drawable.bg_product_placeholder)
                .into(holder.imgProduct);

        // 6. Click chuyển đến màn hình Chi tiết sản phẩm
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", product);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtSaleBadge, txtSkinTypeBadge, txtBrand, txtProductName, txtRating, txtOriginalPrice, txtPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            txtSaleBadge = itemView.findViewById(R.id.txtSaleBadge);
            txtSkinTypeBadge = itemView.findViewById(R.id.txtSkinTypeBadge);
            txtBrand = itemView.findViewById(R.id.txtBrand);
            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtRating = itemView.findViewById(R.id.txtRating);
            txtOriginalPrice = itemView.findViewById(R.id.txtOriginalPrice);
            txtPrice = itemView.findViewById(R.id.txtPrice);
        }
    }
}
