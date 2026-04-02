package edu.todo.network.interceptors

import edu.todo.auth.api.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 1. Fetch the token from DataStore (Blocking the network thread briefly)
        val token = runBlocking {
            tokenManager.accessToken.firstOrNull()
        }

        // 2. If no token exists, proceed with original request (e.g., for Login/Register)
        if (token.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        // 3. Attach the Bearer token
        val authenticatedRequest =
            originalRequest.newBuilder().header("Authorization", "Bearer $token")
                .header("Accept", "application/json").build()

        return chain.proceed(authenticatedRequest)
    }
}