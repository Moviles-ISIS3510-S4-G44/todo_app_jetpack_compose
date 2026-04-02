package edu.todo.auth

import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.tink.AeadSerializer
import app.cash.turbine.test
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import edu.todo.auth.api.UserPreferences
import edu.todo.auth.impl.TokenManagerImpl
import edu.todo.auth.impl.UserPreferencesSerializer
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder


@OptIn(ExperimentalCoroutinesApi::class)
class TokenManagerTest {
    @get:Rule
    val tmpFolder = TemporaryFolder()

    private lateinit var testDataStore: DataStore<UserPreferences>
    private lateinit var tokenManager: TokenManagerImpl
    private val testScope = TestScope()


    @Before
    fun setup() {
        AeadConfig.register()

        val keysetHandle = KeysetHandle.generateNew(
            KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM)
        )

        val aead = keysetHandle.getPrimitive(
            RegistryConfiguration.get(), Aead::class.java
        )

        val serializer = AeadSerializer(
            aead = aead,
            wrappedSerializer = UserPreferencesSerializer,
            associatedData = "test_prefs.pb".encodeToByteArray()
        )

        val testFile = tmpFolder.newFile("test_prefs.pb")
        val storage = FileStorage(
            produceFile = { testFile }, serializer = serializer
        )

        testDataStore = DataStore.Builder(
            storage = storage, context = testScope.coroutineContext
        ).build()

        tokenManager = TokenManagerImpl(testDataStore)
    }

    @Test
    fun `saveTokens updates the flow with new values`() = testScope.runTest {
        tokenManager.saveTokens("access123", "refresh456")

        tokenManager.accessToken.test {
            assertEquals("access123", awaitItem())
        }

        tokenManager.isLoggedIn.test {
            assertEquals(true, awaitItem())
        }
    }

    @Test
    fun `clearAuth resets all fields to default`() = testScope.runTest {
        tokenManager.saveTokens("access", "refresh")
        tokenManager.clearAuth()

        tokenManager.accessToken.test {
            assertEquals("", awaitItem())
        }

        tokenManager.isLoggedIn.test {
            assertEquals(false, awaitItem())
        }
    }
}