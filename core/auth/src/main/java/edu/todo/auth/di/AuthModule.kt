package edu.todo.auth.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.tink.AeadSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import edu.todo.auth.api.UserPreferences
import androidx.datastore.dataStoreFile
import edu.todo.auth.api.TokenManager
import edu.todo.auth.impl.CryptoManager
import edu.todo.auth.impl.TokenManagerImpl
import edu.todo.auth.impl.UserPreferencesSerializer
import jakarta.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context, cryptoManager: CryptoManager
    ): DataStore<UserPreferences> {
        val appIoContext = Dispatchers.IO + SupervisorJob()

        val authenticatedSerializer = AeadSerializer(
            aead = cryptoManager.aead,
            wrappedSerializer = UserPreferencesSerializer,
            associatedData = "user_prefs.pb".encodeToByteArray()
        )
        val storage = FileStorage(
            produceFile = { context.dataStoreFile("user_prefs.pb") },
            serializer = authenticatedSerializer
        )

        return DataStore.Builder(
            storage = storage, context = appIoContext
        ).build()
    }

    @Provides
    @Singleton
    fun provideTokenManager(dataStore: DataStore<UserPreferences>): TokenManager =
        TokenManagerImpl(dataStore)
}