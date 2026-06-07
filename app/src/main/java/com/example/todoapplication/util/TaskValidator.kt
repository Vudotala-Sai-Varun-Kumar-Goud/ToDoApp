package com.example.todoapplication.util

object TaskValidator {
    private const val TITLE_MIN = 3
    private const val TITLE_MAX = 50
    private const val DESC_MAX = 200

    data class Result(
        val titleError: String? = null,
        val descError: String? = null
    ) {
        val isValid: Boolean get() = titleError == null && descError == null
    }

    fun validate(title: String, desc: String): Result {
        val t = title.trim()
        val d = desc.trim()

        val titleError = when {
            t.isEmpty() -> "Title cannot be empty"
            t.length < TITLE_MIN -> "Title must be at least $TITLE_MIN characters"
            t.length > TITLE_MAX -> "Title must be at most $TITLE_MAX characters"
            else -> null
        }

        val descError = when {
            d.length > DESC_MAX -> "Description must be at most $DESC_MAX characters"
            else -> null
        }

        return Result(titleError = titleError, descError = descError)
    }
}