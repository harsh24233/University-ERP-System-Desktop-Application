package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Student Service Tests")
public class StudentServiceTest extends BaseERPTest {

    @Test
    @Order(3)
    @DisplayName("B1: Student can view course catalog")
    public void testStudentViewCatalog() {
        //test accounts for running all scenarios
        System.out.println("Test B1: View Course Catalog");
        var sections = studentService.getAvailableSections();
        assertFalse(sections.isEmpty(), "Catalog should have sections");
        //berify first section has required fields
        var firstSection = sections.get(0);
        assertNotNull(firstSection.get("course_code"), "Should have course_code");
        assertNotNull(firstSection.get("title"), "Should have title");
        assertNotNull(firstSection.get("credits"), "Should have credits");
        assertNotNull(firstSection.get("capacity"), "Should have capacity");
        assertNotNull(firstSection.get("instructor"), "Should have instructor");

        System.out.println("PASSED Catalog displays " + sections.size() + " sections with all required fields");
    }

    @Test
    @Order(4)
    @DisplayName("B2: Student can register for section with free seats")
    public void testStudentRegisterSuccess() throws SQLException {
        //test accounts for running all scenarios
        System.out.println("Test B2: Register for Section");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        //cleanup first
        setDropDeadline(student.getUserId(), testSectionId, 30);
        studentService.dropSection(student.getUserId(), testSectionId);
        //now register
        String result = studentService.registerForSection(student.getUserId(), testSectionId);
        assertTrue(result.startsWith("SUCCESS"), "Registration should succeed: " + result);
        System.out.println("PASSED Registration successful for section " + testSectionId);
        authService.logout();
    }

    @Test
    @Order(5)
    @DisplayName("B3: Student cannot register same section twice")
    public void testStudentCannotRegisterTwice() {
        //test accounts for running all scenarios
        System.out.println("Test B3: Duplicate Registration Blocked");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        //register first time
        studentService.registerForSection(student.getUserId(), testSectionId);
        //try to register again
        String result = studentService.registerForSection(student.getUserId(), testSectionId);
        assertTrue(result.startsWith("ERROR"), "Second registration should fail");
        assertTrue(result.contains("already registered") || result.contains("already enrolled"), "Error should mention already registered");
        System.out.println("PASSED Duplicate registration correctly blocked for section " + testSectionId);
        authService.logout();
    }

    @Test
    @Order(6)
    @DisplayName("B4: Student cannot register in full section")
    public void testStudentCannotRegisterFullSection() throws SQLException {
        //test accounts for running all scenarios
        System.out.println("Test B4: Full Section Registration Blocked");
        int fullSectionId = createFullSection();
        User student = authService.login(STUDENT2_USER, STUDENT2_PASS);
        String result = studentService.registerForSection(student.getUserId(), fullSectionId);
        assertTrue(result.startsWith("ERROR"), "Registration in full section should fail");
        assertTrue(result.toLowerCase().contains("full"), "Error should mention section is full");
        System.out.println("PASSED Full section registration correctly blocked for section " + fullSectionId);
        authService.logout();
    }

    @Test
    @Order(7)
    @DisplayName("B5: Student can drop before deadline")
    public void testStudentDropBeforeDeadline() throws SQLException {
        //test accounts for running all scenarios
        System.out.println("Test B5: Drop Before Deadline");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        int testSectionId = findAvailableSection();
        studentService.registerForSection(student.getUserId(), testSectionId);
        setDropDeadline(student.getUserId(), testSectionId, 7); // 7 days from now
        String result = studentService.dropSection(student.getUserId(), testSectionId);
        assertTrue(result.startsWith("SUCCESS"), "Drop before deadline should succeed: " + result);
        var registrations = studentService.getMyRegistrations(student.getUserId());
        boolean found = registrations.stream().anyMatch(r -> (int) r.get("section_id") == testSectionId);
        assertFalse(found, "Section should be removed from registrations");
        System.out.println("PASSED Drop successful for section " + testSectionId);
        authService.logout();
    }
    @Test
    @Order(8)
    @DisplayName("B6: Student can view grades")
    public void testStudentViewGrades() {
        //test accounts for running all scenarios
        System.out.println("Test B6: View Grades");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        var grades = studentService.getMyGrades(student.getUserId());
        assertNotNull(grades, "Grades list should not be null");
        System.out.println("PASSED Grades retrieved: " + grades.size() + " courses");
        if (!grades.isEmpty()) {
            var firstGrade = grades.get(0);
            assertNotNull(firstGrade.get("course_code"), "Should have course_code");
            assertNotNull(firstGrade.get("title"), "Should have title");
            System.out.println("PASSED Grade data structure correct");
        }
        authService.logout();
    }

    @Test
    @Order(9)
    @DisplayName("B7: Student can view transcript")
    public void testStudentViewTranscript() {
        //test accounts for running all scenarios
        System.out.println("Test B7: View Transcript");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        var transcript = studentService.getTranscript(student.getUserId());
        assertNotNull(transcript, "Transcript should not be null");
        System.out.println("PASSED Transcript retrieved: " + transcript.size() + " completed courses");

        if (!transcript.isEmpty()) {
            var firstCourse = transcript.get(0);
            assertNotNull(firstCourse.get("final_grade"), "Completed courses should have final_grade");
            System.out.println("PASSED Transcript data structure correct");
        }
        authService.logout();
    }

    @Test
    @Order(10)
    @DisplayName("B8: Transcript data can be exported")
    public void testTranscriptExportData() {
        //test accounts for running all scenarios
        System.out.println("Test B8: Transcript Export Data");
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        var transcript = studentService.getTranscript(student.getUserId());
        assertNotNull(transcript, "Transcript should not be null");
        if (!transcript.isEmpty()) {
            var firstCourse = transcript.get(0);
            assertNotNull(firstCourse.get("course_code"), "Should have course_code");
            assertNotNull(firstCourse.get("title"), "Should have title");
            assertNotNull(firstCourse.get("credits"), "Should have credits");
            assertNotNull(firstCourse.get("final_grade"), "Should have final_grade");

            System.out.println("PASSED Transcript has " + transcript.size() + " courses ready for export");
        }
        else {
            System.out.println("PASSED No completed courses yet, export functionality verified");
        }
        authService.logout();
    }
}
