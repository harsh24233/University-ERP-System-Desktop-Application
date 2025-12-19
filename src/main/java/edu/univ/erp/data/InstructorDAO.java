package edu.univ.erp.data;

import edu.univ.erp.util.ConfigManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//data Access Object for Instructor operation that uses config.properties
public class InstructorDAO {

    private final ConfigManager config;

    public InstructorDAO() {
        this.config = ConfigManager.getInstance();
    }

    //database connection using config.properties
    private Connection getConnection() throws SQLException {
        String url = config.getErpDbUrl();
        String username = config.getErpDbUsername();
        String password = config.getErpDbPassword();

        return DriverManager.getConnection(url, username, password);
    }

    //get the instructor id
    public Integer getInstructorId(int userId) {
        String query = "SELECT instructor_id FROM instructors WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("instructor_id");
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting instructor ID: " + e.getMessage());
        }
        return null;
    }
    //sections assigned for instructor
    public List<Map<String, Object>> getInstructorSections(int instructorId) {
        List<Map<String, Object>> sections = new ArrayList<>();
        String query = "SELECT s.section_id, c.course_code, c.title, c.credits, " +
                "s.capacity, s.enrolled_count, s.day_of_week, s.time_slot, " +
                "s.semester, s.year " +
                "FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "WHERE s.instructor_id = ? AND s.status = 'ACTIVE' " +
                "ORDER BY c.course_code";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> section = new HashMap<>();
                section.put("section_id", rs.getInt("section_id"));
                section.put("course_code", rs.getString("course_code"));
                section.put("title", rs.getString("title"));
                section.put("credits", rs.getInt("credits"));
                section.put("capacity", rs.getInt("capacity"));
                section.put("enrolled_count", rs.getInt("enrolled_count"));
                section.put("day_of_week", rs.getString("day_of_week"));
                section.put("time_slot", rs.getString("time_slot"));
                section.put("semester", rs.getString("semester"));
                section.put("year", rs.getInt("year"));
                sections.add(section);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting instructor sections: " + e.getMessage());
        }

        return sections;
    }

    //entrollment of students in particular section
    public List<Map<String, Object>> getSectionEnrollments(int sectionId) {
        List<Map<String, Object>> enrollments = new ArrayList<>();
        String query = "SELECT e.enrollment_id, st.student_id, st.full_name as student_name, " +
                "g.quiz_score, g.midterm_score, g.endsem_score, g.final_grade " +
                "FROM enrollments e " +
                "JOIN students st ON e.student_id = st.student_id " +
                "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                "ORDER BY st.full_name";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> enrollment = new HashMap<>();
                enrollment.put("enrollment_id", rs.getInt("enrollment_id"));
                enrollment.put("student_id", rs.getInt("student_id"));
                enrollment.put("student_name", rs.getString("student_name"));
                enrollment.put("quiz_score", rs.getObject("quiz_score"));
                enrollment.put("midterm_score", rs.getObject("midterm_score"));
                enrollment.put("endsem_score", rs.getObject("endsem_score"));
                enrollment.put("final_grade", rs.getString("final_grade"));
                enrollments.add(enrollment);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting section enrollments: " + e.getMessage());
        }

        return enrollments;
    }

    //is section belongs to instructor
    public boolean isMySec(int instructorId, int sectionId) {
        String query = "SELECT COUNT(*) FROM sections WHERE section_id = ? AND instructor_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, sectionId);
            stmt.setInt(2, instructorId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        catch (SQLException e) {
            System.out.println("Error checking section ownership: " + e.getMessage());
        }
        return false;
    }

    //is entrollment in section of the instructor
    public boolean isMyEnrollment(int instructorId, int enrollmentId) {
        String query = "SELECT COUNT(*) FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "WHERE e.enrollment_id = ? AND s.instructor_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, enrollmentId);
            stmt.setInt(2, instructorId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        catch (SQLException e) {
            System.out.println("Error checking enrollment ownership: " + e.getMessage());
        }

        return false;
    }

    //update scores for an enrollment
    public boolean updateScores(int enrollmentId, Double quizScore, Double midtermScore, Double endsemScore) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);
            //check if grade record exists
            String checkQuery = "SELECT grade_id FROM grades WHERE enrollment_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, enrollmentId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                //update existing record
                String updateQuery = "UPDATE grades SET quiz_score = ?, midterm_score = ?, endsem_score = ? " +
                        "WHERE enrollment_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setObject(1, quizScore);
                updateStmt.setObject(2, midtermScore);
                updateStmt.setObject(3, endsemScore);
                updateStmt.setInt(4, enrollmentId);
                updateStmt.executeUpdate();
            }
            else {
                //insert new record
                String insertQuery = "INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score) " +
                        "VALUES (?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setInt(1, enrollmentId);
                insertStmt.setObject(2, quizScore);
                insertStmt.setObject(3, midtermScore);
                insertStmt.setObject(4, endsemScore);
                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;

        }
        catch (SQLException e) {
            System.out.println("Error updating scores: " + e.getMessage());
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

    //get scores for entrollment
    public Map<String, Object> getEnrollmentScores(int enrollmentId) {
        String query = "SELECT quiz_score, midterm_score, endsem_score FROM grades WHERE enrollment_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Map<String, Object> scores = new HashMap<>();
                scores.put("quiz_score", rs.getObject("quiz_score"));
                scores.put("midterm_score", rs.getObject("midterm_score"));
                scores.put("endsem_score", rs.getObject("endsem_score"));
                return scores;
            }
        } catch (SQLException e) {
            System.out.println("Error getting enrollment scores: " + e.getMessage());
        }
        return null;
    }

    //final grade for particular enrollment
    public boolean saveFinalGrade(int enrollmentId, String letterGrade, double gradePoint) {
        String query = "UPDATE grades SET final_grade = ?, grade_point = ? WHERE enrollment_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, letterGrade);
            stmt.setDouble(2, gradePoint);
            stmt.setInt(3, enrollmentId);
            return stmt.executeUpdate() > 0;

        }
        catch (SQLException e) {
            System.out.println("Error saving final grade: " + e.getMessage());
            return false;
        }
    }

    //section statistics
    public Map<String, Object> getSectionStatistics(int sectionId) {
        Map<String, Object> stats = new HashMap<>();
        String query = "SELECT " +
                "COUNT(*) as total_students, " +
                "AVG(g.quiz_score) as avg_quiz, " +
                "AVG(g.midterm_score) as avg_midterm, " +
                "AVG(g.endsem_score) as avg_endsem, " +
                "SUM(CASE WHEN g.final_grade = 'A' THEN 1 ELSE 0 END) as count_a, " +
                "SUM(CASE WHEN g.final_grade = 'B' THEN 1 ELSE 0 END) as count_b, " +
                "SUM(CASE WHEN g.final_grade = 'C' THEN 1 ELSE 0 END) as count_c, " +
                "SUM(CASE WHEN g.final_grade = 'D' THEN 1 ELSE 0 END) as count_d, " +
                "SUM(CASE WHEN g.final_grade = 'F' THEN 1 ELSE 0 END) as count_f " +
                "FROM enrollments e " +
                "LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id " +
                "WHERE e.section_id = ? AND e.status = 'ENROLLED'";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                stats.put("total_students", rs.getInt("total_students"));
                stats.put("avg_quiz", rs.getObject("avg_quiz"));
                stats.put("avg_midterm", rs.getObject("avg_midterm"));
                stats.put("avg_endsem", rs.getObject("avg_endsem"));
                stats.put("count_a", rs.getInt("count_a"));
                stats.put("count_b", rs.getInt("count_b"));
                stats.put("count_c", rs.getInt("count_c"));
                stats.put("count_d", rs.getInt("count_d"));
                stats.put("count_f", rs.getInt("count_f"));
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting section statistics: " + e.getMessage());
        }

        return stats;
    }

    //check if maintenance mode is off or on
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
}