package com.example.todoapplication.validation

import android.content.Context
import android.util.Patterns
import com.example.todoapplication.R

// =======================================================
// Task Validations
// =======================================================

fun String.validateTitle(context: Context): String? {
    val value = trim()
    return when {
        value.isEmpty() -> context.getString(R.string.error_title_required)
        value.length < 3 -> context.getString(R.string.error_title_min_length)
        else -> null
    }
}

fun String.validateDescription(context: Context): String? {
    val value = trim()
    return when {
        value.length > 200 -> context.getString(R.string.error_description_too_long)
        else -> null
    }
}

fun Long?.validateDueDateTime(context: Context): String? {
    return when {
        this != null && this < System.currentTimeMillis() ->
            context.getString(R.string.invalid_past_datetime)
        else -> null
    }
}

fun Boolean.validateReminder(
    dueDateTimeMillis: Long?,
    context: Context
): String? {
    return when {
        this && dueDateTimeMillis == null ->
            context.getString(R.string.error_reminder_requires_datetime)
        else -> null
    }
}

fun String.isTitleValid(): Boolean {
    val value = trim()
    return value.isNotEmpty() && value.length >= 3
}

fun String.isDescriptionValid(): Boolean {
    return trim().length <= 200
}

fun Long?.isDueDateTimeValid(): Boolean {
    return this == null || this >= System.currentTimeMillis()
}

fun Boolean.isReminderValid(dueDateTimeMillis: Long?): Boolean {
    return !this || dueDateTimeMillis != null
}

// =======================================================
// Authentication Validations
// =======================================================

fun String.validateName(context: Context): String? {
    val value = trim()
    return when {
        value.isEmpty() -> context.getString(R.string.error_name_required)
        value.length < 3 -> context.getString(R.string.error_name_min_length)
        else -> null
    }
}

fun String.validateEmail(context: Context): String? {
    val value = trim()
    return when {
        value.isEmpty() -> context.getString(R.string.error_email_required)
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() ->
            context.getString(R.string.error_invalid_email)
        else -> null
    }
}

/**
 * Use this for Registration screen
 * Shows all password validation errors at once
 */
fun String.validatePassword(context: Context): String? {
    val value = trim()
    val errors = mutableListOf<String>()

    if (value.isEmpty()) {
        errors.add(context.getString(R.string.error_password_required))
    } else {
        if (value.length < 8) {
            errors.add(context.getString(R.string.error_password_min_length))
        }
        if (!value.any { it.isUpperCase() }) {
            errors.add(context.getString(R.string.error_password_uppercase))
        }
        if (!value.any { it.isLowerCase() }) {
            errors.add(context.getString(R.string.error_password_lowercase))
        }
        if (!value.any { it.isDigit() }) {
            errors.add(context.getString(R.string.error_password_digit))
        }
        if (!value.any { !it.isLetterOrDigit() }) {
            errors.add(context.getString(R.string.error_password_special))
        }
    }

    return if (errors.isEmpty()) {
        null
    } else {
        errors.joinToString(separator = "\n• ", prefix = "• ")
    }
}

/**
 * Use this for Login screen
 * Only checks whether password is entered
 */
fun String.validateLoginPassword(context: Context): String? {
    return when {
        trim().isEmpty() -> context.getString(R.string.error_password_required)
        else -> null
    }
}

fun String.validateConfirmPassword(
    password: String,
    context: Context
): String? {
    return when {
        trim().isEmpty() -> context.getString(R.string.error_confirm_password_required)
        this != password -> context.getString(R.string.error_password_mismatch)
        else -> null
    }
}

fun String.isNameValid(): Boolean {
    val value = trim()
    return value.isNotEmpty() && value.length >= 3
}

fun String.isEmailValid(): Boolean {
    val value = trim()
    return value.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(value).matches()
}

fun String.isPasswordValid(): Boolean {
    val value = trim()
    return value.length >= 8 &&
            value.any { it.isUpperCase() } &&
            value.any { it.isLowerCase() } &&
            value.any { it.isDigit() } &&
            value.any { !it.isLetterOrDigit() }
}

fun String.isLoginPasswordValid(): Boolean {
    return trim().isNotEmpty()
}

fun String.isConfirmPasswordValid(password: String): Boolean {
    return trim().isNotEmpty() && this == password
}
