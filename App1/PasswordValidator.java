/**
 * Validates password strength during registration.
 * Rules: minimum 8 characters, at least 1 digit, at least 1 special character.
 */
public class PasswordValidator {

    /**
     * Returns null if password is strong enough, otherwise returns
     * a human-readable error message describing what's wrong.
     */
    public static String validate(String password) {
        if (password == null || password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }

        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (!Character.isLetterOrDigit(c)) {
                // Any character that is not a letter or digit counts as a special character
                hasSpecial = true;
            }
        }

        if (!hasDigit) {
            return "Password must contain at least one number (0-9).";
        }
        if (!hasSpecial) {
            return "Password must contain at least one special character (!@#$%^&* etc.).";
        }

        return null; // Password is strong enough
    }
}
