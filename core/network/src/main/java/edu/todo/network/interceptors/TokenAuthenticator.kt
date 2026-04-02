package edu.todo.network.interceptors

import edu.todo.auth.api.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    // Optional: Inject a lazy 'AuthApiService' here if you want to perform a refresh call
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // 1. Check if we've already tried to authenticate this specific request
        // This prevents an infinite loop if the server keeps returning 401
        if (response.responseCount > 2) {
            return null
        }

        return runBlocking {
            // 2. Logic: In a real app, you would call your Refresh API here using the Refresh Token.
            // For now, if the token is dead, we wipe the session to trigger a logout in the UI.
            tokenManager.clearAuth()

            // 3. Returning null tells OkHttp to stop retrying and return the 401 to the caller
            null
        }
    }

    /**
     * Helper to count how many times this specific request has been retried
     */
    private val Response.responseCount: Int
        get() {
            var result = 1
            var r = priorResponse
            while (r != null) {
                result++
                r = r.priorResponse
            }
            return result
        }
}