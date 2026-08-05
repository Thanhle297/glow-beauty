package com.example.glow_beauty_mentor.Models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Product implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("slug")
    private String slug;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private double price;

    @SerializedName("original_price")
    private double originalPrice;

    @SerializedName("thumbnail_url")
    private String thumbnailUrl;

    @SerializedName("category_id")
    private Integer categoryId;

    @SerializedName("brand_id")
    private Integer brandId;

    // Hai trường này là alias quan hệ từ PostgREST, không phải cột của bảng products.
    @SerializedName("brand")
    private Brand brand;

    @SerializedName("category")
    private Category category;

    @SerializedName("volume")
    private String volume;

    @SerializedName("stock_quantity")
    private int stockQuantity = 10;

    @SerializedName("ingredients")
    private String ingredients;

    @SerializedName("how_to_use")
    private String howToUse;

    @SerializedName("skin_type")
    private String skinType;

    @SerializedName("is_active")
    private boolean isActive = true;

    @SerializedName("is_flash_sale")
    private boolean isFlashSale;

    @SerializedName("is_best_seller")
    private boolean isBestSeller;

    @SerializedName("rating")
    private double rating = 5.0;

    @SerializedName("review_count")
    private int reviewCount = 0;

    @SerializedName("created_at")
    private String createdAt;

    public Product() {}

    /**
     * Constructor dành cho dữ liệu mẫu cục bộ, vẫn mô phỏng đúng response quan hệ.
     */
    public Product(int id, String name, String description, double price, double originalPrice,
                   String thumbnailUrl, String brandName, String categorySlug, String skinType,
                   boolean isFlashSale, boolean isBestSeller, double rating, int reviewCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.originalPrice = originalPrice;
        this.thumbnailUrl = thumbnailUrl;

        this.brand = new Brand();
        this.brand.setName(brandName);

        this.category = new Category();
        this.category.setName(categorySlug);
        this.category.setSlug(categorySlug);

        this.skinType = skinType;
        this.isFlashSale = isFlashSale;
        this.isBestSeller = isBestSeller;
        this.rating = rating;
        this.reviewCount = reviewCount;
    }

    public Product(int id, String name, String slug, String description, double price, double originalPrice,
                   String thumbnailUrl, Integer categoryId, Integer brandId, String volume,
                   int stockQuantity, String ingredients, String howToUse, String skinType,
                   boolean isActive, boolean isFlashSale, boolean isBestSeller, double rating, int reviewCount) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.price = price;
        this.originalPrice = originalPrice;
        this.thumbnailUrl = thumbnailUrl;
        this.categoryId = categoryId;
        this.brandId = brandId;
        this.volume = volume;
        this.stockQuantity = stockQuantity;
        this.ingredients = ingredients;
        this.howToUse = howToUse;
        this.skinType = skinType;
        this.isActive = isActive;
        this.isFlashSale = isFlashSale;
        this.isBestSeller = isBestSeller;
        this.rating = rating;
        this.reviewCount = reviewCount;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getBrandId() {
        return brandId;
    }

    public void setBrandId(Integer brandId) {
        this.brandId = brandId;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public String getBrandName() {
        return brand != null && brand.getName() != null ? brand.getName() : "";
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getCategoryName() {
        return category != null && category.getName() != null ? category.getName() : "";
    }

    public String getVolume() {
        return volume;
    }

    public void setVolume(String volume) {
        this.volume = volume;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getHowToUse() {
        return howToUse;
    }

    public void setHowToUse(String howToUse) {
        this.howToUse = howToUse;
    }

    public String getSkinType() {
        return skinType;
    }

    public void setSkinType(String skinType) {
        this.skinType = skinType;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isFlashSale() {
        return isFlashSale;
    }

    public void setFlashSale(boolean flashSale) {
        isFlashSale = flashSale;
    }

    public boolean isBestSeller() {
        return isBestSeller;
    }

    public void setBestSeller(boolean bestSeller) {
        isBestSeller = bestSeller;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
