package edu.univ.erp.service;
import edu.univ.erp.auth.hash.PasswordManager;
import edu.univ.erp.auth.store.AuthDAO;
import edu.univ.erp.data.ERPDAO;
import edu.univ.erp.data.AdminDAO;
import edu.univ.erp.util.ConfigManager;

import java.sql.*;
import java.util.List;
import java.util.Map;

//admin Service - Uses ConfigManager and AdminDAO properly

public class AdminService {

    private final AuthDAO authDAO;
    private final ERPDAO erpDAO;
    private final AdminDAO adminDAO;
    private final ConfigManager config;

    public AdminService() {
        this.authDAO = new AuthDAO();
        this.erpDAO = new ERPDAO();
        this.adminDAO = new AdminDAO();
        this.config = ConfigManager.getInstance();
    }

    //get database connections using ConfigManager
    private Connection getERPConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getErpDbUrl(),
                config.getErpDbUsername(),
                config.getErpDbPassword()
        );
    }

    private Connection getAuthConnection() throws SQLException {
        return DriverManager.getConnection(
                config.getAuthDbUrl(),
                config.getAuthDbUsername(),
                config.getAuthDbPassword()
        );
    }

    //for users

    public List<Map<String, Object>> getAllUsers() {
        return adminDAO.getAllUsers();
    }

    public List<Map<String, Object>> getLockedUsers() {
        return adminDAO.getLockedUsers();
    }

    //createnew user with enrollment
    public String createUser(String username, String password, String role, String fullName,
                             String department, java.sql.Date enrollmentDate) {
        Connection authConn = null;
        Connection erpConn = null;
        try {
            authConn = getAuthConnection();
            authConn.setAutoCommit(false);

            //check if username already exists
            String checkQuery = "SELECT COUNT(*) FROM users_auth WHERE username = ?";
            try (PreparedStatement checkStmt = authConn.prepareStatement(checkQuery)) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return "ERROR: Username already exists";
                }
            }
            //hash password
            String passwordHash = PasswordManager.hashPassword(password);
            //insert into auth database
            String insertAuthQuery = "INSERT INTO users_auth (username, role, password_hash, status, failed_attempts) VALUES (?, ?, ?, 'ACTIVE', 0)";
            int userId;
            try (PreparedStatement insertStmt = authConn.prepareStatement(insertAuthQuery, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, role);
                insertStmt.setString(3, passwordHash);
                insertStmt.executeUpdate();
                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    userId = generatedKeys.getInt(1);
                }
                else {
                    authConn.rollback();
                    return "ERROR: Failed to create user in auth database";
                }
            }
            authConn.commit();

            erpConn = getERPConnection();
            erpConn.setAutoCommit(false);
            if (role.equals("STUDENT")) {
                //use enrollment_date parameter properly
                String insertStudentQuery = "INSERT INTO students (student_id, user_id, full_name, program, year, enrollment_year) VALUES (?, ?, ?, ?, 1, ?)";
                try (PreparedStatement stmt = erpConn.prepareStatement(insertStudentQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, userId);
                    stmt.setString(3, fullName);
                    stmt.setString(4, department.isEmpty() ? "Computer Science" : department);

                    //use provided enrollment date or current year
                    if (enrollmentDate != null) {
                        java.util.Calendar cal = java.util.Calendar.getInstance();
                        cal.setTime(enrollmentDate);
                        stmt.setInt(5, cal.get(java.util.Calendar.YEAR));
                    }
                    else {
                        stmt.setInt(5, java.util.Calendar.getInstance().get(java.util.Calendar.YEAR));
                    }
                    stmt.executeUpdate();
                }
            }
            else if (role.equals("INSTRUCTOR")) {
                //explicitly set instructor_id = user_id
                String insertInstructorQuery = "INSERT INTO instructors (instructor_id, user_id, full_name, department) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = erpConn.prepareStatement(insertInstructorQuery)) {
                    stmt.setInt(1, userId);
                    stmt.setInt(2, userId);
                    stmt.setString(3, fullName);
                    stmt.setString(4, department.isEmpty() ? "Computer Science" : department);
                    stmt.executeUpdate();
                }
            }
            //admin role doesn't need ERP table entry
            erpConn.commit();
            return "SUCCESS: User created with ID " + userId;

        }
        catch (SQLException e) {
            System.out.println("Error creating user: " + e.getMessage());
            try {
                if (authConn != null) authConn.rollback();
                if (erpConn != null) erpConn.rollback();
            }
            catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
            return "ERROR: " + e.getMessage();
        }
        finally {
            try {
                if (authConn != null) {
                    authConn.setAutoCommit(true);
                    authConn.close();
                }
                if (erpConn != null) {
                    erpConn.setAutoCommit(true);
                    erpConn.close();
                }
            }
            catch (SQLException e) {
                System.out.println("Connection close failed: " + e.getMessage());
            }
        }
    }

    //delete the user from auth and erp db
    public String deleteUser(int userId, String username, String role) {
        Connection authConn = null;
        Connection erpConn = null;
        try {
            erpConn = getERPConnection();
            erpConn.setAutoCommit(false);
            if (role.equals("STUDENT")) {
                String deleteQuery = "DELETE FROM students WHERE user_id = ?";
                try (PreparedStatement stmt = erpConn.prepareStatement(deleteQuery)) {
                    stmt.setInt(1, userId);
                    stmt.executeUpdate();
                }
            }
            else if (role.equals("INSTRUCTOR")) {
                String deleteQuery = "DELETE FROM instructors WHERE user_id = ?";
                try (PreparedStatement stmt = erpConn.prepareStatement(deleteQuery)) {
                    stmt.setInt(1, userId);
                    stmt.executeUpdate();
                }
            }
            erpConn.commit();
            authConn = getAuthConnection();
            authConn.setAutoCommit(false);
            String deleteAuthQuery = "DELETE FROM users_auth WHERE user_id = ?";
            try (PreparedStatement stmt = authConn.prepareStatement(deleteAuthQuery)) {
                stmt.setInt(1, userId);
                int deleted = stmt.executeUpdate();
                if (deleted == 0) {
                    authConn.rollback();
                    return "ERROR: User not found";
                }
            }
            authConn.commit();
            return "SUCCESS: User '" + username + "' deleted successfully";

        }
        catch (SQLException e) {
            System.out.println("Error deleting user: " + e.getMessage());
            try {
                if (authConn != null) authConn.rollback();
                if (erpConn != null) erpConn.rollback();
            }
            catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }

            return "ERROR: " + e.getMessage();
        }
        finally {
            try {
                if (authConn != null) {
                    authConn.setAutoCommit(true);
                    authConn.close();
                }
                if (erpConn != null) {
                    erpConn.setAutoCommit(true);
                    erpConn.close();
                }
            }
            catch (SQLException e) {
                System.out.println("Connection close failed: " + e.getMessage());
            }
        }
    }
    //course management
    public List<Map<String, Object>> getAllCourses() {
        return adminDAO.getAllCourses();
    }

    public String createCourse(String courseCode, String title, int credits, String department) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return "ERROR: Course code is required";
        }
        if (title == null || title.trim().isEmpty()) {
            return "ERROR: Course title is required";
        }
        if (credits <= 0 || credits > 10) {
            return "ERROR: Credits must be between 1 and 10";
        }
        boolean success = adminDAO.createCourse(courseCode.trim().toUpperCase(), title.trim(), credits, department.trim());
        if (success) {
            return "SUCCESS: Course created successfully";
        }
        else {
            return "ERROR: Failed to create course (may already exist)";
        }
    }
    public String deleteCourse(int courseId) {
        try {
            //check if course has sections
            List<Map<String, Object>> sections = adminDAO.getSectionsByCourse(courseId);
            if (!sections.isEmpty()) {
                return "ERROR: Cannot delete course. It has " + sections.size() + " section(s). Delete sections first.";
            }
            //delete the course
            boolean success = adminDAO.deleteCourse(courseId);

            if (success) {
                return "SUCCESS: Course deleted successfully.";
            }
            else {
                return "ERROR: Failed to delete course. It may not exist.";
            }

        }
        catch (Exception e) {
            System.out.println("Error deleting course: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }
    //section management
    public List<Map<String, Object>> getAllSections() {
        return adminDAO.getAllSections();
    }

    public String createSection(int courseId, String dayOfWeek, String timeSlot,
                                String room, int capacity, String semester, int year) {
        if (capacity <= 0 || capacity > 500) {
            return "ERROR: Capacity must be between 1 and 500";
        }
        if (year < 2020 || year > 2030) {
            return "ERROR: Invalid year";
        }
        boolean success = adminDAO.createSection(courseId, null, dayOfWeek, timeSlot, room, capacity, semester, year);
        if (success) {
            return "SUCCESS: Section created successfully";
        }
        else {
            return "ERROR: Failed to create section";
        }
    }
    //instructor management
    public List<Map<String, Object>> getAllInstructors() {
        return adminDAO.getAllInstructors();
    }

    public String assignInstructor(int sectionId, int instructorId) {
        boolean success = adminDAO.assignInstructor(sectionId, instructorId);
        if (success) {
            return "SUCCESS: Instructor assigned successfully";
        }
        else {
            return "ERROR: Failed to assign instructor";
        }
    }

    public boolean isMaintenanceMode() {
        return erpDAO.isMaintenanceMode();
    }
    public boolean toggleMaintenanceMode() {
        boolean currentStatus = isMaintenanceMode();
        String newStatus = currentStatus ? "OFF" : "ON";
        String query = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newStatus);
            int updated = stmt.executeUpdate();
            if (updated == 0) {
                String insertQuery = "INSERT INTO settings (setting_key, setting_value) VALUES ('maintenance_mode', ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                    insertStmt.setString(1, newStatus);
                    insertStmt.executeUpdate();
                }
            }
            System.out.println("Maintenance mode toggled to: " + newStatus);
            return true;
        }
        catch (SQLException e) {
            System.out.println("Error toggling maintenance mode: " + e.getMessage());
            return false;
        }
    }

    //section drop deadline
    public String setDropDeadline(int sectionId, java.sql.Date deadline) {
        String query = "UPDATE enrollments SET drop_deadline = ? WHERE section_id = ?";
        try (Connection conn = getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, deadline);
            stmt.setInt(2, sectionId);
            int updated = stmt.executeUpdate();
            if (updated > 0) {
                return "SUCCESS: Drop deadline set for " + updated + " enrollment(s).";
            } else {
                return "ERROR: No enrollments found for this section.";
            }
        }
        catch (SQLException e) {
            System.out.println("Error setting drop deadline: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }

    //default drop deadline
    private void setDefaultDropDeadline(int enrollmentId) {
        String query = "UPDATE enrollments SET drop_deadline = DATE_ADD(enrollment_date, INTERVAL 14 DAY) WHERE enrollment_id = ?";
        try (Connection conn = getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, enrollmentId);
            stmt.executeUpdate();

        }
        catch (SQLException e) {
            System.out.println("Error setting default drop deadline: " + e.getMessage());
        }
    }
    //change user password (only acccessible for admin )
    public String changeUserPassword(int userId, String username, String newPassword) {
        Connection authConn = null;
        try {
            // Validate password
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return "ERROR: Password cannot be empty";
            }
            if (newPassword.length() < 4) {
                return "ERROR: Password must be at least 4 characters";
            }
            authConn = getAuthConnection();
            authConn.setAutoCommit(false);
            //check if user exists
            String checkQuery = "SELECT COUNT(*) FROM users_auth WHERE user_id = ? AND username = ?";
            try (PreparedStatement checkStmt = authConn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, userId);
                checkStmt.setString(2, username);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    return "ERROR: User not found";
                }
            }

            //hash the new password
            String passwordHash = PasswordManager.hashPassword(newPassword);
            //update password and reset failed attempts
            String updateQuery = "UPDATE users_auth SET password_hash = ?, failed_attempts = 0, locked_at = NULL WHERE user_id = ?";
            try (PreparedStatement updateStmt = authConn.prepareStatement(updateQuery)) {
                updateStmt.setString(1, passwordHash);
                updateStmt.setInt(2, userId);
                int updated = updateStmt.executeUpdate();
                if (updated == 0) {
                    authConn.rollback();
                    return "ERROR: Failed to update password";
                }
            }
            authConn.commit();
            return "SUCCESS: Password changed successfully for user '" + username + "'";

        }
        catch (SQLException e) {
            System.out.println("Error changing password: " + e.getMessage());

            try {
                if (authConn != null) authConn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }

            return "ERROR: " + e.getMessage();

        }
        finally {
            try {
                if (authConn != null) {
                    authConn.setAutoCommit(true);
                    authConn.close();
                }
            }
            catch (SQLException e) {
                System.out.println("Connection close failed: " + e.getMessage());
            }
        }
    }
}
