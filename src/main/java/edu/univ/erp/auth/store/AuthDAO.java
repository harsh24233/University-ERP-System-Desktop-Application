package edu.univ.erp.auth.store;
import edu.univ.erp.domain.Role;
import edu.univ.erp.domain.User;
import edu.univ.erp.util.ConfigManager;
import java.sql.*;

//data access object for auth database operations
public class AuthDAO {

    private final ConfigManager config;

    public AuthDAO() {
        this.config = ConfigManager.getInstance();
    }

    //for getting connection of database from config.properties
    private Connection getConnection() throws SQLException {
        String url = config.getAuthDbUrl();
        String username = config.getAuthDbUsername();
        String password = config.getAuthDbPassword();
        return DriverManager.getConnection(url, username, password);
    }

    //username of the user
    public User findUserByUsername(String username) {
        String query = "SELECT user_id, username, role, status FROM users_auth WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            ResultSet rs = statmnt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("status")
                );
            }
        }
        catch (SQLException e) {
            System.err.println("Error finding user: " + e.getMessage());
        }
        return null;
    }

    //password for the particular username
    public String getPasswordHash(String username) {
        String query = "SELECT password_hash FROM users_auth WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            ResultSet rs = statmnt.executeQuery();
            if (rs.next()) {
                return rs.getString("password_hash");
            }
        }
        catch (SQLException e) {
            System.err.println("Error getting password hash: " + e.getMessage());
        }
        return null;
    }

    //last login
    public void updateLastLogin(int userId) {
        String query = "UPDATE users_auth SET last_login = NOW() WHERE user_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {

            statmnt.setInt(1, userId);
            statmnt.executeUpdate();
        }
        catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        }
    }

    //creating a new user in auth database
    public int createUser(String username, Role role, String passwordHash) {
        String query = "INSERT INTO users_auth (username, role, password_hash, status, failed_attempts) VALUES (?, ?, ?, 'ACTIVE', 0)";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statmnt.setString(1, username);
            statmnt.setString(2, role.name());
            statmnt.setString(3, passwordHash);
            int affectedRows = statmnt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = statmnt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }
        return -1;
    }

    //user password updation
    public boolean updatePassword(int userId, String newPasswordHash) {
        String query = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, newPasswordHash);
            statmnt.setInt(2, userId);

            return statmnt.executeUpdate() > 0;
        }
        catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
            return false;
        }
    }

    //getting full name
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
            System.err.println("Error getting full name: " + e.getMessage());
        }
        return null;
    }

    //for the account lockout
    public int getFailedAttempts(String username) {
        String query = "SELECT failed_attempts FROM users_auth WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            ResultSet rs = statmnt.executeQuery();
            if (rs.next()) {
                return rs.getInt("failed_attempts");
            }
        }
        catch (SQLException e) {
            System.err.println("Error getting failed attempts: " + e.getMessage());
        }
        return 0;
    }

    //kitne failed attemps hogye
    public void incrementFailedAttempts(String username) {
        String query = "UPDATE users_auth SET failed_attempts = failed_attempts + 1, last_failed_login = NOW() WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            statmnt.executeUpdate();
            System.out.println("DEBUG: Incremented failed attempts for " + username);
        }
        catch (SQLException e) {
            System.err.println("Error incrementing failed attempts: " + e.getMessage());
        }
    }

    //for resetting failed attemps mainly for lockout
    public void resetFailedAttempts(String username) {
        String query = "UPDATE users_auth SET failed_attempts = 0, last_failed_login = NULL WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            statmnt.executeUpdate();
            System.out.println("DEBUG: Reset failed attempts for " + username);
        }
        catch (SQLException e) {
            System.err.println("Error resetting failed attempts: " + e.getMessage());
        }
    }

    //lock the account
    public void lockAccount(String username) {
        String query = "UPDATE users_auth SET status = 'LOCKED', locked_at = NOW() WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            statmnt.executeUpdate();
            System.out.println("DEBUG: Account locked for " + username);
        }
        catch (SQLException e) {
            System.err.println("Error locking account: " + e.getMessage());
        }
    }

    //checker to check if account is locked
    public boolean isAccountLocked(String username) {
        String query = "SELECT status FROM users_auth WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            ResultSet rs = statmnt.executeQuery();
            if (rs.next()) {
                return "LOCKED".equals(rs.getString("status"));
            }
        }
        catch (SQLException e) {
            System.err.println("Error checking lock status: " + e.getMessage());
        }

        return false;
    }

    //unlock the account
    public boolean unlockAccount(String username) {
        String query = "UPDATE users_auth SET status = 'ACTIVE', failed_attempts = 0, last_failed_login = NULL, locked_at = NULL WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement statmnt = conn.prepareStatement(query)) {
            statmnt.setString(1, username);
            int rowsAffected = statmnt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("DEBUG: Account unlocked for " + username);
                return true;
            }
            else {
                System.err.println("DEBUG: No account found to unlock for " + username);
                return false;
            }
        }
        catch (SQLException e) {
            System.err.println("Error unlocking account: " + e.getMessage());
            return false;
        }
    }
}