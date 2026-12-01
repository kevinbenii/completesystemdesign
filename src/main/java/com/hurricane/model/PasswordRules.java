package com.hurricane.model;

/**
 * Password rules for new accounts.
 */
public class PasswordRules {

    /** Returns what is missing, or null if the password is fine */
    public static String check(String password) {
        if (password == null || password.length() < 12) {
            return "Password must be at least 12 characters.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password needs an uppercase letter.";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password needs a lowercase letter.";
        }
        if (!password.matches(".*[0-9].*")) {
            return "Password needs a number.";
        }
        if (!password.matches(".*[^A-Za-z0-9].*")) {
            return "Password needs a special character.";
        }
        return null;
    }
}
