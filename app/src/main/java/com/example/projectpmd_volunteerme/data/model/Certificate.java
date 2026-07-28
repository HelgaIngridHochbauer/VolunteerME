package com.example.projectpmd_volunteerme.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.TypeConverters;

import com.example.projectpmd_volunteerme.data.db.DateConverter;

import java.util.Date;

/**
 * Entity representing a volunteer certificate in the application
 */
@Entity(
    tableName = "certificates",
    foreignKeys = {
        @ForeignKey(
            entity = Volunteer.class,
            parentColumns = "id",
            childColumns = "volunteer_id",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = VolunteeringActivity.class,
            parentColumns = "id",
            childColumns = "activity_id",
            onDelete = ForeignKey.SET_NULL
        ),
        @ForeignKey(
            entity = Organization.class,
            parentColumns = "id",
            childColumns = "organization_id",
            onDelete = ForeignKey.SET_NULL
        )
    }
)
@TypeConverters(DateConverter.class)
public class Certificate {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "volunteer_id")
    private int volunteerId;

    @ColumnInfo(name = "activity_id")
    private Integer activityId; // Can be null for manual certificates

    @ColumnInfo(name = "organization_id")
    private Integer organizationId; // Can be null for manual certificates

    @ColumnInfo(name = "certificate_title")
    private String certificateTitle;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "hours_completed")
    private int hoursCompleted;

    @ColumnInfo(name = "issue_date")
    private Date issueDate;

    @ColumnInfo(name = "skills")
    private String skills;

    @ColumnInfo(name = "organization_name")
    private String organizationName;

    @ColumnInfo(name = "organization_signature_path")
    private String organizationSignaturePath;

    @ColumnInfo(name = "volunteer_signature_path")
    private String volunteerSignaturePath;

    @ColumnInfo(name = "certificate_path")
    private String certificatePath;

    @ColumnInfo(name = "is_verified")
    private boolean isVerified;

    @ColumnInfo(name = "is_manual")
    private boolean isManual;
    
    @ColumnInfo(name = "verification_date")
    private Date verificationDate;

    @ColumnInfo(name = "supervisor_name")
    private String supervisorName;
    
    @ColumnInfo(name = "supervisor_contact")
    private String supervisorContact;
    
    @ColumnInfo(name = "supervisor_accepted")
    private boolean supervisorAccepted;

    // Constructors
    public Certificate() {
        // Required empty constructor for Room
    }

    // Constructor for automatically generated certificates
    public Certificate(int volunteerId, int activityId, int organizationId, String certificateTitle, 
                      String description, int hoursCompleted, Date issueDate, String skills) {
        this.volunteerId = volunteerId;
        this.activityId = activityId;
        this.organizationId = organizationId;
        this.certificateTitle = certificateTitle;
        this.description = description;
        this.hoursCompleted = hoursCompleted;
        this.issueDate = issueDate;
        this.skills = skills;
        this.isVerified = true;
        this.isManual = false;
        this.supervisorAccepted = true; // Auto-generated certificates are considered accepted
    }

    // Constructor for manually added certificates
    public Certificate(int volunteerId, String certificateTitle, String description, int hoursCompleted, 
                      Date issueDate, String skills, String organizationName, 
                      String supervisorName, String supervisorContact, boolean supervisorAccepted) {
        this.volunteerId = volunteerId;
        this.certificateTitle = certificateTitle;
        this.description = description;
        this.hoursCompleted = hoursCompleted;
        this.issueDate = issueDate;
        this.skills = skills;
        this.organizationName = organizationName;
        this.supervisorName = supervisorName;
        this.supervisorContact = supervisorContact;
        this.supervisorAccepted = supervisorAccepted;
        this.isVerified = false;
        this.isManual = true;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(int volunteerId) {
        this.volunteerId = volunteerId;
    }

    public Integer getActivityId() {
        return activityId;
    }

    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    public Integer getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Integer organizationId) {
        this.organizationId = organizationId;
    }

    public String getCertificateTitle() {
        return certificateTitle;
    }

    public void setCertificateTitle(String certificateTitle) {
        this.certificateTitle = certificateTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getHoursCompleted() {
        return hoursCompleted;
    }

    public void setHoursCompleted(int hoursCompleted) {
        this.hoursCompleted = hoursCompleted;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Date issueDate) {
        this.issueDate = issueDate;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOrganizationSignaturePath() {
        return organizationSignaturePath;
    }

    public void setOrganizationSignaturePath(String organizationSignaturePath) {
        this.organizationSignaturePath = organizationSignaturePath;
    }

    public String getVolunteerSignaturePath() {
        return volunteerSignaturePath;
    }

    public void setVolunteerSignaturePath(String volunteerSignaturePath) {
        this.volunteerSignaturePath = volunteerSignaturePath;
    }

    public String getCertificatePath() {
        return certificatePath;
    }

    public void setCertificatePath(String certificatePath) {
        this.certificatePath = certificatePath;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        this.isVerified = verified;
        if (verified) {
            this.verificationDate = new Date();
        }
    }

    public boolean isManual() {
        return isManual;
    }

    public void setManual(boolean manual) {
        this.isManual = manual;
    }
    
    public Date getVerificationDate() {
        return verificationDate;
    }
    
    public void setVerificationDate(Date verificationDate) {
        this.verificationDate = verificationDate;
    }

    public String getSupervisorName() {
        return supervisorName;
    }
    
    public void setSupervisorName(String supervisorName) {
        this.supervisorName = supervisorName;
    }
    
    public String getSupervisorContact() {
        return supervisorContact;
    }
    
    public void setSupervisorContact(String supervisorContact) {
        this.supervisorContact = supervisorContact;
    }
    
    public boolean isSupervisorAccepted() {
        return supervisorAccepted;
    }
    
    public void setSupervisorAccepted(boolean supervisorAccepted) {
        this.supervisorAccepted = supervisorAccepted;
    }

    /**
     * Verify a manually added certificate
     */
    public void verify() {
        this.isVerified = true;
        this.verificationDate = new Date();
    }
} 