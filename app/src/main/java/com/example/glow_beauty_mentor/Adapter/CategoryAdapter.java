package com.example.glow_beauty_mentor.Adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.R;

import java.util.List;
import java.util.Locale;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private static final String URL_HTTPS_PREFIX = "https://";

    private final Context context;
    private final List<Category> categories;
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    public CategoryAdapter(Context context,
                           List<Category> categories,
                           OnCategoryClickListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        String categoryName = category.getName() != null ? category.getName() : "";
        String description = category.getDescription();
        int fallbackIcon = getFallbackIcon(category.getSlug());

        holder.txtName.setText(categoryName);
        if (TextUtils.isEmpty(description)) {
            holder.txtDescription.setVisibility(View.GONE);
        } else {
            holder.txtDescription.setText(description.trim());
            holder.txtDescription.setVisibility(View.VISIBLE);
        }

        Glide.with(context).clear(holder.imgIcon);
        if (isRemoteUrl(category.getIconUrl())) {
            Glide.with(context)
                .load(category.getIconUrl())
                .placeholder(fallbackIcon)
                .error(fallbackIcon)
                .into(holder.imgIcon);
        } else {
            holder.imgIcon.setImageResource(fallbackIcon);
        }

        holder.itemView.setContentDescription(
            context.getString(R.string.category_open_products, categoryName)
        );
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    private boolean isRemoteUrl(String iconUrl) {
        if (TextUtils.isEmpty(iconUrl)) {
            return false;
        }
        String normalizedUrl = iconUrl.trim().toLowerCase(Locale.ROOT);
        return normalizedUrl.startsWith(URL_HTTPS_PREFIX);
    }

    @DrawableRes
    private int getFallbackIcon(String slug) {
        if (slug == null) {
            return R.drawable.ic_categories;
        }

        String normalizedSlug = slug.trim().toLowerCase(Locale.ROOT);
        if (normalizedSlug.contains("skincare") || normalizedSlug.contains("cham-soc-da")) {
            return R.drawable.ic_skincare;
        }
        if (normalizedSlug.contains("makeup") || normalizedSlug.contains("trang-diem")) {
            return R.drawable.ic_makeup;
        }
        if (normalizedSlug.contains("haircare") || normalizedSlug.contains("cham-soc-toc")) {
            return R.drawable.ic_haircare;
        }
        if (normalizedSlug.contains("perfume") || normalizedSlug.contains("nuoc-hoa")) {
            return R.drawable.ic_perfume;
        }
        if (normalizedSlug.contains("lipstick") || normalizedSlug.contains("son-moi")) {
            return R.drawable.ic_heart;
        }
        return R.drawable.ic_categories;
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgIcon;
        private final TextView txtName;
        private final TextView txtDescription;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.img_category_icon);
            txtName = itemView.findViewById(R.id.txt_category_name);
            txtDescription = itemView.findViewById(R.id.txt_category_description);
        }
    }
}
