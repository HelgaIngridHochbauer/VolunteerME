package com.example.projectpmd_volunteerme;

import com.example.projectpmd_volunteerme.data.model.User;
import com.example.projectpmd_volunteerme.data.model.Volunteer;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for user authentication and creation
 */
public class UserAuthTest {

    @Test
    public void testPasswordValidation() {
        // Test data
        String validPassword = "Password123";
        String shortPassword = "Pass1";
        String noDigitPassword = "Password";
        String noLetterPassword = "12345678";
        
        // Test password validation
        assertTrue("Valid password should pass validation", isValidPassword(validPassword));
        assertFalse("Short password should fail validation", isValidPassword(shortPassword));
        assertFalse("Password without digits should fail validation", isValidPassword(noDigitPassword));
        assertFalse("Password without letters should fail validation", isValidPassword(noLetterPassword));
    }
    
    @Test
    public void testEmailValidation() {
        // Test data
        String validEmail = "test@example.com";
        String invalidEmail1 = "test@example";
        String invalidEmail2 = "test.example.com";
        String invalidEmail3 = "@example.com";
        
        // Test email validation
        assertTrue("Valid email should pass validation", isValidEmail(validEmail));
        assertFalse("Email without complete domain should fail validation", isValidEmail(invalidEmail1));
        assertFalse("Email without @ should fail validation", isValidEmail(invalidEmail2));
        assertFalse("Email without local part should fail validation", isValidEmail(invalidEmail3));
    }
    
    @Test
    public void testUserAndVolunteerCreation() {
        // Create user
        User user = new User("test@example.com", "Password123", "Test User", "123-456-7890", User.ROLE_VOLUNTEER);
        user.setId(1);
        
        // Verify user properties
        assertEquals("Email should match", "test@example.com", user.getEmail());
        assertEquals("Password should match", "Password123", user.getPassword());
        assertEquals("Name should match", "Test User", user.getFullName());
        assertEquals("Phone should match", "123-456-7890", user.getPhone());
        assertEquals("Role should match", User.ROLE_VOLUNTEER, user.getRole());
        
        // Create volunteer associated with user
        Volunteer volunteer = new Volunteer(user.getId());
        volunteer.setBio("This is a test bio");
        volunteer.setXpPoints(250);
        volunteer.setTotalHours(45);
        
        // Verify volunteer properties
        assertEquals("User ID should match", user.getId(), volunteer.getUserId());
        assertEquals("Bio should match", "This is a test bio", volunteer.getBio());
        assertEquals("XP points should match", 250, volunteer.getXpPoints());
        assertEquals("Bamboo level should be 2 based on XP points", 2, volunteer.getBambooLevel());
        assertEquals("Total hours should match", 45, volunteer.getTotalHours());
    }
    
    // Method to validate password
    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        boolean hasLetter = false;
        boolean hasDigit = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
            
            if (hasLetter && hasDigit) {
                return true;
            }
        }
        
        return false;
    }
    
    // Method to validate email
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        
        // Simple email validation
        return email.matches("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    }
} 