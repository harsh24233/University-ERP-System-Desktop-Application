package edu.univ.erp.auth.service;

import edu.univ.erp.auth.hash.PasswordManager;
import edu.univ.erp.auth.session.UserSession;
import edu.univ.erp.auth.store.AuthDAO;
import edu.univ.erp.domain.User;

//authentication service - handles login, logout, password management
public class AuthService {

    private final AuthDAO authDAO;
    private static final int MAX_FAILED_ATTEMPTS = 5;

    public AuthService() {
        this.authDAO = new AuthDAO();
    }
    //login a user with username and password
    //@return User object if successful, null otherwise

    public User login(String username, String password) {
        //password locked h ya nhi
        if (authDAO.isAccountLocked(username)) {
            System.out.println("DEBUG: Account is locked for " + username);
            return null;
        }

        //get user from database
        User user = authDAO.findUserByUsername(username);
        if (user == null) {
            System.out.println("DEBUG: User not found: " + username);
            return null;
        }

        //password hasher
        String storedHash = authDAO.getPasswordHash(username);
        if (storedHash == null) {
            System.out.println("DEBUG: No password hash found for " + username);
            return null;
        }

        //verifying the actual password
        boolean passwordMatches = PasswordManager.verifyPassword(password, storedHash);

        if (passwordMatches) {
            //reset failed attempts on successful login
            authDAO.resetFailedAttempts(username);

            //update last login timestamp
            authDAO.updateLastLogin(user.getUserId());

            //load full name from ERP database
            String fullName = authDAO.getFullName(user.getUserId(), user.getRole().name());
            user.setFullName(fullName != null ? fullName : username);

            //set current session
            UserSession.getInstance().setCurrentUser(user);

            System.out.println("DEBUG: Login successful for " + username);
            return user;
        }
        else {
            //increment failed attempts
            authDAO.incrementFailedAttempts(username);

            //check if we need to lock the account
            int failedAttempts = authDAO.getFailedAttempts(username);
            System.out.println("DEBUG: Failed attempts for " + username + ": " + failedAttempts);

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                authDAO.lockAccount(username);
                System.out.println("DEBUG: Account locked due to too many failed attempts");
            }

            return null;
        }
    }

    //logout current user
    public void logout() {
        UserSession.getInstance().clearSession();
        System.out.println("DEBUG: User logged out");
    }

    //change password for a user
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        //validate new password
        if (!PasswordManager.isValidPassword(newPassword)) {
            return false;
        }

        //get current user
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null || currentUser.getUserId() != userId) {
            return false;
        }

        //verify old password
        String storedHash = authDAO.getPasswordHash(currentUser.getUsername());
        if (storedHash == null || !PasswordManager.verifyPassword(oldPassword, storedHash)) {
            return false;
        }

        //hash new password
        String newHash = PasswordManager.hashPassword(newPassword);

        //update password
        return authDAO.updatePassword(userId, newHash);
    }

    //hash password
    public String hashPassword(String password) {
        return PasswordManager.hashPassword(password);
    }


    //get current password
    public User getCurrentUser() {
        return UserSession.getInstance().getCurrentUser();
    }

    //user logged in hai ya nhi
    public boolean isLoggedIn() {
        return UserSession.getInstance().isLoggedIn();
    }

    //is account really locked or no?
    public boolean isAccountLocked(String username) {
        return authDAO.isAccountLocked(username);
    }

    //total login attempts left before locking the account
    public int getRemainingAttempts(String username) {
        int failedAttempts = authDAO.getFailedAttempts(username);
        return Math.max(0, MAX_FAILED_ATTEMPTS - failedAttempts);
    }
}