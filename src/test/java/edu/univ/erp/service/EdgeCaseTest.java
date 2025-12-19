package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Edge Case and Negative Tests")
public class EdgeCaseTest extends BaseERPTest {

    @Test
    @Order(20)
    @DisplayName("F1: Cannot drop after deadline")
    public void testCannotDropAfterDeadline() throws SQLException {
        //test drop fails after deadline
        System.out.println("\nTest F1: Drop After Deadline");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        studentService.registerForSection(student.getUserId(), testSectionId);
        setDropDeadline(student.getUserId(), testSectionId, -1);
        String result = studentService.dropSection(student.getUserId(), testSectionId);
        assertTrue(result.startsWith("ERROR"), "Drop after deadline should fail");
        assertTrue(result.toLowerCase().contains("deadline"), "Error should mention deadline");
        System.out.println("- PASSED Drop after deadline correctly blocked: " + result);
        authService.logout();
    }

    @Test
    @Order(21)
    @DisplayName("F2: Capacity validation - negative values rejected")
    public void testNegativeCapacityRejected() {
        //test negative section capacity rejected
        System.out.println("\nTest F2: Negative Capacity Rejected");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        int courseId = getFirstCourseId();
        String result = adminService.createSection(courseId, "Tuesday", "10:00-11:30", "Room 201", -10, "Spring", 2025);
        assertTrue(result.startsWith("ERROR"), "Negative capacity should be rejected: " + result);
        System.out.println("- PASSED Negative capacity correctly rejected");
        authService.logout();
    }

    @Test
    @Order(22)
    @DisplayName("F3: Student cannot view other student's data")
    public void testStudentCannotViewOtherData() {
        //test student data isolation
        System.out.println("\nTest F3: Student Data Isolation");
        User student1 = authService.login(STUDENT1_USER, STUDENT1_PASS);
        var stu1Grades = studentService.getMyGrades(student1.getUserId());
        authService.logout();
        User student2 = authService.login(STUDENT2_USER, STUDENT2_PASS);
        var stu2Grades = studentService.getMyGrades(student2.getUserId());
        assertNotEquals(stu1Grades, stu2Grades, "Students should see different grade lists");
        System.out.println("- PASSED Student data properly isolated");
        authService.logout();
    }

    @Test
    @Order(23)
    @DisplayName("F4: Instructor cannot grade other instructor's students")
    public void testInstructorCannotGradeOtherSection() throws SQLException {
        //test instructor cannot grade other instructor's section
        System.out.println("\nTest F4: Instructor Cannot Grade Other Sections");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        int otherSectionId = findSectionNotOwnedBy(instructor.getUserId());
        if (otherSectionId != -1) {
            int otherEnrollmentId = getFirstEnrollmentFromSection(otherSectionId);
            if (otherEnrollmentId != -1) {
                String result = instructorService.enterScores(instructor.getUserId(), otherEnrollmentId, 90.0, 85.0, 88.0);
                assertTrue(result.startsWith("ERROR"), "Should not allow grading other section");
                assertTrue(result.contains("Not your section") || result.contains("not your"), "Error should mention section ownership");
                System.out.println("- PASSED Cross-section grading correctly blocked: " + result);
            } else {
                System.out.println("No enrollments in other section to test");
            }
        } else {
            System.out.println(" Only one instructor in system, cannot test");
        }
        authService.logout();
    }

    @Test
    @Order(24)
    @DisplayName("F5: Maintenance mode blocks all write operations")
    public void testMaintenanceModeBlocksAllWrites() {
        //test maintenance mode blocks student and instructor writes
        System.out.println("\nTest F5: Maintenance Mode Blocks All Operations");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        adminService.toggleMaintenanceMode();
        assertTrue(adminService.isMaintenanceMode(), "Maintenance mode should be ON");
        authService.logout();

        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        String regResult = studentService.registerForSection(student.getUserId(), testSectionId);
        assertTrue(regResult.contains("maintenance"), "Registration should be blocked");
        String dropResult = studentService.dropSection(student.getUserId(), testSectionId);
        assertTrue(dropResult.contains("maintenance"), "Drop should be blocked");
        System.out.println("- PASSED Student operations blocked");
        authService.logout();

        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        var sections = instructorService.getMySections(instructor.getUserId());
        if (!sections.isEmpty()) {
            int sectionId = (int) sections.get(0).get("section_id");
            var students = instructorService.getSectionStudents(instructor.getUserId(), sectionId);
            if (!students.isEmpty()) {
                int enrollmentId = (int) students.get(0).get("enrollment_id");
                String scoreResult = instructorService.enterScores(instructor.getUserId(), enrollmentId, 95.0, 90.0, 92.0);
                assertTrue(scoreResult.contains("maintenance"), "Score entry should be blocked");
                System.out.println("- PASSED Instructor operations blocked");
            }
        }
        admin = authService.login(ADMIN_USER, ADMIN_PASS);
        adminService.toggleMaintenanceMode();
        assertFalse(adminService.isMaintenanceMode(), "Maintenance mode should be OFF");
        System.out.println("- PASSED Maintenance mode properly blocks all write operations");
        authService.logout();
    }
}
