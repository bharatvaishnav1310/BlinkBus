package com.blinkbus.app.ui.auth

import android.util.Patterns

/**
 * Exact 1:1 port of StudySphere_2's AuthInputValidator.
 */
object AuthInputValidator {

    fun validateEmail(rawEmail: String): String? {
        val email = rawEmail.trim()
        if (email.isEmpty()) return "Please enter your email address"
        if (email.any { it.isWhitespace() }) return "Email address cannot contain spaces"

        val atCount = email.count { it == '@' }
        if (atCount == 0) return "Email must include an '@' symbol"
        if (atCount > 1) return "Email can only contain one '@' symbol"

        val local = email.substringBefore('@')
        val domain = email.substringAfter('@')

        if (local.isEmpty()) return "Enter a name before the '@' symbol"
        if (domain.isEmpty()) return "Enter a domain after '@' (e.g. gmail.com)"
        if (!domain.contains('.')) return "Include a domain extension (e.g. .com)"
        if (domain.startsWith('.') || domain.endsWith('.') || domain.contains("..")) {
            return "Enter a valid domain name (e.g. gmail.com)"
        }

        val tld = domain.substringAfterLast('.')
        if (tld.length < 2 || !tld.all { it.isLetter() }) {
            return "Domain extension must be at least 2 letters"
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Please enter a valid email address (e.g. name@domain.com)"
        }
        return null
    }

    /** Optional phone number: blank is valid; if entered, must be exactly 10 digits. */
    fun validateOptionalPhone(rawPhone: String): String? {
        val phone = rawPhone.trim()
        if (phone.isEmpty()) return null

        val allowedChars = phone.all { it.isDigit() || it in "+-() " }
        if (!allowedChars || phone.indexOf('+') > 0) {
            return "Enter a valid phone number"
        }

        val digitCount = phone.count { it.isDigit() }
        if (digitCount != 10) {
            return "Phone number must be exactly 10 digits"
        }
        return null
    }
}

