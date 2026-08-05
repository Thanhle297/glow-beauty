package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.Profile;

import com.example.glow_beauty_mentor.Models.request.ProductRequest;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface SupabaseDbService {

    // ============================
    // PROFILE API
    // ============================
    @GET("rest/v1/profiles")
    Call<List<Profile>> getProfile(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter // Định dạng: "eq.uuid_cua_user"
    );

    @PATCH("rest/v1/profiles")
    Call<Void> updateProfile(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body Profile profileFields
    );

    @POST("rest/v1/profiles")
    Call<Void> createProfile(
        @Header("Authorization") String authHeader,
        @Body Profile profile
    );

    // ============================
    // CATEGORY API
    // ============================
    @GET("rest/v1/categories")
    Call<List<Category>> getCategories(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order") String order
    );

    @POST("rest/v1/categories")
    Call<Void> createCategory(
        @Header("Authorization") String authHeader,
        @Body Category category
    );

    @PATCH("rest/v1/categories")
    Call<Void> updateCategory(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body Category category
    );

    @DELETE("rest/v1/categories")
    Call<Void> deleteCategory(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter
    );

    // ============================
    // BRAND API
    // ============================
    @GET("rest/v1/brands")
    Call<List<Brand>> getBrands(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order") String order
    );

    @POST("rest/v1/brands")
    Call<Void> createBrand(
        @Header("Authorization") String authHeader,
        @Body Brand brand
    );

    @PATCH("rest/v1/brands")
    Call<Void> updateBrand(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body Brand brand
    );

    @DELETE("rest/v1/brands")
    Call<Void> deleteBrand(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter
    );

    // ============================
    // PRODUCT API
    // ============================
    @GET("rest/v1/products")
    Call<List<Product>> getProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("is_flash_sale") String isFlashSaleFilter,
        @Query("is_best_seller") String isBestSellerFilter,
        @Query("category") String categoryFilter,
        @Query("skin_type") String skinTypeFilter
    );

    @GET("rest/v1/products")
    Call<List<Product>> getProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order") String order
    );

    @GET("rest/v1/products")
    Call<List<Product>> searchProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("name") String nameFilter,
        @Query("order") String order
    );

    @POST("rest/v1/products")
    Call<Void> createProduct(
        @Header("Authorization") String authHeader,
        @Header("Prefer") String prefer,
        @Body ProductRequest request
    );

    @POST("rest/v1/products")
    Call<Void> createProduct(
        @Header("Authorization") String authHeader,
        @Header("Prefer") String prefer,
        @Body Product product
    );

    @PATCH("rest/v1/products")
    Call<Void> updateProduct(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body ProductRequest request
    );

    @PATCH("rest/v1/products")
    Call<Void> updateProduct(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body Product product
    );

    @DELETE("rest/v1/products")
    Call<Void> deleteProduct(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter
    );
}
