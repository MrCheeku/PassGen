package com.mrcheeku.passgen

import android.content.Context
import android.content.pm.PackageManager
import android.security.keystore.KeyProperties
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mrcheeku.passgen.data.AppDatabase
import com.mrcheeku.passgen.data.VaultItem
import com.mrcheeku.passgen.data.VaultRepository
import com.mrcheeku.passgen.security.PasswordGenerator
import com.mrcheeku.passgen.security.VaultSecurityManager
import java.security.KeyStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises Android-only integration points against the installed debug test target.
 * The CI workflow runs this suite on an API 33 emulator; it is not a substitute for
 * a physical-device compatibility matrix.
 */
@RunWith(AndroidJUnit4::class)
class PassGenDeviceVerificationTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun configuredPasswordGenerationUsesEverySelectedCharacterGroup() {
        val options = PasswordGenerator.GeneratorOptions(
            length = 48,
            includeUppercase = true,
            includeLowercase = true,
            includeNumbers = true,
            includeSymbols = true
        )

        repeat(25) {
            val password = PasswordGenerator.generate(options)
            assertEquals(48, password.length)
            assertTrue(password.any { it.isUpperCase() })
            assertTrue(password.any { it.isLowerCase() })
            assertTrue(password.any { it.isDigit() })
            assertTrue(password.any { !it.isLetterOrDigit() })
        }
    }

    @Test
    fun newVaultEncryptionUsesAndroidKeystoreAndRoundTrips() {
        val preferences = context.getSharedPreferences(
            "passgen_vault_security",
            Context.MODE_PRIVATE
        )
        val previousFallback = preferences.getString("passgen_fallback_local_key", null)

        try {
            // Do not let a legacy fallback hide a broken Keystore path on a fresh emulator.
            assertTrue(preferences.edit().remove("passgen_fallback_local_key").commit())

            val security = VaultSecurityManager(context)
            val encrypted = security.encryptAtRest("device-only-verification-secret")

            assertTrue(encrypted.startsWith("v1:"))
            assertEquals("device-only-verification-secret", security.decryptAtRest(encrypted))

            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            assertTrue(keyStore.containsAlias("PassGenLocalEncryptionKey"))
            val key = keyStore.getKey("PassGenLocalEncryptionKey", null)
            assertEquals(KeyProperties.KEY_ALGORITHM_AES, key?.algorithm)
        } finally {
            val editor = preferences.edit()
            if (previousFallback == null) {
                editor.remove("passgen_fallback_local_key")
            } else {
                editor.putString("passgen_fallback_local_key", previousFallback)
            }
            assertTrue(editor.commit())
        }
    }

    @Test
    @Suppress("DEPRECATION")
    fun mergedManifestDoesNotRequestInternetPermission() {
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = packageInfo.requestedPermissions.orEmpty()
        assertFalse(requested.contains(android.Manifest.permission.INTERNET))
    }

    @Test
    fun roomVaultCrudAndEncryptedBackupWorkOnAndroid() = runBlocking {
        val sourceDatabase = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
        val restoredDatabase = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()

        try {
            val sourceRepository = VaultRepository(
                sourceDatabase.vaultDao(),
                VaultSecurityManager(context)
            )
            val restoredRepository = VaultRepository(
                restoredDatabase.vaultDao(),
                VaultSecurityManager(context)
            )
            val originalPassword = "RoomDeviceSecret!2026"
            val id = sourceRepository.saveItem(
                VaultItem(
                    title = "Device Test Account",
                    username = "device-test-user",
                    password = originalPassword,
                    website = "https://example.test",
                    notes = "private device note"
                )
            )

            val stored = requireNotNull(sourceDatabase.vaultDao().getById(id))
            assertNotEquals(originalPassword, stored.encryptedPassword)
            assertTrue(stored.title.startsWith("v1:"))
            assertTrue(stored.username.startsWith("v1:"))
            assertTrue(stored.encryptedPassword.startsWith("v1:"))
            assertTrue(stored.website.startsWith("v1:"))
            assertTrue(stored.encryptedNotes.startsWith("v1:"))

            val backup = sourceRepository.exportEncryptedBackup(
                sourceRepository.allVaultItems.first(),
                "DeviceBackupPassphrase!2026"
            )
            assertFalse(backup.contains(originalPassword))
            assertEquals(
                1,
                restoredRepository.importEncryptedBackup(
                    backup,
                    "DeviceBackupPassphrase!2026"
                )
            )

            val restored = restoredRepository.allVaultItems.first().single()
            assertEquals("Device Test Account", restored.title)
            assertEquals(originalPassword, restored.password)
            assertEquals("private device note", restored.notes)

            sourceRepository.saveItem(
                restored.copy(
                    id = id,
                    title = "Updated Device Test Account",
                    password = "UpdatedRoomDeviceSecret!2026"
                )
            )
            val updated = sourceRepository.allVaultItems.first().single()
            assertEquals(id, updated.id)
            assertEquals("Updated Device Test Account", updated.title)
            assertEquals("UpdatedRoomDeviceSecret!2026", updated.password)

            sourceRepository.deleteItem(updated)
            assertTrue(sourceRepository.allVaultItems.first().isEmpty())
        } finally {
            sourceDatabase.close()
            restoredDatabase.close()
        }
    }
}
