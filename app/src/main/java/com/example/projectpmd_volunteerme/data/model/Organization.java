package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.TypeConverters;
import androidx.room.Index;

import com.example.projectpmd_volunteerme.data.db.DateConverter;

import java.util.Date;

/**
 * Entity representing an organization in the application
 */
@Entity(
    tableName = "organizations",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "id",
            childColumns = "user_id",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index(value = {"user_id"}, unique = true)
    }
)
@TypeConverters(DateConverter.class)
public class Organization {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "address")
    private String address;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "website")
    private String website;

    @ColumnInfo(name = "logo_path")
    private String logoPath;

    @ColumnInfo(name = "image_path")
    private String imagePath;

    @ColumnInfo(name = "verified")
    private boolean verified;

    @ColumnInfo(name = "verification_document_path")
    private String verificationDocumentPath;

    @ColumnInfo(name = "date_joined")
    private Date dateJoined;
    
    @ColumnInfo(name = "organization_type")
    private String organizationType;
    
    @ColumnInfo(name = "focus_areas")
    private String focusAreas;
    
    @ColumnInfo(name = "social_media")
    private String socialMedia;
    
    @ColumnInfo(name = "tax_id")
    private String taxId;
    
    @ColumnInfo(name = "mission_statement")
    private String missionStatement;

    // Constructors
    public Organization() {
        // Required empty constructor for Room
        this.dateJoined = new Date();
        this.verified = false;
    }

    public Organization(long userId, String name, String address) {
        this.userId = userId;
        this.name = name;
        this.address = address;
        this.dateJoined = new Date();
        this.verified = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    
    public long getUserId() {
        return userId;
    }
    
    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = logoPath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    
    public String getVerificationDocumentPath() {
        return verificationDocumentPath;
    }
    
    public void setVerificationDocumentPath(String verificationDocumentPath) {
        this.verificationDocumentPath = verificationDocumentPath;
    }

    public Date getDateJoined() {
        return dateJoined;
    }

    public void setDateJoined(Date dateJoined) {
        this.dateJoined = dateJoined;
    }
    
    public String getOrganizationType() {
        return organizationType;
    }
    
    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }
    
    public String getFocusAreas() {
        return focusAreas;
    }
    
    public void setFocusAreas(String focusAreas) {
        this.focusAreas = focusAreas;
    }
    
    public String getSocialMedia() {
        return socialMedia;
    }
    
    public void setSocialMedia(String socialMedia) {
        this.socialMedia = socialMedia;
    }
    
    public String getTaxId() {
        return taxId;
    }
    
    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }
    
    public String getMissionStatement() {
        return missionStatement;
    }
    
    public void setMissionStatement(String missionStatement) {
        this.missionStatement = missionStatement;
    }
} 