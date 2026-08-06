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
import com.example.glow_beauty_mentor.Models.OrderItem;
import com.example.glow_beauty_mentor.R;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Adapter cho danh sách sản phẩm trong chi tiết đơn hàng
 */
public class OrderItemAdapter extends RecyclerView.Adapter<OrderItemAdapter.OrderItemViewHolder> {

    private final Context context;
    private final List<OrderItem> orderItems;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");

    public OrderItemAdapter(Context context, List<OrderItem> orderItems) {
        this.context = context;
        this.orderItems = orderItems;
    }

    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_product, parent, false);
        return new OrderItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        OrderItem item = orderItems.get(position);

        // Tên sản phẩm (snapshot)
        holder.txtProductName.setText(item.getProductNameSnapshot());

        // Giá x Số lượng
        String priceQuantity = formatter.format(item.getUnitPrice()) + " x " + item.getQuantity();
        holder.txtProductPrice.setText(priceQuantity);

        // Tổng tiền
        holder.txtProductSubtotal.setText(formatter.format(item.getSubtotal()));

        // Ảnh sản phẩm (snapshot)
        Glide.with(context)
                .load(item.getThumbnailSnapshot())
                .placeholder(R.drawable.bg_product_placeholder)
                .error(R.drawable.bg_product_placeholder)
                .into(holder.imgProduct);
    }

    @Override
    public int getItemCount() {
        return orderItems != null ? orderItems.size() : 0;
    }

    public static class OrderItemViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtProductName, txtProductPrice, txtProductSubtotal;

        public OrderItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgOrderProduct);
            txtProductName = itemView.findViewById(R.id.txtOrderProductName);
            txtProductPrice = itemView.findViewById(R.id.txtOrderProductPrice);
            txtProductSubtotal = itemView.findViewById(R.id.txtOrderProductSubtotal);
        }
    }
}
