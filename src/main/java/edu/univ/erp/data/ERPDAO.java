package edu.univ.erp.data;
import edu.univ.erp.util.ConfigManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//data Access Object for student database operations
public class ERPDAO {
    private final ConfigManager config;

    public ERPDAO() {
        this.config = ConfigManager.getInstance();
    }

    //get a database connection using config.properties
    private Connection getConnection() throws SQLException {
        String url = config.getErpDbUrl();
        String username = config.getErpDbUsername();
        String password = config.getErpDbPassword();

        return DriverManager.getConnection(url, username, password);
    }

    //courses catalog
    public List<Map<String, Object>> getAvailableSections() {
        List<Map<String, Object>> sections = new ArrayList<>();
        String query = "SELECT s.section_id, c.course_code, c.title, c.credits, " +
                "i.full_name as instructor, s.capacity, " +
                "(s.capacity - s.enrolled_count) as available, " +
                "s.day_of_week, s.time_slot " +
                "FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN instructors i ON s.instructor_id = i.instructor_id " +
                "WHERE s.status = 'ACTIVE' " +
                "ORDER BY c.course_code";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> section = new HashMap<>();
                section.put("section_id", rs.getInt("section_id"));
                section.put("course_code", rs.getString("course_code"));
                section.put("title", rs.getString("title"));
                section.put("credits", rs.getInt("credits"));
                section.put("instructor", rs.getString("instructor"));
                section.put("capacity", rs.getInt("capacity"));
                section.put("available", rs.getInt("available"));
                section.put("day_of_week", rs.getString("day_of_week"));
                section.put("time_slot", rs.getString("time_slot"));
                sections.add(section);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting available sections: " + e.getMessage());
        }
        return sections;
    }

    //ids of the student
    public Integer getStudentId(int userId) {
        String query = "SELECT student_id FROM students WHERE user_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("student_id");
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting student ID: " + e.getMessage());
        }

        return null;
    }
    //get student entrollments
    public List<Map<String, Object>> getStudentEnrollments(int studentId) {
        List<Map<String, Object>> enrollments = new ArrayList<>();
        String query = "SELECT e.enrollment_id, e.section_id, e.drop_deadline, c.course_code, c.title, " +
                "c.credits, i.full_name as instructor, s.day_of_week, s.time_slot " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN instructors i ON s.instructor_id = i.instructor_id " +
                "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                "ORDER BY c.course_code";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> enrollment = new HashMap<>();
                enrollment.put("enrollment_id", rs.getInt("enrollment_id"));
                enrollment.put("section_id", rs.getInt("section_id"));
                enrollment.put("course_code", rs.getString("course_code"));
                enrollment.put("title", rs.getString("title"));
                enrollment.put("credits", rs.getInt("credits"));
                enrollment.put("instructor", rs.getString("instructor"));
                enrollment.put("day_of_week", rs.getString("day_of_week"));
                enrollment.put("time_slot", rs.getString("time_slot"));
                enrollment.put("drop_deadline", rs.getDate("drop_deadline"));
                enrollments.add(enrollment);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting student enrollments: " + e.getMessage());
        }

        return enrollments;
    }
    //check if student is enrolled
    public boolean isEnrolled(int studentId, int sectionId) {
        String query = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        catch (SQLException e) {
            System.out.println("Error checking enrollment: " + e.getMessage());
        }
        return false;
    }
    //register for the student
    public boolean registerStudent(int studentId, int sectionId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            if (isEnrolled(studentId, sectionId)) {
                System.out.println("DEBUG: Student already enrolled");
                conn.rollback();
                return false;
            }
            String checkCapacity = "SELECT (capacity - enrolled_count) as available FROM sections WHERE section_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkCapacity)) {
                checkStmt.setInt(1, sectionId);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next() && rs.getInt("available") <= 0) {
                    System.out.println("DEBUG: Section is full");
                    conn.rollback();
                    return false;
                }
            }
            String updateEnrollment = "UPDATE enrollments SET status = 'ENROLLED', enrollment_date = CURRENT_TIMESTAMP " +
                    "WHERE student_id = ? AND section_id = ? AND status = 'DROPPED'";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateEnrollment)) {
                updateStmt.setInt(1, studentId);
                updateStmt.setInt(2, sectionId);
                int updated = updateStmt.executeUpdate();
                if (updated > 0) {
                    System.out.println("DEBUG: Reactivated dropped enrollment");
                }
                else {
                String insertEnrollment = "INSERT INTO enrollments (student_id, section_id, status, drop_deadline) " +
                        "VALUES (?, ?, 'ENROLLED', DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY))";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertEnrollment)) {
                        insertStmt.setInt(1, studentId);
                        insertStmt.setInt(2, sectionId);
                        insertStmt.executeUpdate();
                        System.out.println("DEBUG: New enrollment inserted successfully");
                    }
                }
            }
            String updateCount = "UPDATE sections SET enrolled_count = enrolled_count + 1 WHERE section_id = ?";
            try (PreparedStatement countStmt = conn.prepareStatement(updateCount)) {
                countStmt.setInt(1, sectionId);
                countStmt.executeUpdate();
                System.out.println("DEBUG: Enrolled count updated");
            }

            conn.commit();
            return true;

        }
        catch (SQLException e) {
            System.out.println("Error registering student: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        }
        finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    //drop course for student
    public boolean dropStudent(int studentId, int sectionId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            String updateEnrollment = "UPDATE enrollments SET status = 'DROPPED' WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'";
            PreparedStatement updateStmt = conn.prepareStatement(updateEnrollment);
            updateStmt.setInt(1, studentId);
            updateStmt.setInt(2, sectionId);
            int updated = updateStmt.executeUpdate();
            if (updated == 0) {
                System.out.println("DEBUG: No active enrollment found to drop");
                conn.rollback();
                return false;
            }
            String updateCount = "UPDATE sections SET enrolled_count = enrolled_count - 1 WHERE section_id = ?";
            PreparedStatement countStmt = conn.prepareStatement(updateCount);
            countStmt.setInt(1, sectionId);
            countStmt.executeUpdate();
            System.out.println("DEBUG: Drop successful, enrolled count decreased");
            conn.commit();
            return true;

        }
        catch (SQLException e) {
            System.out.println("Error dropping student: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        }
        finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //check the student grades
    public List<Map<String, Object>> getStudentGrades(int studentId) {
        List<Map<String, Object>> grades = new ArrayList<>();
        String query = "SELECT c.course_code, c.title, g.quiz_score, g.midterm_score, " +
                "g.endsem_score, g.final_grade " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                "ORDER BY c.course_code";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> grade = new HashMap<>();
                grade.put("course_code", rs.getString("course_code"));
                grade.put("title", rs.getString("title"));
                grade.put("quiz_score", rs.getObject("quiz_score"));
                grade.put("midterm_score", rs.getObject("midterm_score"));
                grade.put("endsem_score", rs.getObject("endsem_score"));
                grade.put("final_grade", rs.getString("final_grade"));
                grades.add(grade);
            }
        } catch (SQLException e) {
            System.out.println("Error getting student grades: " + e.getMessage());
            e.printStackTrace();
        }

        return grades;
    }
    //get the transcript of the student
    public List<Map<String, Object>> getTranscript(int studentId) {
        List<Map<String, Object>> transcript = new ArrayList<>();
        String query = "SELECT s.semester, s.year, c.course_code, c.title, c.credits, " +
                "g.quiz_score, g.midterm_score, g.endsem_score, g.final_grade, g.grade_point " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                "WHERE e.student_id = ? AND g.final_grade IS NOT NULL " +
                "ORDER BY s.year, s.semester, c.course_code";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> course = new HashMap<>();
                course.put("semester", rs.getString("semester") + " " + rs.getInt("year"));
                course.put("course_code", rs.getString("course_code"));
                course.put("title", rs.getString("title"));
                course.put("credits", rs.getInt("credits"));
                course.put("quiz_score", rs.getObject("quiz_score"));
                course.put("midterm_score", rs.getObject("midterm_score"));
                course.put("endsem_score", rs.getObject("endsem_score"));
                course.put("final_grade", rs.getString("final_grade"));
                course.put("grade_point", rs.getObject("grade_point"));
                transcript.add(course);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting transcript: " + e.getMessage());

        }

        return transcript;
    }

    //check if maintenance mode is on
    public boolean isMaintenanceMode() {
        String query = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_mode'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return "ON".equalsIgnoreCase(rs.getString("setting_value"));
            }
        }
        catch (SQLException e) {
            System.out.println("Error checking maintenance mode: " + e.getMessage());
        }

        return false;
    }
    //get name of student
    public String getFullName(int userId, String role) {
        String query = null;
        if ("STUDENT".equals(role)) {
            query = "SELECT full_name FROM univ_erp_db.students WHERE user_id = ?";
        }
        else if ("INSTRUCTOR".equals(role)) {
            query = "SELECT full_name FROM univ_erp_db.instructors WHERE user_id = ?";
        }
        else {
            return null;
        }
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setInt(1, userId);
            ResultSet rs = statmnt.executeQuery();
            if (rs.next()) {
                return rs.getString("full_name");
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting full name: " + e.getMessage());
        }
        return null;
    }
}