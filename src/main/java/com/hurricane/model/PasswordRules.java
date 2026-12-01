package com.hurricane.model;

/**
 * Password rules for new accounts.
 */
public class PasswordRules {

    /** True if the password has at least 12 characters */
    public static boolean hasLength(String password) {
        return password != null && password.length() >= 12;
    }

    /** True if the password has an uppercase letter */
    public static boolean hasUppercase(String password) {
        return password != null && password.matches(".*[A-Z].*");
    }

    /** True if the password has a lowercase letter */
    public static boolean hasLowercase(String password) {
        return password != null && password.matches(".*[a-z].*");
    }

    /** True if the password has a number */
    public static boolean hasNumber(String password) {
        return password != null && password.matches(".*[0-9].*");
    }

    /** True if the password has a character that is not a letter or number */
    public static boolean hasSpecial(String password) {
        return password != null && password.matches(".*[^A-Za-z0-9].*");
    }

    /** True if the confirm box is filled in and matches the password */
    public static boolean matches(String password, String confirm) {
        return password != null && !password.isEmpty() && password.equals(confirm);
    }

    /** Returns what is missing, or null if the password is fine */
    public static String check(String password) {
        if (!hasLength(password)) {
            return "Password must be at least 12 characters.";
        }
        if (!hasUppercase(password)) {
            return "Password needs an uppercase letter.";
        }
        if (!hasLowercase(password)) {
            return "Password needs a lowercase letter.";
        }
        if (!hasNumber(password)) {
            return "Password needs a number.";
        }
        if (!hasSpecial(password)) {
            return "Password needs a special character.";
        }
        return null;
    }
}
