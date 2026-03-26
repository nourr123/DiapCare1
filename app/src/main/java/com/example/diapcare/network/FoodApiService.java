package com.example.diapcare.network;

import com.example.diapcare.models.FoodResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FoodApiService {

    @GET("cgi/search.pl")
    Call<FoodResponse> searchProducts(
            @Query("search_terms") String query,
            @Query("search_simple") int searchSimple,
            @Query("action") String action,
            @Query("json") int json,
            @Query("fields") String fields,
            @Query("page_size") int pageSize
    );
}