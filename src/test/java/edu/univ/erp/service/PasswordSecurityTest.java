package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Password and Auth Separation Tests")
public class PasswordSecurityTest extends BaseERPTest {

    @Test
    @Order(17)
    @DisplayName("E1: Passwords are hashed in Auth DB")
    public void testPasswordsAreHashed() throws SQLException {
        //test passwords stored hashed in Auth DB
        System.out.println("\nTest E1: Password Hashing");
        String query = "SELECT password_hash FROM users_auth WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, ADMIN_USER);
            ResultSet rs = stmt.executeQuery();
            assertTrue(rs.next(), "User should exist");
            String hash = rs.getString("password_hash");
            assertNotNull(hash, "Password hash should exist");
            assertNotEquals(ADMIN_PASS, hash, "Hash should not equal plain password");
            assertTrue(hash.length() > 20, "Hash should be long");
            System.out.println("- PASSED Passwords are properly hashed");
        }
    }

    @Test
    @Order(18)
    @DisplayName("E2: ERP DB does not contain passwords")
    public void testERPDBNoPasswords() throws SQLException {
        //test ERP DB does not store passwords
        System.out.println("\nTest E2: ERP DB Has No Passwords");
        String query = "SHOW COLUMNS FROM students";
        try (Statement stmt = erpConnection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            boolean hasPasswordColumn = false;
            while (rs.next()) {
                if (rs.getString("Field").toLowerCase().contains("password")) hasPasswordColumn = true;
            }
            assertFalse(hasPasswordColumn, "Students table should not have password column");
            System.out.println("- PASSED ERP DB has no password columns");
        }
    }

    @Test
    @Order(19)
    @DisplayName("E3: Login uses Auth DB, profile from ERP DB")
    public void testLoginUsesAuthThenERP() {
        //test login fetches Auth then ERP profile
        System.out.println("\n--- Test E3: Auth-ERP Separation ---");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        assertNotNull(student, "Login should succeed");
        assertNotNull(student.getUserId(), "Should have user_id from Auth DB");
        assertNotNull(student.getFullName(), "Should have full_name from ERP DB");
        System.out.println("- PASSED Login correctly uses Auth DB then fetches profile from ERP DB");
        authService.logout();
    }

    @Test
    @Order(28)
    @DisplayName("H1: Passwords never stored in plain text")
    public void testPasswordsNeverPlainText() throws SQLException {
        //test all password hashes never store plain text
        System.out.println("\nTest H1: Password Security");
        String query = "SELECT username, password_hash FROM users_auth LIMIT 10";
        try (Statement stmt = authConnection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                String hash = rs.getString("password_hash");
                assertNotNull(hash, "Hash should not be null");
                assertNotEquals("admin123", hash, "Should not store admin123 in plain");
                assertNotEquals("inst123", hash, "Should not store inst123 in plain");
                assertNotEquals("stu123", hash, "Should not store stu123 in plain");
                assertTrue(hash.length() >= 32, "Hash should be long (>=32 chars)");
            }
            System.out.println("- PASSED All passwords properly hashed, never plain text");
        }
    }

    @Test
    @Order(29)
    @DisplayName("H2: Failed login attempts tracked")
    public void testFailedLoginAttemptsTracked() throws SQLException {
        //test failed login attempts increment
        System.out.println("\nTest H2: Failed Login Tracking");
        String testUser = "admin1";
        resetFailedAttempts(testUser);
        int initialCount = getFailedAttempts(testUser);
        authService.login(testUser, "wrongpassword");
        int afterCount = getFailedAttempts(testUser);
        assertTrue(afterCount > initialCount, "Failed attempts should increase");
        System.out.println("- PASSED Failed login attempts properly tracked");
        resetFailedAttempts(testUser);
    }

    @Test
    @Order(30)
    @DisplayName("H3: Account locks after max failed attempts")
    public void testAccountLockAfterMaxAttempts() throws SQLException {
        //test account locks after exceeding failed attempts
        System.out.println("\nTest H3: Account Lock After Max Attempts");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        String tempUser = "templock" + System.currentTimeMillis();
        adminService.createUser(tempUser, "pass123", "STUDENT", "Temp User", "CS", new java.sql.Date(System.currentTimeMillis()));
        authService.logout();
        for (int i = 0; i < 6; i++) authService.login(tempUser, "wrongpass");
        String status = getUserStatus(tempUser);
        assertEquals("LOCKED", status, "Account should be LOCKED after max attempts");
        System.out.println("- PASSED Account correctly locked after max failed attempts");
        admin = authService.login(ADMIN_USER, ADMIN_PASS);
        int tempUserId = getUserIdFromUsername(tempUser);
        adminService.deleteUser(tempUserId, tempUser, "STUDENT");
        authService.logout();
    }
}
