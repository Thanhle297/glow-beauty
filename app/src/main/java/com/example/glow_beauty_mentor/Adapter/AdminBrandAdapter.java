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
import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.R;

import java.util.ArrayList;
import java.util.List;

public class AdminBrandAdapter extends RecyclerView.Adapter<AdminBrandAdapter.BrandViewHolder> {

    private final Context context;
    private List<Brand> brandList;
    private final OnBrandActionListener listener;

    public interface OnBrandActionListener {
        void onEditBrand(Brand brand);
        void onDeleteBrand(Brand brand);
    }

    public AdminBrandAdapter(Context context, List<Brand> brandList, OnBrandActionListener listener) {
        this.context = context;
        this.brandList = brandList != null ? brandList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Brand> newList) {
        this.brandList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BrandViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_brand, parent, false);
        return new BrandViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BrandViewHolder holder, int position) {
        Brand brand = brandList.get(position);

        holder.txtBrandName.setText(brand.getName() != null ? brand.getName() : "");
        holder.txtBrandSlug.setText(context.getString(
                R.string.admin_label_slug,
                brand.getSlug() != null ? brand.getSlug() : ""
        ));
        String country = TextUtils.isEmpty(brand.getCountry())
                ? context.getString(R.string.admin_value_unknown)
                : brand.getCountry();
        holder.txtBrandCountry.setText(context.getString(R.string.admin_label_country, country));

        if (!TextUtils.isEmpty(brand.getLogoUrl())) {
            Glide.with(context)
                    .load(brand.getLogoUrl())
                    .placeholder(R.drawable.ic_admin_brand)
                    .error(R.drawable.ic_admin_brand)
                    .into(holder.imgBrandLogo);
        } else {
            holder.imgBrandLogo.setImageResource(R.drawable.ic_admin_brand);
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditBrand(brand);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteBrand(brand);
        });
    }

    @Override
    public int getItemCount() {
        return brandList.size();
    }

    static class BrandViewHolder extends RecyclerView.ViewHolder {
        ImageView imgBrandLogo;
        TextView txtBrandName, txtBrandSlug, txtBrandCountry;
        ImageButton btnEdit, btnDelete;

        public BrandViewHolder(@NonNull View itemView) {
            super(itemView);
            imgBrandLogo = itemView.findViewById(R.id.imgBrandLogo);
            txtBrandName = itemView.findViewById(R.id.txtBrandName);
            txtBrandSlug = itemView.findViewById(R.id.txtBrandSlug);
            txtBrandCountry = itemView.findViewById(R.id.txtBrandCountry);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
