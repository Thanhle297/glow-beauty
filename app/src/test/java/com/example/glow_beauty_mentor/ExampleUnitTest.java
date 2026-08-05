package com.example.glow_beauty_mentor;

import com.example.glow_beauty_mentor.Models.Product;
import com.example.glow_beauty_mentor.Models.request.ProductRequest;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class ExampleUnitTest {

    private final Gson gson = new Gson();

    @Test
    public void productResponse_anhXaDungSchemaVaQuanHe() {
        String json = "{"
                + "\"id\":1,"
                + "\"name\":\"Sữa rửa mặt\","
                + "\"price\":249000,"
                + "\"original_price\":299000,"
                + "\"thumbnail_url\":\"https://example.com/product.jpg\","
                + "\"category_id\":2,"
                + "\"brand_id\":3,"
                + "\"skin_type\":\"oily\","
                + "\"category\":{\"id\":2,\"name\":\"Chăm sóc da\",\"slug\":\"skincare\"},"
                + "\"brand\":{\"id\":3,\"name\":\"Glow Lab\",\"slug\":\"glow-lab\"}"
                + "}";

        Product product = gson.fromJson(json, Product.class);

        assertEquals(1, product.getId());
        assertEquals("https://example.com/product.jpg", product.getThumbnailUrl());
        assertEquals(Integer.valueOf(2), product.getCategoryId());
        assertEquals(Integer.valueOf(3), product.getBrandId());
        assertEquals("Chăm sóc da", product.getCategoryName());
        assertEquals("Glow Lab", product.getBrandName());
        assertEquals("oily", product.getSkinType());
    }

    @Test
    public void productRequest_chiGuiTenCotTheoSchemaHienTai() {
        ProductRequest request = new ProductRequest();
        request.setName("Sữa rửa mặt");
        request.setPrice(249000.0);
        request.setOriginalPrice(299000.0);
        request.setThumbnailUrl("https://example.com/product.jpg");
        request.setCategoryId(2);
        request.setBrandId(3);
        request.setSkinType("oily");

        JsonObject json = gson.toJsonTree(request).getAsJsonObject();

        assertEquals("https://example.com/product.jpg", json.get("thumbnail_url").getAsString());
        assertEquals(2, json.get("category_id").getAsInt());
        assertEquals(3, json.get("brand_id").getAsInt());
        assertEquals("oily", json.get("skin_type").getAsString());
        assertFalse(json.has("image_url"));
        assertFalse(json.has("category"));
        assertFalse(json.has("brand"));
    }
}
