package edu.univ.erp.ui.auth;

import org.mindrot.jbcrypt.BCrypt;

public class TestHash {
    public static void main(String[] args) {
        // Generate hashes
        String h1 = BCrypt.hashpw("admin123", BCrypt.gensalt(10));
        String h2 = BCrypt.hashpw("inst123", BCrypt.gensalt(10));
        String h3 = BCrypt.hashpw("stu123", BCrypt.gensalt(10));

        // Print SQL
        System.out.println("USE univ_auth_db;");
        System.out.println("SET SQL_SAFE_UPDATES = 0;");
        System.out.println("DELETE FROM users_auth;");
        System.out.println("INSERT INTO users_auth (username, role, password_hash, status) VALUES");
        System.out.println("('admin1', 'ADMIN', '" + h1 + "', 'ACTIVE'),");
        System.out.println("('inst1', 'INSTRUCTOR', '" + h2 + "', 'ACTIVE'),");
        System.out.println("('stu1', 'STUDENT', '" + h3 + "', 'ACTIVE'),");
        System.out.println("('stu2', 'STUDENT', '" + h3 + "', 'ACTIVE');");
        System.out.println("SET SQL_SAFE_UPDATES = 1;");
        System.out.println("\n========================================\n");

        //verification
        System.out.println("Verification:");
        System.out.println("admin123 check: " + BCrypt.checkpw("admin123", h1));
        System.out.println("inst123 check: " + BCrypt.checkpw("inst123", h2));
        System.out.println("stu123 check: " + BCrypt.checkpw("stu123", h3));
    }
}