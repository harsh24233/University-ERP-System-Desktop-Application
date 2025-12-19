package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Instructor Service Tests")
public class InstructorServiceTest extends BaseERPTest {

    @Test
    @Order(10)
    @DisplayName("C1: Instructor can see only their sections")
    public void testInstructorSeesOwnSections() throws SQLException {
        //test instructor only sees assigned sections
        System.out.println("\nTest C1: Instructor Sees Own Sections");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        int instructorId = getInstructorIdFromUserId(instructor.getUserId());
        var sections = instructorService.getMySections(instructor.getUserId());
        assertFalse(sections.isEmpty(), "Instructor should have assigned sections");
        for (var section : sections) {
            int sectionId = (int) section.get("section_id");
            int assignedInstructorId = getAssignedInstructor(sectionId);
            assertEquals(instructorId, assignedInstructorId, "All sections should belong to this instructor");
        }
        System.out.println("- PASSED Instructor sees " + sections.size() + " own sections only");
        authService.logout();
    }

    @Test
    @Order(11)
    @DisplayName("C2: Instructor can enter scores")
    public void testInstructorEnterScores() throws SQLException {
        //test instructor can enter scores for own students
        System.out.println("\nTest C2: Enter Scores");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        var sections = instructorService.getMySections(instructor.getUserId());
        assertFalse(sections.isEmpty(), "Need sections for test");
        int sectionId = (int) sections.get(0).get("section_id");
        var students = instructorService.getSectionStudents(instructor.getUserId(), sectionId);
        if (!students.isEmpty()) {
            int enrollmentId = (int) students.get(0).get("enrollment_id");
            String result = instructorService.enterScores(instructor.getUserId(), enrollmentId, 85.0, 78.0, 92.0);
            assertTrue(result.startsWith("SUCCESS"), "Score entry should succeed: " + result);
            System.out.println("- PASSED Scores entered successfully");
        }
        else {
            System.out.println("No students enrolled to test score entry");
        }
        authService.logout();
    }

    @Test
    @Order(12)
    @DisplayName("C3: Instructor can compute final grade")
    public void testInstructorComputeFinalGrade() throws SQLException {
        //test instructor can compute final grades
        System.out.println("\nTest C3: Compute Final Grade");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        var sections = instructorService.getMySections(instructor.getUserId());
        if (!sections.isEmpty()) {
            int sectionId = (int) sections.get(0).get("section_id");
            var students = instructorService.getSectionStudents(instructor.getUserId(), sectionId);
            if (!students.isEmpty()) {
                int enrollmentId = (int) students.get(0).get("enrollment_id");
                instructorService.enterScores(instructor.getUserId(), enrollmentId, 85.0, 78.0, 92.0);
                String result = instructorService.computeFinalGrade(instructor.getUserId(), enrollmentId);
                assertTrue(result.startsWith("SUCCESS") || result.contains("Final grade"), "Grade computation should succeed: " + result);
                System.out.println("- PASSED Final grade computed: " + result);
            }
        }
        authService.logout();
    }

    @Test
    @Order(13)
    @DisplayName("C4: Instructor cannot edit other instructor's section")
    public void testInstructorCannotEditOtherSections() throws SQLException {
        //test instructor cannot access other instructor's sections
        System.out.println("\nTest C4: Cannot Edit Other Section");
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        int otherSectionId = findSectionNotOwnedBy(instructor.getUserId());
        if (otherSectionId != -1) {
            var students = instructorService.getSectionStudents(instructor.getUserId(), otherSectionId);
            assertTrue(students.isEmpty(), "Should not see students from other instructor's section");
            System.out.println("- PASSED Access to other section correctly blocked");
        }
        else {
            System.out.println(" Could not find other instructor's section for test");
        }
        authService.logout();
    }
}
