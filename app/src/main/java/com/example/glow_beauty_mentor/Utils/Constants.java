package com.example.glow_beauty_mentor.Utils;

public class Constants {
    public static final String SUPABASE_URL = "https://luspondhsaurtfkeiqkc.supabase.co/";
    public static final String API_KEY =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imx1c3BvbmRoc2F1cnRma2VpcWtjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODM3ODkyMDAsImV4cCI6MjA5OTM2NTIwMH0.FFaoM71w9nzLHfCkGnHEeyXJiVhgYWAuFN6MXdf2OiY";

    // Các quan hệ được ánh xạ bằng alias trong response PostgREST.
    public static final String PRODUCT_SELECT_WITH_RELATIONS =
            "*,category:categories(id,name,slug),brand:brands(id,name,slug)";

    public static final String SKIN_TYPE_ALL = "all";
    public static final String SKIN_TYPE_OILY = "oily";
    public static final String SKIN_TYPE_DRY = "dry";
    public static final String SKIN_TYPE_COMBINATION = "combination";
    public static final String SKIN_TYPE_SENSITIVE = "sensitive";

    private Constants() {
        // Không cho phép khởi tạo lớp chỉ chứa hằng số.
    }
}