package edu.univ.erp.service;
import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Admin Service Tests")
public class AdminServiceTest extends BaseERPTest {

    //test if admin can create a new student
    @Test
    @Order(14)
    @DisplayName("D1: Admin can create new student user")
    public void testAdminCreateStudent() throws SQLException {
        System.out.println("\n--- Test D1: Create Student User ---");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        //create unique username so tests don't clash
        String testUsername = "teststudent" + System.currentTimeMillis();
        //create student user
        String result = adminService.createUser(testUsername, "password123", "STUDENT", "Test Student", "Computer Science", new java.sql.Date(System.currentTimeMillis()));
        //check creation worked
        assertTrue(result.startsWith("SUCCESS"), "Student creation should succeed: " + result);
        //check user exists in auth db
        boolean existsInAuth = userExistsInAuthDB(testUsername);
        assertTrue(existsInAuth, "User should exist in Auth DB");
        //check student profile exists in erp db
        int userId = getUserIdFromUsername(testUsername);
        boolean existsInERP = studentExistsInERPDB(userId);
        assertTrue(existsInERP, "Student profile should exist in ERP DB");
        System.out.println("- PASSED Student created in both databases");
        //cleanup after test
        adminService.deleteUser(userId, testUsername, "STUDENT");
        authService.logout();
    }

    //test if admin can create course + section
    @Test
    @Order(15)
    @DisplayName("D2: Admin can create course and section")
    public void testAdminCreateCourseAndSection() {
        System.out.println("\nTest D2: Create Course and Section");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        //create random course code
        String courseCode = "TEST" + (System.currentTimeMillis() % 1000);
        //create course
        String courseResult = adminService.createCourse(courseCode, "Test Course", 3, "Computer Science");
        assertTrue(courseResult.startsWith("SUCCESS"), "Course creation should succeed: " + courseResult);
        System.out.println("- PASSED Course created");
        //get course ID
        int courseId = getCourseId(courseCode);
        assertNotEquals(-1, courseId, "Should retrieve course ID");
        //create section
        String sectionResult = adminService.createSection(courseId, "Monday", "09:00-10:30", "Room 101", 30, "Fall", 2025);
        assertTrue(sectionResult.startsWith("SUCCESS"), "Section creation should succeed: " + sectionResult);
        System.out.println("- PASSED Section created");
        authService.logout();
    }

    //test if admin can toggle maintenance mode
    @Test
    @Order(16)
    @DisplayName("D3: Admin can toggle maintenance mode")
    public void testAdminToggleMaintenanceMode() {
        System.out.println("\nest D3: Toggle Maintenance Mode");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        //turn ON or OFF
        boolean initialState = adminService.isMaintenanceMode();
        boolean toggled = adminService.toggleMaintenanceMode();
        assertTrue(toggled, "Toggle should succeed");
        boolean newState = adminService.isMaintenanceMode();
        assertNotEquals(initialState, newState, "State should change");
        System.out.println("- PASSED Maintenance mode toggled to: " + (newState ? "ON" : "OFF"));
        //verify student operations blocked when ON
        if (newState) {
            User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
            int testSectionId = findAvailableSection();
            String result = studentService.registerForSection(student.getUserId(), testSectionId);
            assertTrue(result.contains("maintenance"), "Student registration should be blocked");
            System.out.println("- PASSED Student operations blocked during maintenance");
            authService.logout();
        }
        //restore previous state
        if (initialState != newState) {
            adminService.toggleMaintenanceMode();
        }
        authService.logout();
    }
}
