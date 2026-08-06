package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.CartItem;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.R;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Adapter cho danh sách giỏ hàng
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final Context context;
    private final List<CartItem> cartItems;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");
    private OnCartActionListener listener;

    /**
     * Interface callback cho các thao tác giỏ hàng
     */
    public interface OnCartActionListener {
        void onQuantityIncrease(CartItem item);
        void onQuantityDecrease(CartItem item);
        void onRemoveItem(CartItem item);
    }

    public CartAdapter(Context context, List<CartItem> cartItems) {
        this.context = context;
        this.cartItems = cartItems;
    }

    public void setOnCartActionListener(OnCartActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);
        Product product = cartItem.getProduct();

        if (product == null) return;

        // Tên và thương hiệu
        holder.txtProductName.setText(product.getName());
        holder.txtBrand.setText(product.getBrandName());

        // Dung tích
        if (product.getVolume() != null && !product.getVolume().isEmpty()) {
            holder.txtVolume.setVisibility(View.VISIBLE);
            holder.txtVolume.setText(product.getVolume());
        } else {
            holder.txtVolume.setVisibility(View.GONE);
        }

        // Giá
        holder.txtPrice.setText(formatter.format(product.getPrice()));

        // Số lượng
        holder.txtQuantity.setText(String.valueOf(cartItem.getQuantity()));

        // Ảnh sản phẩm
        Glide.with(context)
                .load(product.getThumbnailUrl())
                .placeholder(R.drawable.bg_product_placeholder)
                .error(R.drawable.bg_product_placeholder)
                .into(holder.imgProduct);

        // Kiểm tra tồn kho và trạng thái sản phẩm
        boolean isOutOfStock = !product.isActive() || product.getStockQuantity() <= 0;
        boolean isOverStock = cartItem.getQuantity() > product.getStockQuantity();

        if (isOutOfStock || isOverStock) {
            holder.txtOutOfStock.setVisibility(View.VISIBLE);
            if (!product.isActive()) {
                holder.txtOutOfStock.setText(R.string.cart_product_inactive);
            } else if (product.getStockQuantity() <= 0) {
                holder.txtOutOfStock.setText(R.string.cart_out_of_stock);
            } else {
                holder.txtOutOfStock.setText(context.getString(R.string.cart_stock_limit, product.getStockQuantity()));
            }
            // Disable tăng số lượng
            holder.btnIncrease.setEnabled(false);
            holder.btnIncrease.setAlpha(0.3f);
        } else {
            holder.txtOutOfStock.setVisibility(View.GONE);
            holder.btnIncrease.setEnabled(true);
            holder.btnIncrease.setAlpha(1.0f);
        }

        // Disable nút giảm nếu số lượng = 1
        if (cartItem.getQuantity() <= 1) {
            holder.btnDecrease.setEnabled(false);
            holder.btnDecrease.setAlpha(0.3f);
        } else {
            holder.btnDecrease.setEnabled(true);
            holder.btnDecrease.setAlpha(1.0f);
        }

        // Listeners
        holder.btnIncrease.setOnClickListener(v -> {
            if (listener != null && cartItem.getQuantity() < product.getStockQuantity()) {
                listener.onQuantityIncrease(cartItem);
            }
        });

        holder.btnDecrease.setOnClickListener(v -> {
            if (listener != null && cartItem.getQuantity() > 1) {
                listener.onQuantityDecrease(cartItem);
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveItem(cartItem);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems != null ? cartItems.size() : 0;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct, btnIncrease, btnDecrease, btnRemove;
        TextView txtProductName, txtBrand, txtVolume, txtPrice, txtQuantity, txtOutOfStock;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgCartProduct);
            txtProductName = itemView.findViewById(R.id.txtCartProductName);
            txtBrand = itemView.findViewById(R.id.txtCartBrand);
            txtVolume = itemView.findViewById(R.id.txtCartVolume);
            txtPrice = itemView.findViewById(R.id.txtCartPrice);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtOutOfStock = itemView.findViewById(R.id.txtOutOfStock);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}
