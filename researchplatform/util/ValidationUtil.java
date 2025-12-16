package Com.researchplatform.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    /**
     * @param args
     */
    public static void main(String[] args) {
        // Test the validation methods
        System.out.println("Username 'john_doe' valid: " + isValidUsername("john_doe"));
        System.out.println("Email 'test@example.com' valid: " + isValidEmail("test@example.com"));
        System.out.println("Password '123456' valid: " + isValidPassword("123456"));
    }

    public static boolean isValidUsername(String username) {
        // Username should be 3-20 characters long, contain only letters, numbers, underscores, and hyphens
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        String usernamePattern = "^[a-zA-Z0-9_-]{3,20}$";
        return Pattern.matches(usernamePattern, username.trim());
    }

    public static boolean isValidPassword(String password) {
        // Password should be at least 6 characters long
        if (password == null) {
            return false;
        }
        return password.length() >= 6;
    }

    public static boolean isValidEmail(String email) {
        // Basic email validation pattern
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        return Pattern.matches(emailPattern, email.trim());
    }
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        // Check for at least one uppercase letter
        if (!Pattern.compile("[A-Z]").matcher(password).find()) {
            return false;
        }
        
        // Check for at least one lowercase letter
        if (!Pattern.compile("[a-z]").matcher(password).find()) {
            return false;
        }
        
        // Check for at least one digit
        if (!Pattern.compile("[0-9]").matcher(password).find()) {
            return false;
        }
        
        return true;
    }

    public static boolean isValidFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return false;
        }
        // Allow letters, spaces, hyphens, and apostrophes
        String namePattern = "^[a-zA-Z\\s\\-'.]{2,50}$";
        return Pattern.matches(namePattern, fullName.trim());
    }
}