package edu.univ.erp.service;

import edu.univ.erp.domain.User;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Login and Authentication Tests")
public class LoginAndAuthTest extends BaseERPTest {

    @Test
    @Order(1)
    @DisplayName("A1: Wrong password is rejected")
    public void testWrongPasswordRejected() {
        //test login fails with wrong password
        System.out.println("\nTest A1: Wrong Password Rejection");
        User result = authService.login("admin1", "wrongpassword");
        assertNull(result, "Login should fail with wrong password");
        System.out.println("- PASSED Wrong password correctly rejected");
    }

    @Test
    @Order(2)
    @DisplayName("A2: Correct login for all roles")
    public void testCorrectLogin() {
        //test login works for all roles
        System.out.println("\nTest A2: Correct Login");
        User admin = authService.login(ADMIN_USER, ADMIN_PASS);
        assertNotNull(admin);
        assertEquals("ADMIN", admin.getRole().name());
        authService.logout();
        User instructor = authService.login(INSTRUCTOR_USER, INSTRUCTOR_PASS);
        assertNotNull(instructor);
        assertEquals("INSTRUCTOR", instructor.getRole().name());
        authService.logout();
        User student = authService.login(STUDENT1_USER, STUDENT1_PASS);
        assertNotNull(student);
        assertEquals("STUDENT", student.getRole().name());
        System.out.println("- PASSED All role logins successful");
        authService.logout();
    }
}
