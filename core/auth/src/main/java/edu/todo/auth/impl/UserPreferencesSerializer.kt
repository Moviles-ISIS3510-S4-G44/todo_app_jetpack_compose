package edu.todo.auth.impl

import androidx.datastore.core.Serializer
import edu.todo.auth.api.UserPreferences
import java.io.InputStream
import java.io.OutputStream

object UserPreferencesSerializer : Serializer<UserPreferences> {
    override val defaultValue: UserPreferences = UserPreferences()

    override suspend fun readFrom(input: InputStream): UserPreferences = try {
        UserPreferences.ADAPTER.decode(input)
    } catch (e: Exception) {
        defaultValue
    }

    override suspend fun writeTo(t: UserPreferences, output: OutputStream) =
        UserPreferences.ADAPTER.encode(output, t)
}