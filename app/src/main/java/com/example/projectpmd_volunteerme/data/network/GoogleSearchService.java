package com.example.projectpmd_volunteerme.data.network;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Retrofit interface for Google Custom Search API
 */
public interface GoogleSearchService {

    @GET("customsearch/v1")
    Call<SearchResponse> searchVolunteerActivities(
            @Query("key") String apiKey,
            @Query("cx") String searchEngineId,
            @Query("q") String query,
            @Query("num") int numResults
    );
} 