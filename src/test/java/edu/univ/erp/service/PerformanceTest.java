package edu.univ.erp.service;

import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.domain.User;
import edu.univ.erp.util.ConfigManager;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Performance Tests")
public class PerformanceTest extends BaseERPTest {

    @Test
    @Order(31)
    @DisplayName("I1: Catalog loads quickly with many sections")
    public void testCatalogPerformance() {
        //test catalog loads quickly
        System.out.println("\nTest I1: Catalog Performance");
        long startTime = System.currentTimeMillis();
        var sections = studentService.getAvailableSections();
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 5000, "Catalog should load in under 5 seconds, took: " + duration + "ms");
        System.out.println("- PASSED Catalog loaded " + sections.size() + " sections in " + duration + "ms");
    }

    @Test
    @Order(32)
    @DisplayName("I2: Grade computation is fast")
    public void testGradeComputationPerformance() throws SQLException {
        //test grade computation completes quickly
        System.out.println("\nTest I2: Grade Computation Performance");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        var sections = instructorService.getMySections(instructor.getUserId());
        if (!sections.isEmpty()) {
            int sectionId = (int) sections.get(0).get("section_id");
            var students = instructorService.getSectionStudents(instructor.getUserId(), sectionId);
            if (!students.isEmpty()) {
                int enrollmentId = (int) students.get(0).get("enrollment_id");
                instructorService.enterScores(instructor.getUserId(), enrollmentId, 85.0, 80.0, 90.0);
                long startTime = System.currentTimeMillis();
                instructorService.computeFinalGrade(instructor.getUserId(), enrollmentId);
                long duration = System.currentTimeMillis() - startTime;
                assertTrue(duration < 1000, "Grade computation should be under 1 second, took: " + duration + "ms");
                System.out.println("- PASSED Grade computed in " + duration + "ms");
            }
        }
        authService.logout();
    }

    @Test
    @Order(33)
    @DisplayName("I3: Application starts quickly")
    public void testApplicationStartup() {
        //test application startup time
        System.out.println("\nTest I3: Application Startup");
        long startTime = System.currentTimeMillis();
        ConfigManager config = ConfigManager.getInstance();
        assertNotNull(config, "Config should load");
        AuthService auth = new AuthService();
        assertNotNull(auth, "AuthService should initialize");
        StudentService student = new StudentService();
        assertNotNull(student, "StudentService should initialize");
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 3000, "App should start in under 3 seconds, took: " + duration + "ms");
        System.out.println("- PASSED Application started in " + duration + "ms");
    }
}
