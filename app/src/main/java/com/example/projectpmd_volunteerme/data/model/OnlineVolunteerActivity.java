package com.example.projectpmd_volunteerme.data.model;

/**
 * Model class representing an online volunteering activity found via search
 */
public class OnlineVolunteerActivity {
    private String title;
    private String link;
    private String snippet;
    private String location;
    
    public OnlineVolunteerActivity(String title, String link, String snippet, String location) {
        this.title = title;
        this.link = link;
        this.snippet = snippet;
        this.location = location;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getLink() {
        return link;
    }
    
    public void setLink(String link) {
        this.link = link;
    }
    
    public String getSnippet() {
        return snippet;
    }
    
    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
} 