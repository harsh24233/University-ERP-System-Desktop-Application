package edu.univ.erp.service;

import org.junit.jupiter.api.*;
import java.sql.*;
import edu.univ.erp.util.ConfigManager;
import edu.univ.erp.auth.service.AuthService;
import edu.univ.erp.domain.User;

//base test file that includes helper functions also
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BaseERPTest {

    protected static Connection authConnection;
    protected static Connection erpConnection;
    protected static AuthService authService;
    protected static StudentService studentService;
    protected static InstructorService instructorService;
    protected static AdminService adminService;

    //test accounts for running all scenarios
    protected static final String ADMIN_USER = "admin1";
    protected static final String ADMIN_PASS = "admin123";
    protected static final String INSTRUCTOR_USER = "inst1";
    protected static final String INSTRUCTOR_PASS = "inst123";
    protected static final String STUDENT1_USER = "stu1";
    protected static final String STUDENT1_PASS = "stu123";
    protected static final String STUDENT2_USER = "stu2";
    protected static final String STUDENT2_PASS = "stu123";

    @BeforeAll
    public static void setUp() throws SQLException {
        System.out.println("\n university erp system test system");
        ConfigManager config = ConfigManager.getInstance();

        //connect to auth database
        authConnection = DriverManager.getConnection(config.getAuthDbUrl(),config.getAuthDbUsername(),config.getAuthDbPassword());

        //connect to erp database
        erpConnection = DriverManager.getConnection(config.getErpDbUrl(),config.getErpDbUsername(),config.getErpDbPassword());

        //initialize all services
        authService = new AuthService();
        studentService = new StudentService();
        instructorService = new InstructorService();
        adminService = new AdminService();

        //ensure maintenance mode is off before starting tests
        setMaintenanceMode(false);
        System.out.println("- PASSED Test environment ready\n");
    }
    @AfterAll
    public static void tearDown() throws SQLException {
        //close both connections
        if (authConnection != null) authConnection.close();
        if (erpConnection != null) erpConnection.close();
        System.out.println("\nALL TESTS COMPLETE\n");
    }
    //turn maintenance mode on or off
    protected static void setMaintenanceMode(boolean on) throws SQLException {
        String query = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_mode'";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setString(1, on ? "ON" : "OFF");
            stmt.executeUpdate();
        }
    }
    //find student profile by user id
    protected static int getStudentIdFromUserId(int userId) throws SQLException {
        String query = "SELECT student_id FROM students WHERE user_id = ?";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("student_id") : -1;
        }
    }
    //find instructor profile by user id
    protected static int getInstructorIdFromUserId(int userId) throws SQLException {
        String query = "SELECT instructor_id FROM instructors WHERE user_id = ?";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("instructor_id") : -1;
        }
    }
    //find any section with available seats
    protected static int findAvailableSection() {
        var sections = studentService.getAvailableSections();
        for (var section : sections) {
            int available = (int) section.get("available");
            if (available > 0) return (int) section.get("section_id");
        }
        return sections.isEmpty() ? -1 : (int) sections.get(0).get("section_id");
    }
    //create forced full section (capacity 0)
    protected static int createFullSection() throws SQLException {
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        int courseId = getFirstCourseId();
        String query = "INSERT INTO sections (course_id, section_number, day_of_week, time_slot, room, capacity, semester, year) " + "VALUES (?, 'FULL', 'Monday', '08:00-09:30', 'Test', 0, 'Fall', 2025)";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, courseId);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            int sectionId = rs.next() ? rs.getInt(1) : -1;
            authService.logout();
            return sectionId;
        }
    }
    //set custom drop deadline offset for testing
    protected static void setDropDeadline(int userId, int sectionId, int daysFromNow) throws SQLException {
        int studentId = getStudentIdFromUserId(userId);
        String query =
                "UPDATE enrollments SET drop_deadline = DATE_ADD(CURRENT_DATE, INTERVAL ? DAY) " +
                        "WHERE student_id = ? AND section_id = ?";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, daysFromNow);
            stmt.setInt(2, studentId);
            stmt.setInt(3, sectionId);
            stmt.executeUpdate();
        }
    }
    //get instructor assigned to section
    protected static int getAssignedInstructor(int sectionId) throws SQLException {
        String query = "SELECT instructor_id FROM sections WHERE section_id = ?";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("instructor_id") : -1;
        }
    }
    //find a section not belonging to instructor
    protected static int findSectionNotOwnedBy(int userId) throws SQLException {
        int instructorId = getInstructorIdFromUserId(userId);
        String query = "SELECT section_id FROM sections WHERE instructor_id != ? OR instructor_id IS NULL LIMIT 1";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, instructorId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("section_id") : -1;
        }
    }
    //get one enrollment from section
    protected static int getFirstEnrollmentFromSection(int sectionId) throws SQLException {
        String query = "SELECT enrollment_id FROM enrollments WHERE section_id = ? LIMIT 1";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("enrollment_id") : -1;
        }
    }
    //check if auth user exists
    protected static boolean userExistsInAuthDB(String username) throws SQLException {
        String query = "SELECT COUNT(*) FROM users_auth WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
    //check if student exists in ERP db
    protected static boolean studentExistsInERPDB(int userId) throws SQLException {
        String query = "SELECT COUNT(*) FROM students WHERE user_id = ?";
        try (PreparedStatement stmt = erpConnection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
    //find user id by username
    protected static int getUserIdFromUsername(String username) throws SQLException {
        String query = "SELECT user_id FROM users_auth WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("user_id") : -1;
        }
    }
    //get course id by code
    protected static int getCourseId(String courseCode) {
        var courses = adminService.getAllCourses();
        for (var course : courses) {
            if (course.get("course_code").equals(courseCode)) {
                return (int) course.get("course_id");
            }
        }
        return -1;
    }
    //get any existing course id
    protected static int getFirstCourseId() {
        var courses = adminService.getAllCourses();
        return courses.isEmpty() ? -1 : (int) courses.get(0).get("course_id");
    }
    //find course that has sections
    protected static int findCourseWithSections() {
        var courses = adminService.getAllCourses();
        return courses.isEmpty() ? -1 : (int) courses.get(0).get("course_id");
    }
    //get most recently created section id
    protected static int getLastCreatedSectionId() throws SQLException {
        String query = "SELECT MAX(section_id) FROM sections";
        try (Statement stmt = erpConnection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            return rs.next() ? rs.getInt(1) : -1;
        }
    }
    //reset failed login attempts
    protected static void resetFailedAttempts(String username) throws SQLException {
        String query = "UPDATE users_auth SET failed_attempts = 0, status = 'ACTIVE' WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.executeUpdate();
        }
    }
    //get failed login attempts count
    protected static int getFailedAttempts(String username) throws SQLException {
        String query = "SELECT failed_attempts FROM users_auth WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("failed_attempts") : 0;
        }
    }
    //get account status for user
    protected static String getUserStatus(String username) throws SQLException {
        String query = "SELECT status FROM users_auth WHERE username = ?";
        try (PreparedStatement stmt = authConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getString("status") : null;
        }
    }
    //find a section that already has enrollments
    protected static int findSectionWithEnrollments() throws SQLException {
        String query = "SELECT section_id FROM enrollments LIMIT 1";
        try (Statement stmt = erpConnection.createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            return rs.next() ? rs.getInt("section_id") : -1;
        }
    }
}
