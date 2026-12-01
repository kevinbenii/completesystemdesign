package com.hurricane.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Tests for the password rules on new accounts.
 *
 * +------------------------------+----------------------------------------+
 * | Test                         | Reasoning                              |
 * +------------------------------+----------------------------------------+
 * | Valid password               |                                        |
 * | Exactly 12 characters        |                                        |
 * | 11 characters                |                                        |
 * | Empty password               |                                        |
 * | Null password                |                                        |
 * | No uppercase letter          |                                        |
 * | No lowercase letter          |                                        |
 * | No number                    |                                        |
 * | No special character         |                                        |
 * +------------------------------+----------------------------------------+
 *
 * @author Kevin Beni
 */
public class PasswordRulesTest {

    @Test
    public void testCheckValidPasswordReturnsNull() {
        assertNull(PasswordRules.check("Hurricane2026!"));
    }

    @Test
    public void testCheckExactlyTwelveCharactersReturnsNull() {
        assertNull(PasswordRules.check("Abcdefgh12!x"));
    }

    @Test
    public void testCheckElevenCharactersIsTooShort() {
        assertEquals("Password must be at least 12 characters.", PasswordRules.check("Abcdefg12!x"));
    }

    @Test
    public void testCheckEmptyPasswordIsTooShort() {
        assertEquals("Password must be at least 12 characters.", PasswordRules.check(""));
    }

    @Test
    public void testCheckNullPasswordIsTooShort() {
        assertEquals("Password must be at least 12 characters.", PasswordRules.check(null));
    }

    @Test
    public void testCheckNoUppercaseNeedsUppercase() {
        assertEquals("Password needs an uppercase letter.", PasswordRules.check("hurricane2026!"));
    }

    @Test
    public void testCheckNoLowercaseNeedsLowercase() {
        assertEquals("Password needs a lowercase letter.", PasswordRules.check("HURRICANE2026!"));
    }

    @Test
    public void testCheckNoNumberNeedsNumber() {
        assertEquals("Password needs a number.", PasswordRules.check("HurricaneSeason!"));
    }

    @Test
    public void testCheckNoSpecialCharacterNeedsSpecial() {
        assertEquals("Password needs a special character.", PasswordRules.check("Hurricane2026"));
    }
}
