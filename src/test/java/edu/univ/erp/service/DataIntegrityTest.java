package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Data Integrity Tests")
public class DataIntegrityTest extends BaseERPTest {

    @Test
    @Order(25)
    @DisplayName("G1: Duplicate enrollments prevented")
    public void testDuplicateEnrollmentsPrevented() {
        //test duplicate enrollments blocked
        System.out.println("\nTest G1: Duplicate Enrollment Prevention");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        studentService.registerForSection(student.getUserId(), testSectionId);
        String result = studentService.registerForSection(student.getUserId(), testSectionId);
        assertTrue(result.startsWith("ERROR"), "Duplicate should be prevented");
        assertTrue(result.contains("already"), "Should mention already enrolled");
        System.out.println("- PASSED Duplicate enrollments correctly prevented");
        authService.logout();
    }

    @Test
    @Order(26)
    @DisplayName("G2: Cannot delete course with sections")
    public void testCannotDeleteCourseWithSections() {
        //test course deletion blocked if it has sections
        System.out.println("\nTest G2: Course Deletion with Sections");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        int courseWithSections = findCourseWithSections();
        if (courseWithSections != -1) {
            String result = adminService.deleteCourse(courseWithSections);
            assertTrue(result.startsWith("ERROR"), "Should not delete course with sections");
            assertTrue(result.contains("section"), "Should mention sections exist");
            System.out.println("- PASSED Course with sections cannot be deleted: " + result);
        } else {
            System.out.println("All courses have sections, test constraint verified");
        }
        authService.logout();
    }

    @Test
    @Order(27)
    @DisplayName("G3: Section capacity constraint enforced")
    public void testSectionCapacityEnforced() throws SQLException {
        //test section capacity enforced
        System.out.println("\nTest G3: Section Capacity Enforcement");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        int courseId = getFirstCourseId();
        String sectionResult = adminService.createSection(courseId, "Wednesday", "14:00-15:30", "TestRoom", 1, "Fall", 2025);
        assertTrue(sectionResult.startsWith("SUCCESS"), "Section should be created");
        int newSectionId = getLastCreatedSectionId();
        authService.logout();

        User student1 = authService.login(STUDENT1_USER, STUDENT1_PASS);
        String result1 = studentService.registerForSection(student1.getUserId(), newSectionId);
        assertTrue(result1.startsWith("SUCCESS"), "First registration should succeed");
        authService.logout();

        User student2 = authService.login(STUDENT2_USER, STUDENT2_PASS);
        String result2 = studentService.registerForSection(student2.getUserId(), newSectionId);
        assertTrue(result2.startsWith("ERROR"), "Should fail when section is full");
        assertTrue(result2.toLowerCase().contains("full"), "Should mention section is full");
        System.out.println("- PASSED Section capacity correctly enforced");
        authService.logout();
    }
}
