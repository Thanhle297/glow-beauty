package com.example.glow_beauty_mentor.api;

import com.example.glow_beauty_mentor.Utils.Constants;

import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {

            // 1. Logging — xem request/response trong Logcat
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            // 2. Interceptor tự thêm headers cho MỌI request (tránh ghi đè nếu đã có Authorization/Content-Type)
            Interceptor headerInterceptor = chain -> {
                Request original = chain.request();
                Request.Builder builder = original.newBuilder()
                        .header("apikey", Constants.API_KEY);

                // Chỉ thêm Content-Type: application/json nếu request chưa có Content-Type trong Header hoặc RequestBody
                if (original.header("Content-Type") == null && original.body() == null) {
                    builder.header("Content-Type", "application/json");
                }

                // Chỉ thêm Authorization mặc định nếu request chưa có Authorization của riêng user
                if (original.header("Authorization") == null) {
                    builder.header("Authorization", "Bearer " + Constants.API_KEY);
                }

                return chain.proceed(builder.build());
            };

            // 3. OkHttpClient với timeout + interceptors
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(headerInterceptor)
                    .addInterceptor(logging)
                    .build();

            // 4. Retrofit instance
            retrofit = new Retrofit.Builder()
                    .baseUrl(Constants.SUPABASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
