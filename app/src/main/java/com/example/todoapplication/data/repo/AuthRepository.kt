package com.example.todoapplication.data.repo

import com.example.todoapplication.data.local.UserDao
import com.example.todoapplication.data.local.UserEntity
import com.example.todoapplication.security.PasswordHasher

class AuthRepository(
    private val userDao: UserDao
) {

    suspend fun registerUser(
        name: String,
        email: String,
        password: String
    ): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()

        val existingUser = userDao.getUserByEmail(normalizedEmail)
        if (existingUser != null) {
            return Result.failure(IllegalArgumentException("User already exists"))
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)

        val user = UserEntity(
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = hash,
            passwordSalt = salt
        )

        userDao.insertUser(user)
        return Result.success(Unit)
    }

    suspend fun login(
        email: String,
        password: String
    ): Boolean {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(normalizedEmail) ?: return false

        return PasswordHasher.verifyPassword(
            password = password,
            saltBase64 = user.passwordSalt,
            expectedHashBase64 = user.passwordHash
        )
    }

    suspend fun isUserRegistered(email: String): Boolean {
        return userDao.getUserByEmail(email.trim().lowercase()) != null
    }
}
