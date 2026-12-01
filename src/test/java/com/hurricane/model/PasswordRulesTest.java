package com.hurricane.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests for the password rules on new accounts.
 *
 * +------------------------------+----------------------------------------+
 * | Test                         | Reasoning                              |
 * +------------------------------+----------------------------------------+
 * | Valid password               | A password with every rule should pass |
 * | Exactly 12 characters        | 12 is the minimum, so it should pass   |
 * | 11 characters                | One under the minimum should fail      |
 * | Empty password               | An empty password should fail          |
 * | Null password                | Null should fail, not crash            |
 * | No uppercase letter          | An uppercase letter is required        |
 * | No lowercase letter          | A lowercase letter is required         |
 * | No number                    | A number is required                   |
 * | No special character         | A special character is required        |
 * | hasLength, 12 characters     | 12 characters meets the length rule    |
 * | hasLength, 11 characters     | 11 characters is too short             |
 * | hasUppercase, has one        | A capital letter should be found       |
 * | hasUppercase, none           | No capital letter should fail          |
 * | hasLowercase, has one        | A lowercase letter should be found     |
 * | hasLowercase, none           | No lowercase letter should fail        |
 * | hasNumber, has one           | A digit should be found                |
 * | hasNumber, none              | No digit should fail                   |
 * | hasSpecial, has one          | A symbol should be found               |
 * | hasSpecial, none             | No symbol should fail                  |
 * | hasSpecial, null             | Null should fail, not crash            |
 * | matches, same text           | Two equal passwords should match       |
 * | matches, different text      | Different passwords should not match   |
 * | matches, different case      | Case matters, so it should not match   |
 * | matches, confirm empty       | An empty confirm box should not match  |
 * | matches, both empty          | Nothing typed yet should not match     |
 * | matches, null                | Null should fail, not crash            |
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

    @Test
    public void testHasLengthTwelveCharactersIsTrue() {
        assertTrue(PasswordRules.hasLength("abcdefghijkl"));
    }

    @Test
    public void testHasLengthElevenCharactersIsFalse() {
        assertFalse(PasswordRules.hasLength("abcdefghijk"));
    }

    @Test
    public void testHasUppercaseWithCapitalIsTrue() {
        assertTrue(PasswordRules.hasUppercase("storm Ready"));
    }

    @Test
    public void testHasUppercaseAllLowercaseIsFalse() {
        assertFalse(PasswordRules.hasUppercase("storm ready"));
    }

    @Test
    public void testHasLowercaseWithLowercaseIsTrue() {
        assertTrue(PasswordRules.hasLowercase("STORM rEADY"));
    }

    @Test
    public void testHasLowercaseAllUppercaseIsFalse() {
        assertFalse(PasswordRules.hasLowercase("STORM READY"));
    }

    @Test
    public void testHasNumberWithDigitIsTrue() {
        assertTrue(PasswordRules.hasNumber("Category 5"));
    }

    @Test
    public void testHasNumberNoDigitsIsFalse() {
        assertFalse(PasswordRules.hasNumber("Category Five"));
    }

    @Test
    public void testHasSpecialWithSymbolIsTrue() {
        assertTrue(PasswordRules.hasSpecial("Storm#5"));
    }

    @Test
    public void testHasSpecialLettersAndNumbersOnlyIsFalse() {
        assertFalse(PasswordRules.hasSpecial("Storm5"));
    }

    @Test
    public void testHasSpecialNullIsFalse() {
        assertFalse(PasswordRules.hasSpecial(null));
    }

    @Test
    public void testMatchesSameTextIsTrue() {
        assertTrue(PasswordRules.matches("Hurricane#2026", "Hurricane#2026"));
    }

    @Test
    public void testMatchesDifferentTextIsFalse() {
        assertFalse(PasswordRules.matches("Hurricane#2026", "Hurricane#2025"));
    }

    @Test
    public void testMatchesDifferentCaseIsFalse() {
        assertFalse(PasswordRules.matches("Hurricane#2026", "hurricane#2026"));
    }

    @Test
    public void testMatchesEmptyConfirmIsFalse() {
        assertFalse(PasswordRules.matches("Hurricane#2026", ""));
    }

    @Test
    public void testMatchesBothEmptyIsFalse() {
        assertFalse(PasswordRules.matches("", ""));
    }

    @Test
    public void testMatchesNullIsFalse() {
        assertFalse(PasswordRules.matches(null, null));
    }
}
