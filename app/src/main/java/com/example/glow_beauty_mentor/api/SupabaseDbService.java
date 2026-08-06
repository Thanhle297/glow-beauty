package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.Brand;
import com.example.glow_beauty_mentor.Models.CartItem;
import com.example.glow_beauty_mentor.Models.Category;
import com.example.glow_beauty_mentor.Models.Order;
import com.example.glow_beauty_mentor.Models.OrderItem;
import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.Profile;
import com.example.glow_beauty_mentor.Models.WishlistItem;

import com.example.glow_beauty_mentor.Models.request.CheckoutRequest;
import com.example.glow_beauty_mentor.Models.request.ProductRequest;
import com.example.glow_beauty_mentor.Models.request.WishlistRequest;
import com.example.glow_beauty_mentor.Models.response.CheckoutResponse;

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

    @GET("rest/v1/categories")
    Call<List<Category>> getActiveCategories(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("is_active") String isActiveFilter,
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
        @Query("is_active") String isActiveFilter,
        @Query("is_flash_sale") String isFlashSaleFilter,
        @Query("is_best_seller") String isBestSellerFilter,
        @Query("category_id") String categoryIdFilter,
        @Query("skin_type") String skinTypeFilter,
        @Query("order") String order,
        @Query("limit") Integer limit
    );

    @GET("rest/v1/products")
    Call<List<Product>> getProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order") String order
    );

    @GET("rest/v1/products")
    Call<List<Product>> getActiveProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("is_active") String isActiveFilter,
        @Query("order") String order,
        @Query("limit") Integer limit
    );

    @GET("rest/v1/products")
    Call<List<Product>> searchProducts(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("is_active") String isActiveFilter,
        @Query("name") String nameFilter,
        @Query("order") String order
    );

    @POST("rest/v1/products")
    Call<Void> createProduct(
        @Header("Authorization") String authHeader,
        @Header("Prefer") String prefer,
        @Body ProductRequest request
    );

    @PATCH("rest/v1/products")
    Call<Void> updateProduct(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body ProductRequest request
    );

    @DELETE("rest/v1/products")
    Call<Void> deleteProduct(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter
    );

    // ============================
    // WISHLIST API
    // ============================
    @GET("rest/v1/wishlists")
    Call<List<WishlistItem>> getWishlists(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("user_id") String userIdFilter,
        @Query("order") String order
    );

    @POST("rest/v1/wishlists")
    Call<Void> addToWishlist(
        @Header("Authorization") String authHeader,
        @Header("Prefer") String prefer,
        @Body WishlistRequest request
    );

    @DELETE("rest/v1/wishlists")
    Call<Void> removeFromWishlist(
        @Header("Authorization") String authHeader,
        @Query("user_id") String userIdFilter,
        @Query("product_id") String productIdFilter
    );

    // ============================
    // CART API
    // ============================
    @GET("rest/v1/cart_items")
    Call<List<CartItem>> getCartItems(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("user_id") String userIdFilter,
        @Query("order") String order
    );

    @DELETE("rest/v1/cart_items")
    Call<Void> removeFromCart(
        @Header("Authorization") String authHeader,
        @Query("user_id") String userIdFilter,
        @Query("product_id") String productIdFilter
    );

    // RPC: Thêm vào giỏ hàng (tự động tăng số lượng nếu đã có)
    @POST("rest/v1/rpc/add_to_cart")
    Call<List<CartItem>> addToCart(
        @Header("Authorization") String authHeader,
        @Body com.google.gson.JsonObject requestBody
    );

    // RPC: Thay đổi số lượng giỏ hàng
    @POST("rest/v1/rpc/set_cart_quantity")
    Call<List<CartItem>> setCartQuantity(
        @Header("Authorization") String authHeader,
        @Body com.google.gson.JsonObject requestBody
    );

    // ============================
    // ORDER API
    // ============================
    @GET("rest/v1/orders")
    Call<List<Order>> getOrders(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("user_id") String userIdFilter,
        @Query("order") String order
    );

    @GET("rest/v1/orders")
    Call<List<Order>> getOrderById(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("id") String idFilter
    );

    @GET("rest/v1/order_items")
    Call<List<OrderItem>> getOrderItems(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order_id") String orderIdFilter,
        @Query("order") String order
    );

    // RPC: Checkout COD
    @POST("rest/v1/rpc/checkout_cod")
    Call<List<CheckoutResponse>> checkoutCod(
        @Header("Authorization") String authHeader,
        @Body CheckoutRequest request
    );

    // Admin: Lấy tất cả orders (không filter user_id)
    @GET("rest/v1/orders")
    Call<List<Order>> getAllOrders(
        @Header("Authorization") String authHeader,
        @Query("select") String selectFields,
        @Query("order") String order
    );

    // Admin: Cập nhật status của order
    @PATCH("rest/v1/orders")
    Call<Void> updateOrderStatus(
        @Header("Authorization") String authHeader,
        @Query("id") String idFilter,
        @Body com.google.gson.JsonObject updates
    );
}
