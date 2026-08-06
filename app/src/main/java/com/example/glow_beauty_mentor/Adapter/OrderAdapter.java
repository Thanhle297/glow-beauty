package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glow_beauty_mentor.Models.Order;
import com.example.glow_beauty_mentor.R;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter cho danh sách đơn hàng
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final Context context;
    private final List<Order> orders;
    private final DecimalFormat formatter = new DecimalFormat("#,###đ");
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);

        // Mã đơn hàng
        holder.txtOrderCode.setText(order.getOrderCode());

        // Ngày đặt
        if (order.getCreatedAt() != null) {
            try {
                // Parse ISO 8601 string từ Supabase
                String isoDate = order.getCreatedAt();
                // Lấy phần ngày (yyyy-MM-dd) từ ISO string
                String displayDate = isoDate.substring(0, 10);
                // Chuyển từ yyyy-MM-dd sang dd/MM/yyyy
                String[] parts = displayDate.split("-");
                holder.txtOrderDate.setText(parts[2] + "/" + parts[1] + "/" + parts[0]);
            } catch (Exception e) {
                holder.txtOrderDate.setText(order.getCreatedAt());
            }
        }

        // Trạng thái đơn hàng
        String statusText = getStatusText(order.getStatus());
        int statusColor = getStatusColor(order.getStatus());
        holder.txtOrderStatus.setText(statusText);
        holder.txtOrderStatus.setBackgroundColor(statusColor);

        // Tổng tiền
        holder.txtOrderTotal.setText(formatter.format(order.getTotalAmount()));

        // Trạng thái thanh toán
        String paymentStatusText = getPaymentStatusText(order.getPaymentStatus());
        holder.txtPaymentStatus.setText(paymentStatusText);

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status.toLowerCase()) {
            case "pending":
                return context.getString(R.string.order_status_pending);
            case "confirmed":
                return context.getString(R.string.order_status_confirmed);
            case "shipping":
                return context.getString(R.string.order_status_shipping);
            case "delivered":
                return context.getString(R.string.order_status_delivered);
            case "cancelled":
                return context.getString(R.string.order_status_cancelled);
            default:
                return status;
        }
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status.toLowerCase()) {
            case "pending":
                return context.getColor(R.color.order_pending);
            case "confirmed":
                return context.getColor(R.color.order_confirmed);
            case "shipping":
                return context.getColor(R.color.order_shipping);
            case "delivered":
                return context.getColor(R.color.order_delivered);
            case "cancelled":
                return context.getColor(R.color.order_cancelled);
            default:
                return Color.GRAY;
        }
    }

    private String getPaymentStatusText(String status) {
        if (status == null) return "";
        switch (status.toLowerCase()) {
            case "unpaid":
                return context.getString(R.string.order_payment_unpaid);
            case "paid":
                return context.getString(R.string.order_payment_paid);
            case "failed":
                return context.getString(R.string.order_payment_failed);
            default:
                return status;
        }
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView txtOrderCode, txtOrderDate, txtOrderStatus, txtOrderTotal, txtPaymentStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            txtOrderCode = itemView.findViewById(R.id.txtOrderCode);
            txtOrderDate = itemView.findViewById(R.id.txtOrderDate);
            txtOrderStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtOrderTotal = itemView.findViewById(R.id.txtOrderTotal);
            txtPaymentStatus = itemView.findViewById(R.id.txtPaymentStatus);
        }
    }
}
