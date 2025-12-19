package edu.univ.erp.auth.hash;

import org.mindrot.jbcrypt.BCrypt;

//handles password hashing and verification using BCrypt

public class PasswordManager {

    // how strong the hash should be
    private static final int WORK_FACTOR = 10;

    // turns a normal password into a secure hashed version
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORK_FACTOR));
    }
    // checks if the entered password matches the saved hashed one
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        }
        catch (Exception e) {
            return false;
        }
    }

    // makes sure the password meets basic rules (like minimum length)
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        return true;
    }
}