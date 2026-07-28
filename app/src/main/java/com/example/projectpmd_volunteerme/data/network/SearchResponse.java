package com.example.projectpmd_volunteerme.data.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response model for Google Custom Search API
 */
public class SearchResponse {
    
    @SerializedName("items")
    private List<SearchItem> items;
    
    public List<SearchItem> getItems() {
        return items;
    }
    
    /**
     * Individual search result item
     */
    public static class SearchItem {
        @SerializedName("title")
        private String title;
        
        @SerializedName("link")
        private String link;
        
        @SerializedName("snippet")
        private String snippet;
        
        public String getTitle() {
            return title;
        }
        
        public String getLink() {
            return link;
        }
        
        public String getSnippet() {
            return snippet;
        }
    }
} 