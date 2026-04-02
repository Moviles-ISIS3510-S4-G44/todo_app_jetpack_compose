package edu.todo.auth

import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.tink.AeadSerializer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import edu.todo.auth.impl.CryptoManager
import edu.todo.auth.impl.UserPreferencesSerializer
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.test.runTest

@RunWith(AndroidJUnit4::class)
class CryptoIntegrityTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun verify_file_is_encrypted_on_disk() = runTest {
        val cryptoManager = CryptoManager(context)
        val fileName = "secret_prefs.pb"
        val file = context.filesDir.resolve(fileName)

        val dataStore = DataStore.Builder(
            storage = FileStorage(
                produceFile = { file }, serializer = AeadSerializer(
                    aead = cryptoManager.aead,
                    wrappedSerializer = UserPreferencesSerializer,
                    associatedData = fileName.encodeToByteArray()
                )
            ), context = Dispatchers.IO + SupervisorJob()
        ).build()

        val secretToken = "super_secret_jwt_12345"
        dataStore.updateData { it.copy(access_token = secretToken) }

        assertTrue("File was not created", file.exists())

        val rawBytes = file.readBytes()
        assertTrue("Encrypted file is empty", rawBytes.isNotEmpty())

        val rawString = rawBytes.toString(Charsets.UTF_8)
        assertFalse(
            "Security Breach: Sensitive data found in plain text on disk!",
            rawString.contains(secretToken)
        )

        val plainBytes = secretToken.toByteArray()
        assertFalse(
            "Encrypted data should not resemble plaintext", rawBytes.contentEquals(plainBytes)
        )
    }
}