package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.TypeConverters;

import com.example.projectpmd_volunteerme.data.db.DateConverter;

import java.util.Date;

/**
 * Entity representing a user for authentication in the application
 */
@Entity(tableName = "users")
@TypeConverters(DateConverter.class)
public class User {
    // Role constants
    public static final String ROLE_VOLUNTEER = "VOLUNTEER";
    public static final String ROLE_ORGANIZATION = "ORGANIZATION";
    public static final String ROLE_ADMIN = "ADMIN";
    
    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "password")
    private String password;

    @ColumnInfo(name = "full_name")
    private String fullName;

    @ColumnInfo(name = "phone")
    private String phone;
    
    @ColumnInfo(name = "role")
    private String role;

    @ColumnInfo(name = "date_joined")
    private Date dateJoined;
    
    @ColumnInfo(name = "last_login")
    private Date lastLogin;
    
    @ColumnInfo(name = "active")
    private boolean active;

    // Constructors
    public User() {
        // Required empty constructor for Room
        this.role = ROLE_VOLUNTEER; // Default role
        this.dateJoined = new Date();
        this.active = true;
    }

    public User(String email, String password, String fullName, String phone) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.role = ROLE_VOLUNTEER; // Default role
        this.dateJoined = new Date();
        this.active = true;
    }

    public User(String email, String password, String fullName, String phone, String role) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.dateJoined = new Date();
        this.active = true;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isOrganization() {
        return ROLE_ORGANIZATION.equals(role);
    }

    public boolean isVolunteer() {
        return ROLE_VOLUNTEER.equals(role);
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public Date getDateJoined() {
        return dateJoined;
    }

    public void setDateJoined(Date dateJoined) {
        this.dateJoined = dateJoined;
    }
    
    public Date getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(Date lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Update the last login time to now
     */
    public void updateLastLogin() {
        this.lastLogin = new Date();
    }
} 