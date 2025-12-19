package edu.univ.erp.data;
import edu.univ.erp.util.ConfigManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//data access object for admin operations on ERP database
public class AdminDAO {
    private final ConfigManager config;

    public AdminDAO() {
        this.config = ConfigManager.getInstance();
    }
    //get database connection using config.properties
    private Connection getConnection() throws SQLException {
        String url = config.getErpDbUrl();
        String username = config.getErpDbUsername();
        String password = config.getErpDbPassword();
        return DriverManager.getConnection(url, username, password);
    }

    //get user details
    public List<Map<String, Object>> getAllUsers() {
        List<Map<String, Object>> users = new ArrayList<>();
        String query = "SELECT u.user_id, u.username, u.role, u.status, u.last_login, " +
                "u.failed_attempts, u.locked_at, " +
                "CASE " +
                "  WHEN u.role = 'STUDENT' THEN s.full_name " +
                "  WHEN u.role = 'INSTRUCTOR' THEN i.full_name " +
                "  ELSE u.username " +
                "END as full_name " +
                "FROM univ_auth_db.users_auth u " +
                "LEFT JOIN students s ON u.user_id = s.user_id " +
                "LEFT JOIN instructors i ON u.user_id = i.user_id " +
                "ORDER BY u.user_id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("user_id", rs.getInt("user_id"));
                user.put("username", rs.getString("username"));
                user.put("full_name", rs.getString("full_name"));
                user.put("role", rs.getString("role"));
                user.put("status", rs.getString("status"));
                user.put("last_login", rs.getTimestamp("last_login"));
                user.put("failed_attempts", rs.getInt("failed_attempts"));
                user.put("locked_at", rs.getTimestamp("locked_at"));
                users.add(user);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting all users: " + e.getMessage());
        }
        return users;
    }

    //locked users stored
    public List<Map<String, Object>> getLockedUsers() {
        List<Map<String, Object>> users = new ArrayList<>();
        String query = "SELECT u.user_id, u.username, u.role, u.locked_at, u.failed_attempts, " +
                "CASE " +
                "  WHEN u.role = 'STUDENT' THEN s.full_name " +
                "  WHEN u.role = 'INSTRUCTOR' THEN i.full_name " +
                "  ELSE u.username " +
                "END as full_name " +
                "FROM univ_auth_db.users_auth u " +
                "LEFT JOIN students s ON u.user_id = s.user_id " +
                "LEFT JOIN instructors i ON u.user_id = i.user_id " +
                "WHERE u.status = 'LOCKED' " +
                "ORDER BY u.locked_at DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("user_id", rs.getInt("user_id"));
                user.put("username", rs.getString("username"));
                user.put("full_name", rs.getString("full_name"));
                user.put("role", rs.getString("role"));
                user.put("locked_at", rs.getTimestamp("locked_at"));
                user.put("failed_attempts", rs.getInt("failed_attempts"));
                users.add(user);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting locked users: " + e.getMessage());
        }
        return users;
    }


    //for getting the courses
    public List<Map<String, Object>> getAllCourses() {
        List<Map<String, Object>> courses = new ArrayList<>();
        String query = "SELECT course_id, course_code, title, credits, description as department " +
                "FROM courses ORDER BY course_code";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> course = new HashMap<>();
                course.put("course_id", rs.getInt("course_id"));
                course.put("course_code", rs.getString("course_code"));
                course.put("title", rs.getString("title"));
                course.put("credits", rs.getInt("credits"));
                course.put("department", rs.getString("department"));
                courses.add(course);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting courses: " + e.getMessage());
        }
        return courses;
    }

    //for creating a new course
    public boolean createCourse(String courseCode, String title, int credits, String description) {
        String query = "INSERT INTO courses (course_code, title, credits, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, courseCode);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.setString(4, description);
            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            System.out.println("Error creating course: " + e.getMessage());
            return false;
        }
    }

    //getting the section by the course id
    public List<Map<String, Object>> getSectionsByCourse(int courseId) {
        List<Map<String, Object>> sections = new ArrayList<>();
        String query = "SELECT section_id, section_number FROM sections WHERE course_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> section = new HashMap<>();
                section.put("section_id", rs.getInt("section_id"));
                section.put("section_number", rs.getString("section_number"));
                sections.add(section);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting sections by course: " + e.getMessage());
        }
        return sections;
    }

    //delete a particular course
    public boolean deleteCourse(int courseId) {
        String query = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, courseId);
            return stmt.executeUpdate() > 0;

        }
        catch (SQLException e) {
            System.out.println("Error deleting course: " + e.getMessage());
            return false;
        }
    }

    //getting section details weith instructor assigned
    public List<Map<String, Object>> getAllSections() {
        List<Map<String, Object>> sections = new ArrayList<>();
        String query = "SELECT s.section_id, s.section_number,s.course_id,c.course_code, c.title as course_title, " +
                "i.full_name as instructor_name, s.capacity, s.enrolled_count, " +
                "s.day_of_week, s.time_slot, s.semester, s.year, s.room " +
                "FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN instructors i ON s.instructor_id = i.instructor_id " +
                "ORDER BY s.year DESC, s.semester, c.course_code";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> section = new HashMap<>();
                section.put("section_id", rs.getInt("section_id"));
                section.put("section_number", rs.getString("section_number"));
                section.put("course_id", rs.getInt("course_id"));
                section.put("course_code", rs.getString("course_code"));
                section.put("course_title", rs.getString("course_title"));
                section.put("instructor_name", rs.getString("instructor_name"));
                section.put("capacity", rs.getInt("capacity"));
                section.put("enrolled_count", rs.getInt("enrolled_count"));
                section.put("day_of_week", rs.getString("day_of_week"));
                section.put("time_slot", rs.getString("time_slot"));
                section.put("semester", rs.getString("semester"));
                section.put("year", rs.getInt("year"));
                section.put("room", rs.getString("room"));
                sections.add(section);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting sections: " + e.getMessage());
        }
        return sections;
    }

    //create section with section number
    public boolean createSection(int courseId, String sectionNumber, String dayOfWeek,
                                 String timeSlot, String room, int capacity,
                                 String semester, int year) {
        try (Connection conn = getConnection()) {
            if (sectionNumber == null || sectionNumber.trim().isEmpty()) {
                // Get course code
                String courseCode = "";
                String getCourseQuery = "SELECT course_code FROM courses WHERE course_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(getCourseQuery)) {
                    ps.setInt(1, courseId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        courseCode = rs.getString("course_code");
                    }
                }
                //count existing sections for this course
                String countQuery = "SELECT COUNT(*) as count FROM sections WHERE course_id = ?";
                int count = 0;
                try (PreparedStatement ps = conn.prepareStatement(countQuery)) {
                    ps.setInt(1, courseId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        count = rs.getInt("count");
                    }
                }
                //generate section_number
                sectionNumber = String.format("%s-%02d", courseCode, count + 1);
            }
            String query = "INSERT INTO sections (course_id, section_number, day_of_week, time_slot, " +
                    "room, capacity, semester, year, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, courseId);
                stmt.setString(2, sectionNumber);
                stmt.setString(3, dayOfWeek);
                stmt.setString(4, timeSlot);
                stmt.setString(5, room);
                stmt.setInt(6, capacity);
                stmt.setString(7, semester);
                stmt.setInt(8, year);
                return stmt.executeUpdate() > 0;
            }

        }
        catch (SQLException e) {
            System.out.println("Error creating section: " + e.getMessage());
            return false;
        }
    }

    //assigning the instructorfor a particular section
    public boolean assignInstructor(int sectionId, int instructorId) {
        String query = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, instructorId);
            stmt.setInt(2, sectionId);
            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            System.out.println("Error assigning instructor: " + e.getMessage());
            return false;
        }
    }

    //get the instructors
    public List<Map<String, Object>> getAllInstructors() {
        List<Map<String, Object>> instructors = new ArrayList<>();
        String query = "SELECT instructor_id, full_name, department FROM instructors ORDER BY full_name";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Map<String, Object> instructor = new HashMap<>();
                instructor.put("instructor_id", rs.getInt("instructor_id"));
                instructor.put("full_name", rs.getString("full_name"));
                instructor.put("department", rs.getString("department"));
                instructors.add(instructor);
            }
        }
        catch (SQLException e) {
            System.out.println("Error getting instructors: " + e.getMessage());
        }
        return instructors;
    }
    //create student profile
    public boolean createStudentProfile(int userId, String fullName, String email, String program) {
        String query = "INSERT INTO students (student_id, user_id, full_name, email, program, enrollment_year) " +
                "VALUES (?, ?, ?, ?, ?, YEAR(NOW()))";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setString(3, fullName);
            stmt.setString(4, email);
            stmt.setString(5, program);
            return stmt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            System.out.println("Error creating student profile: " + e.getMessage());
            return false;
        }
    }
    //create instructor profile
    public boolean createInstructorProfile(int userId, String fullName, String email, String department) {
        String query = "INSERT INTO instructors (instructor_id, user_id, full_name, email, department) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setString(3, fullName);
            stmt.setString(4, email);
            stmt.setString(5, department);
            return stmt.executeUpdate() > 0;

        }
        catch (SQLException e) {
            System.out.println("Error creating instructor profile: " + e.getMessage());
            return false;
        }
    }
    //delete the student profile
    public boolean deleteStudentProfile(int userId) {
        String query = "DELETE FROM students WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            return true;

        }
        catch (SQLException e) {
            System.out.println("Error deleting student profile: " + e.getMessage());
            return false;
        }
    }
    //delete the instructor profile
    public boolean deleteInstructorProfile(int userId) {
        String query = "DELETE FROM instructors WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            return true;
        }
        catch (SQLException e) {
            System.out.println("Error deleting instructor profile: " + e.getMessage());
            return false;
        }
    }
}