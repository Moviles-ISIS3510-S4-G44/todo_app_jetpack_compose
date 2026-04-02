package edu.todo.auth.impl

import androidx.datastore.core.DataStore
import edu.todo.auth.api.TokenManager
import edu.todo.auth.api.UserPreferences
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

@Singleton
class TokenManagerImpl @Inject constructor(
    private val dataStore: DataStore<UserPreferences>
) : TokenManager {

    override val accessToken: Flow<String> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(UserPreferences())
        } else {
            throw exception
        }
    }.map { it.access_token }

    override val isLoggedIn: Flow<Boolean> = dataStore.data.map { it.is_logged_in }

    override suspend fun saveTokens(access: String, refresh: String) {
        dataStore.updateData { current ->
            current.copy(
                access_token = access, refresh_token = refresh, is_logged_in = true
            )
        }
    }


    override suspend fun clearAuth() {
        dataStore.updateData {
            UserPreferences()
        }
    }
}