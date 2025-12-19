package edu.univ.erp.service;

import edu.univ.erp.data.ERPDAO;

import java.util.List;
import java.util.Map;

//handles business logic and validation before calling DAO for Service layer for student operations

public class StudentService {
    private final ERPDAO erpDAO;

    public StudentService() {
        this.erpDAO = new ERPDAO();
    }

    //available section for registration
    public List<Map<String, Object>> getAvailableSections() {
        return erpDAO.getAvailableSections();
    }

    //entrolled sections
    public List<Map<String, Object>> getMyRegistrations(int userId) {
        Integer studentId = erpDAO.getStudentId(userId);
        if (studentId == null) {
            return List.of(); // Return empty list
        }
        return erpDAO.getStudentEnrollments(studentId);
    }

    //register for section
    public String registerForSection(int userId, int sectionId) {
        // Check maintenance mode
        if (erpDAO.isMaintenanceMode()) {
            return "ERROR: System is in maintenance mode. Registration is temporarily disabled.";
        }
        //get student ID
        Integer studentId = erpDAO.getStudentId(userId);
        if (studentId == null) {
            return "ERROR: Student profile not found.";
        }
        //check if already enrolled
        if (erpDAO.isEnrolled(studentId, sectionId)) {
            return "ERROR: You are already registered for this section.";
        }
        //attempt registration
        boolean success = erpDAO.registerStudent(studentId, sectionId);

        if (success) {
            return "SUCCESS: Successfully registered for the section.";
        }
        else {
            return "ERROR: Section is full or registration failed.";
        }
    }

    //drop a section with deadline check
    public String dropSection(int userId, int sectionId) {
        // Check maintenance mode
        if (erpDAO.isMaintenanceMode()) {
            return "ERROR: System is in maintenance mode. Drop is temporarily disabled.";
        }
        //get student ID
        Integer studentId = erpDAO.getStudentId(userId);
        if (studentId == null) {
            return "ERROR: Student profile not found.";
        }
        String deadlineCheck = checkDropDeadline(studentId, sectionId);
        if (deadlineCheck != null) {
            return deadlineCheck; // Return error if past deadline
        }
        //attempt drop
        boolean success = erpDAO.dropStudent(studentId, sectionId);
        if (success) {
            return "SUCCESS: Successfully dropped the section.";
        }
        else {
            return "ERROR: You are not enrolled in this section or drop failed.";
        }
    }

    //student grades
    public List<Map<String, Object>> getMyGrades(int userId) {
        Integer studentId = erpDAO.getStudentId(userId);
        if (studentId == null) {
            return List.of();
        }
        return erpDAO.getStudentGrades(studentId);
    }

    //transcript for student with grades calculated
    public List<Map<String, Object>> getTranscript(int userId) {
        Integer studentId = erpDAO.getStudentId(userId);
        if (studentId == null) {
            return List.of();
        }
        return erpDAO.getTranscript(studentId);
    }

    //maintenance check
    public boolean isMaintenanceMode() {
        return erpDAO.isMaintenanceMode();
    }
    //can student drop with existing deadline
    private String checkDropDeadline(int studentId, int sectionId) {
        String query = "SELECT drop_deadline FROM enrollments " +
                "WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'";
        try (java.sql.Connection conn = getERPConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            java.sql.ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                java.sql.Date dropDeadline = rs.getDate("drop_deadline");
                if (dropDeadline != null) {
                    java.sql.Date today = new java.sql.Date(System.currentTimeMillis());
                    if (today.after(dropDeadline)) {
                        return "ERROR: Drop deadline has passed. Deadline was: " + dropDeadline;
                    }
                }
            }
            return null;
        }
        catch (java.sql.SQLException e) {
            System.out.println("Error checking drop deadline: " + e.getMessage());
            return "ERROR: Could not verify drop deadline.";
        }
    }

    //erp connection code
    private java.sql.Connection getERPConnection() throws java.sql.SQLException {
        edu.univ.erp.util.ConfigManager config = edu.univ.erp.util.ConfigManager.getInstance();
        return java.sql.DriverManager.getConnection(config.getErpDbUrl(), config.getErpDbUsername(), config.getErpDbPassword());
    }
}