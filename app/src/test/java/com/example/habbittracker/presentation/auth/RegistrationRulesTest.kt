package com.example.habbittracker.presentation.auth

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RegistrationRulesTest {
    @Test fun nameLimits() {
        assertNotNull(RegistrationRules.nameError(" "))
        assertNull(RegistrationRules.nameError("я".repeat(80)))
        assertNotNull(RegistrationRules.nameError("я".repeat(81)))
    }

    @Test fun emailLimits() {
        assertNotNull(RegistrationRules.emailError("", true))
        assertNotNull(RegistrationRules.emailError("a@", false))
        assertNull(RegistrationRules.emailError("a".repeat(249) + "@b.ru", true))
        assertNotNull(RegistrationRules.emailError("a".repeat(250) + "@b.ru", true))
    }

    @Test fun passwordIsNotTrimmed() {
        assertNotNull(RegistrationRules.passwordError("      "))
        assertNotNull(RegistrationRules.passwordError("abcde"))
        assertNull(RegistrationRules.passwordError("abcde "))
    }

    @Test fun passwordLimitUsesUtf8Bytes() {
        for (limit in listOf("a".repeat(72), "я".repeat(36), "🌱".repeat(18))) {
            assertNull(RegistrationRules.passwordError(limit))
            assertNotNull(RegistrationRules.passwordError(limit + "a"))
        }
    }
}
