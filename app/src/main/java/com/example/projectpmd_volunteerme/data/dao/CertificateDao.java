package com.example.projectpmd_volunteerme.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.projectpmd_volunteerme.data.model.Certificate;

import java.util.List;

@Dao
public interface CertificateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Certificate certificate);

    @Update
    void update(Certificate certificate);

    @Delete
    void delete(Certificate certificate);

    @Query("SELECT * FROM certificates WHERE id = :id")
    LiveData<Certificate> getCertificateById(int id);

    @Query("SELECT * FROM certificates WHERE id = :id")
    Certificate getCertificateByIdSync(int id);

    @Query("SELECT * FROM certificates WHERE volunteer_id = :volunteerId")
    LiveData<List<Certificate>> getCertificatesByVolunteer(int volunteerId);

    @Query("SELECT * FROM certificates WHERE activity_id = :activityId")
    LiveData<List<Certificate>> getCertificatesByActivity(int activityId);

    @Query("SELECT * FROM certificates WHERE organization_id = :organizationId")
    LiveData<List<Certificate>> getCertificatesByOrganization(int organizationId);

    @Query("SELECT * FROM certificates WHERE volunteer_id = :volunteerId AND is_verified = 1")
    LiveData<List<Certificate>> getVerifiedCertificatesByVolunteer(int volunteerId);

    @Query("SELECT * FROM certificates WHERE volunteer_id = :volunteerId AND is_manual = 1")
    LiveData<List<Certificate>> getManualCertificatesByVolunteer(int volunteerId);

    @Query("SELECT * FROM certificates WHERE volunteer_id = :volunteerId AND is_manual = 0")
    LiveData<List<Certificate>> getAutomaticCertificatesByVolunteer(int volunteerId);

    @Query("UPDATE certificates SET is_verified = 1, verification_date = CURRENT_TIMESTAMP WHERE id = :certificateId")
    void verifyCertificate(int certificateId);

    @Query("UPDATE certificates SET certificate_path = :path WHERE id = :certificateId")
    void updateCertificatePath(int certificateId, String path);

    @Query("UPDATE certificates SET organization_signature_path = :path WHERE id = :certificateId")
    void updateOrgSignaturePath(int certificateId, String path);

    @Query("UPDATE certificates SET volunteer_signature_path = :path WHERE id = :certificateId")
    void updateVolunteerSignaturePath(int certificateId, String path);

    @Query("SELECT SUM(hours_completed) FROM certificates WHERE volunteer_id = :volunteerId AND is_verified = 1")
    int getTotalVerifiedHours(int volunteerId);

    @Query("SELECT COUNT(*) FROM certificates WHERE volunteer_id = :volunteerId AND is_verified = 1")
    int getVerifiedCertificatesCount(int volunteerId);
    
    @Query("SELECT * FROM certificates INNER JOIN volunteers ON certificates.volunteer_id = volunteers.id " +
           "WHERE volunteers.user_id = :userId")
    LiveData<List<Certificate>> getCertificatesByUserIdSync(int userId);
    
    @Query("SELECT COUNT(*) FROM certificates c " +
           "INNER JOIN volunteers v ON c.volunteer_id = v.id " +
           "WHERE v.user_id = :userId AND c.is_verified = 1")
    int getVerifiedCertificatesCountByUserId(int userId);
    
    @Query("SELECT c.* FROM certificates c " +
           "INNER JOIN volunteers v ON c.volunteer_id = v.id " +
           "WHERE v.skills LIKE '%' || :skill || '%' AND c.is_verified = 1")
    LiveData<List<Certificate>> getCertificatesBySkill(String skill);

    @Query("SELECT * FROM certificates WHERE volunteer_id = :volunteerId")
    List<Certificate> getCertificatesForUserSync(int volunteerId);
} 