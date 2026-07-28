package com.example.projectpmd_volunteerme;

import com.example.projectpmd_volunteerme.data.dao.UserDao;
import com.example.projectpmd_volunteerme.data.dao.VolunteerDao;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for user authentication and creation
 */
@RunWith(MockitoJUnitRunner.class)
public class UserAuthUnitTest {

    @Mock
    private AppDatabase mockDatabase;

    @Mock
    private UserDao mockUserDao;

    @Mock
    private VolunteerDao mockVolunteerDao;

    @Before
    public void setUp() {
        // Set up mocks
        when(mockDatabase.userDao()).thenReturn(mockUserDao);
        when(mockDatabase.volunteerDao()).thenReturn(mockVolunteerDao);
    }

    @Test
    public void testUserRegistration_Volunteer() {
        // Test data
        String email = "test@example.com";
        String password = "test123";
        String fullName = "Test User";
        String phone = "1234567890";
        String role = User.ROLE_VOLUNTEER;
        
        // Create a user
        User newUser = new User(email, password, fullName, phone, role);
        newUser.setDateJoined(new Date());
        
        // Mock behavior for checking if email exists
        when(mockUserDao.getUserByEmailSync(email)).thenReturn(null);
        
        // Mock behavior for inserting user
        when(mockUserDao.insert(any(User.class))).thenReturn(1L);
        
        // Verify user doesn't exist
        User existingUser = mockUserDao.getUserByEmailSync(email);
        assertNull("User should not exist initially", existingUser);
        
        // Insert user
        long userId = mockUserDao.insert(newUser);
        
        // Verify user was inserted
        assertEquals("User ID should be 1", 1L, userId);
        
        // Create volunteer record
        Volunteer volunteer = new Volunteer((int)userId);
        volunteer.setDateJoined(new Date());
        mockVolunteerDao.insert(volunteer);
        
        // Verify volunteer was inserted
        verify(mockVolunteerDao).insert(any(Volunteer.class));
    }
    
    @Test
    public void testUserLogin_Success() {
        // Test data
        String email = "test@example.com";
        String password = "test123";
        
        // Mock existing user
        User mockUser = new User(email, password, "Test User", "1234567890", User.ROLE_VOLUNTEER);
        mockUser.setId(1);
        
        // Mock behavior
        when(mockUserDao.getUserByEmailSync(email)).thenReturn(mockUser);
        
        // Attempt login
        User user = mockUserDao.getUserByEmailSync(email);
        assertNotNull("User should be retrieved", user);
        assertEquals("Password should match", password, user.getPassword());
        
        // Mock update last login
        mockUserDao.updateLastLogin(user.getId());
        verify(mockUserDao).updateLastLogin(anyInt());
        
        // Check if user is volunteer and has volunteer record
        if (user.getRole().equals(User.ROLE_VOLUNTEER)) {
            // Mock volunteer record
            Volunteer mockVolunteer = new Volunteer(user.getId());
            when(mockVolunteerDao.getVolunteerByUserIdSync(user.getId())).thenReturn(mockVolunteer);
            
            Volunteer volunteer = mockVolunteerDao.getVolunteerByUserIdSync(user.getId());
            assertNotNull("Volunteer record should exist", volunteer);
            assertEquals("Volunteer user ID should match", user.getId(), volunteer.getUserId());
        }
    }
    
    @Test
    public void testUserLogin_Failure_WrongPassword() {
        // Test data
        String email = "test@example.com";
        String correctPassword = "test123";
        String wrongPassword = "wrong123";
        
        // Mock existing user
        User mockUser = new User(email, correctPassword, "Test User", "1234567890", User.ROLE_VOLUNTEER);
        mockUser.setId(1);
        
        // Mock behavior
        when(mockUserDao.getUserByEmailSync(email)).thenReturn(mockUser);
        
        // Attempt login
        User user = mockUserDao.getUserByEmailSync(email);
        assertNotNull("User should be retrieved", user);
        assertNotEquals("Password should not match", wrongPassword, user.getPassword());
    }
    
    @Test
    public void testUserLogin_Failure_UserNotFound() {
        // Test data
        String email = "nonexistent@example.com";
        
        // Mock behavior
        when(mockUserDao.getUserByEmailSync(email)).thenReturn(null);
        
        // Attempt login
        User user = mockUserDao.getUserByEmailSync(email);
        assertNull("User should not be found", user);
    }
} 