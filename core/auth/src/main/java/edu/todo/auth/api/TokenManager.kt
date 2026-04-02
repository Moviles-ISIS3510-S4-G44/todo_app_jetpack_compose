package edu.todo.auth.api

import kotlinx.coroutines.flow.Flow

interface TokenManager {

    val accessToken: Flow<String>

    val isLoggedIn: Flow<Boolean>

    suspend fun saveTokens(access: String, refresh: String)

    suspend fun clearAuth()
}