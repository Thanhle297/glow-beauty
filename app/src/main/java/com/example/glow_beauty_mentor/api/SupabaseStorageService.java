package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Models.response.UploadResponse;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface SupabaseStorageService {
    
    // Tải ảnh trực tiếp lên Storage dưới dạng nhị phân (Binary stream)
    @POST("storage/v1/object/{bucket}/{path}")
    Call<UploadResponse> uploadAvatar(
        @Header("Authorization") String authHeader, // Bearer <user_token>
        @Header("x-upsert") String upsert,          // Header "true" để ghi đè file cũ nếu đã tồn tại
        @Header("cache-control") String cacheControl,// Thiết lập Cache-Control cho file
        @Path("bucket") String bucket,              // "avatars"
        @Path(value = "path", encoded = true) String path, // Giữ nguyên dấu '/' trong đường dẫn file
        @Body RequestBody file                      // Nội dung file dạng nhị phân
    );
}
