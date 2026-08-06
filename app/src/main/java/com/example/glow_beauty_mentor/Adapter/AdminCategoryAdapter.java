package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.R;

import java.util.ArrayList;
import java.util.List;

public class AdminCategoryAdapter extends RecyclerView.Adapter<AdminCategoryAdapter.CategoryViewHolder> {

    private final Context context;
    private List<Category> categoryList;
    private final OnCategoryActionListener listener;

    public interface OnCategoryActionListener {
        void onEditCategory(Category category);
        void onDeleteCategory(Category category);
    }

    public AdminCategoryAdapter(Context context, List<Category> categoryList, OnCategoryActionListener listener) {
        this.context = context;
        this.categoryList = categoryList != null ? categoryList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Category> newList) {
        this.categoryList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);

        holder.txtCategoryName.setText(category.getName() != null ? category.getName() : "");
        holder.txtCategorySlug.setText(context.getString(
                R.string.admin_label_slug,
                category.getSlug() != null ? category.getSlug() : ""
        ));
        holder.txtDisplayOrder.setText(context.getString(
                R.string.admin_label_order,
                category.getDisplayOrder()
        ));

        if (!TextUtils.isEmpty(category.getIconUrl())) {
            Glide.with(context)
                    .load(category.getIconUrl())
                    .placeholder(R.drawable.ic_admin_category)
                    .error(R.drawable.ic_admin_category)
                    .into(holder.imgCategoryIcon);
        } else {
            holder.imgCategoryIcon.setImageResource(R.drawable.ic_admin_category);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditCategory(category);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteCategory(category);
        });
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCategoryIcon;
        TextView txtCategoryName, txtCategorySlug, txtDisplayOrder;
        ImageButton btnEdit, btnDelete;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCategoryIcon = itemView.findViewById(R.id.imgCategoryIcon);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
            txtCategorySlug = itemView.findViewById(R.id.txtCategorySlug);
            txtDisplayOrder = itemView.findViewById(R.id.txtDisplayOrder);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
