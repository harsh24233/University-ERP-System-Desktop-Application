package edu.univ.erp.auth.session;

import edu.univ.erp.domain.User;

//its for managing current logged in user
public class UserSession {

    private static UserSession instance;
    private User currentUser;

    private UserSession() {
        // Private constructor for singleton
    }

    /**
     * Get the singleton instance
     */
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    //setter for current user
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    //getter for currently lgoin user
    public User getCurrentUser() {
        return currentUser;
    }

    //check if logged in
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    //for logging out
    public void clearSession() {
        this.currentUser = null;
    }

    //id of currently logged in user
    public int getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : -1;
    }

    //getter for user role
    public String getCurrentUserRole() {
        return currentUser != null ? currentUser.getRole().name() : null;
    }
}