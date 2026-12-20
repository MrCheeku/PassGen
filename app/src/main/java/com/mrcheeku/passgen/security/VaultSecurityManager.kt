package com.mrcheeku.passgen.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class VaultSecurityManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val secureRandom = SecureRandom()

    companion object {
        private const val PREFS_NAME = "passgen_vault_security"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "PassGenLocalEncryptionKey"
        private const val FALLBACK_SECRET_KEY = "passgen_fallback_local_key"
        private const val CIPHERTEXT_PREFIX = "v1:"

        private const val PREF_LOCK_ENABLED = "pref_lock_enabled"
        private const val PREF_PIN_HASH = "pref_pin_hash"
        private const val PREF_PIN_SALT = "pref_pin_salt"
        private const val PREF_PIN_ITERATIONS = "pref_pin_iterations"
        private const val PREF_PIN_FAILED_ATTEMPTS = "pref_pin_failed_attempts"
        private const val PREF_PIN_LOCKOUT_UNTIL = "pref_pin_lockout_until"
        private const val PREF_THEME = "pref_app_theme" // "system", "dark", "light"

        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 128
        private const val LEGACY_PIN_PBKDF2_ITERATIONS = 10_000
        private const val PIN_PBKDF2_ITERATIONS = 120_000
        private const val LEGACY_BACKUP_PBKDF2_ITERATIONS = 10_000
        private const val BACKUP_PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_LENGTH = 256
        private const val MAX_PIN_ATTEMPTS = 5
        private const val PIN_LOCKOUT_DURATION_MILLIS = 30_000L
        private const val MIN_ACCEPTED_PBKDF2_ITERATIONS = 10_000
        private const val MAX_ACCEPTED_PBKDF2_ITERATIONS = 1_000_000
        private const val MAX_BACKUP_PAYLOAD_CHARS = 10 * 1024 * 1024
        private const val MAX_BACKUP_PASSWORD_LENGTH = 1_024
    }

    // Avoid repeated key creation attempts; startup remains Keystore-independent on devices.
    private var atRestKeyInitializationAttempted = false

    init {
        // Robolectric has no Android Keystore, so preserve its test-only fallback setup.
        if (isRobolectricRuntime()) ensureAtRestKey()
    }

    private fun ensureAtRestKey() {
        if (atRestKeyInitializationAttempted) return
        atRestKeyInitializationAttempted = true
        try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            if (!keyStore.containsAlias(KEY_ALIAS)) {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    KEYSTORE_PROVIDER
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
                keyGenerator.init(spec)
                keyGenerator.generateKey()
            }
        } catch (error: Exception) {
            // Preserve old installations' legacy key, but never create a new
            // plaintext-stored fallback key on a real Android device.
            if (!prefs.contains(FALLBACK_SECRET_KEY)) {
                if (isRobolectricRuntime()) {
                    createFallbackSecretKeyForTests()
                } else {
                    throw IllegalStateException(
                        "Secure Android Keystore is unavailable; vault encryption is disabled.",
                        error
                    )
                }
            }
        }
    }

    private fun isRobolectricRuntime(): Boolean =
        Build.FINGERPRINT.startsWith("robolectric", ignoreCase = true)

    private fun createFallbackSecretKeyForTests() {
        val keyBytes = ByteArray(32)
        secureRandom.nextBytes(keyBytes)
        val stored = prefs.edit()
            .putString(FALLBACK_SECRET_KEY, Base64.encodeToString(keyBytes, Base64.NO_WRAP))
            .commit()
        check(stored) { "Unable to initialize the test vault encryption key." }
    }

    private fun getSecretKey(): SecretKey {
        // Initialize the Android Keystore only when encryption is first needed.
        // Keystore availability must not prevent the app's UI from launching.
        ensureAtRestKey()

        // New writes use Android Keystore whenever it is available.
        try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            if (keyStore.containsAlias(KEY_ALIAS)) {
                return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
                    ?: throw IllegalStateException("Vault encryption key is unavailable.")
            }
        } catch (error: Exception) {
            if (!prefs.contains(FALLBACK_SECRET_KEY)) {
                throw IllegalStateException(
                    "Secure Android Keystore is unavailable; vault data was not changed.",
                    error
                )
            }
        }

        if (prefs.contains(FALLBACK_SECRET_KEY)) return getFallbackSecretKey()
        throw IllegalStateException("Vault encryption key is missing.")
    }

    private fun getDecryptionKeys(): List<SecretKey> {
        val candidates = mutableListOf<SecretKey>()
        try {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            if (keyStore.containsAlias(KEY_ALIAS)) {
                (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let(candidates::add)
            }
        } catch (_: Exception) {
            // A legacy fallback key may still decrypt existing records.
        }

        if (prefs.contains(FALLBACK_SECRET_KEY)) {
            try {
                candidates.add(getFallbackSecretKey())
            } catch (error: Exception) {
                if (candidates.isEmpty()) throw error
            }
        }

        check(candidates.isNotEmpty()) { "No usable vault encryption key is available." }
        return candidates
    }

    private fun getFallbackSecretKey(): SecretKey {
        val keyB64 = prefs.getString(FALLBACK_SECRET_KEY, null)
            ?: throw IllegalStateException("The legacy vault encryption key is missing.")
        val raw = Base64.decode(keyB64, Base64.NO_WRAP)
        require(raw.size == 32) { "The legacy vault encryption key is invalid." }
        return SecretKeySpec(raw, "AES")
    }

    /**
     * Encrypts sensitive strings with AES-256-GCM.
     * New writes use Android Keystore; the old fallback is used only when an
     * installation already has that key and Keystore is unavailable.
     */
    fun encryptAtRest(plainText: String): String {
        if (plainText.isEmpty()) return ""
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            // Android Keystore keys require randomized encryption by default.
            // Let the provider generate the GCM IV; supplying a caller-created IV
            // causes InvalidAlgorithmParameterException on supported Android devices.
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
            val iv = cipher.iv
                ?: throw IllegalStateException("Android Keystore did not provide an encryption IV.")
            check(iv.size == GCM_IV_LENGTH) { "Android Keystore returned an invalid encryption IV." }

            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + cipherText.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
            return CIPHERTEXT_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (error: Exception) {
            throw IllegalStateException("Vault encryption failed; the value was not stored.", error)
        }
    }

    /**
     * Reads versioned AES-GCM ciphertext and legacy unversioned values.
     * Versioned ciphertext always fails closed when authentication or decryption fails.
     */
    fun decryptAtRest(encryptedText: String): String {
        if (encryptedText.isEmpty()) return ""

        if (encryptedText.startsWith(CIPHERTEXT_PREFIX)) {
            val payload = encryptedText.removePrefix(CIPHERTEXT_PREFIX)
            return try {
                decryptCiphertextPayload(payload)
            } catch (error: Exception) {
                throw IllegalStateException(
                    "Unable to decrypt a versioned vault value. The stored data was not changed.",
                    error
                )
            }
        }

        // Older releases sometimes stored plaintext after an encryption failure.
        // Retain that compatibility path while attempting both known legacy key sources.
        return try {
            val decoded = Base64.decode(encryptedText, Base64.NO_WRAP)
            if (decoded.size < GCM_IV_LENGTH + (GCM_TAG_LENGTH / 8)) {
                encryptedText
            } else {
                try {
                    decryptCiphertextBytes(decoded)
                } catch (_: Exception) {
                    encryptedText
                }
            }
        } catch (_: Exception) {
            encryptedText
        }
    }

    private fun decryptCiphertextPayload(payload: String): String {
        val combined = Base64.decode(payload, Base64.NO_WRAP)
        require(combined.size >= GCM_IV_LENGTH + (GCM_TAG_LENGTH / 8)) {
            "Encrypted vault value is truncated."
        }
        return decryptCiphertextBytes(combined)
    }

    private fun decryptCiphertextBytes(combined: ByteArray): String {
        val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
        val cipherText = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
        var lastFailure: Exception? = null

        // Some installations may contain records created under either Keystore
        // or a pre-existing fallback key. Try each available key without changing data.
        for (key in getDecryptionKeys()) {
            try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, iv))
                return String(cipher.doFinal(cipherText), Charsets.UTF_8)
            } catch (error: Exception) {
                lastFailure = error
            }
        }

        throw IllegalStateException(
            "Unable to decrypt vault data with the available keys.",
            lastFailure
        )
    }

    // --- Master Lock Management ---

    fun isMasterLockEnabled(): Boolean {
        return prefs.getBoolean(PREF_LOCK_ENABLED, false) && prefs.contains(PREF_PIN_HASH)
    }

    fun setupMasterLock(pin: String): Boolean {
        if (pin.length !in 4..8 || pin.any { !it.isDigit() }) return false
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        val hash = hashPin(pin, salt, PIN_PBKDF2_ITERATIONS)

        prefs.edit()
            .putBoolean(PREF_LOCK_ENABLED, true)
            .putString(PREF_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(PREF_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(PREF_PIN_ITERATIONS, PIN_PBKDF2_ITERATIONS)
            .putInt(PREF_PIN_FAILED_ATTEMPTS, 0)
            .remove(PREF_PIN_LOCKOUT_UNTIL)
            .apply()
        return true
    }

    fun getMasterLockRetryDelayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val lockoutUntil = prefs.getLong(PREF_PIN_LOCKOUT_UNTIL, 0L)
        val remaining = (lockoutUntil - nowMillis).coerceAtLeast(0L)
        if (lockoutUntil != 0L && remaining == 0L) {
            prefs.edit()
                .remove(PREF_PIN_LOCKOUT_UNTIL)
                .putInt(PREF_PIN_FAILED_ATTEMPTS, 0)
                .apply()
        }
        return remaining
    }

    fun verifyMasterLock(
        pin: String,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (!isMasterLockEnabled()) return true
        if (getMasterLockRetryDelayMillis(nowMillis) > 0L) return false

        val saltB64 = prefs.getString(PREF_PIN_SALT, null) ?: return false
        val hashB64 = prefs.getString(PREF_PIN_HASH, null) ?: return false
        val storedIterations = prefs.getInt(PREF_PIN_ITERATIONS, LEGACY_PIN_PBKDF2_ITERATIONS)
        if (storedIterations !in MIN_ACCEPTED_PBKDF2_ITERATIONS..MAX_ACCEPTED_PBKDF2_ITERATIONS) {
            return false
        }

        val matches = try {
            val salt = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(hashB64, Base64.NO_WRAP)
            MessageDigest.isEqual(expectedHash, hashPin(pin, salt, storedIterations))
        } catch (_: Exception) {
            false
        }

        if (!matches) {
            val failedAttempts = prefs.getInt(PREF_PIN_FAILED_ATTEMPTS, 0) + 1
            if (failedAttempts >= MAX_PIN_ATTEMPTS) {
                prefs.edit()
                    .putInt(PREF_PIN_FAILED_ATTEMPTS, 0)
                    .putLong(PREF_PIN_LOCKOUT_UNTIL, nowMillis + PIN_LOCKOUT_DURATION_MILLIS)
                    .apply()
            } else {
                prefs.edit().putInt(PREF_PIN_FAILED_ATTEMPTS, failedAttempts).apply()
            }
            return false
        }

        prefs.edit()
            .putInt(PREF_PIN_FAILED_ATTEMPTS, 0)
            .remove(PREF_PIN_LOCKOUT_UNTIL)
            .apply()

        // Upgrade old installations after a successful unlock; the existing PIN stays valid.
        if (storedIterations < PIN_PBKDF2_ITERATIONS) {
            val upgradedSalt = ByteArray(16)
            secureRandom.nextBytes(upgradedSalt)
            val upgradedHash = hashPin(pin, upgradedSalt, PIN_PBKDF2_ITERATIONS)
            prefs.edit()
                .putString(PREF_PIN_SALT, Base64.encodeToString(upgradedSalt, Base64.NO_WRAP))
                .putString(PREF_PIN_HASH, Base64.encodeToString(upgradedHash, Base64.NO_WRAP))
                .putInt(PREF_PIN_ITERATIONS, PIN_PBKDF2_ITERATIONS)
                .apply()
        }
        return true
    }

    fun changeMasterLock(oldPin: String, newPin: String): Boolean {
        if (!verifyMasterLock(oldPin)) return false
        return setupMasterLock(newPin)
    }

    fun disableMasterLock(pin: String): Boolean {
        if (!verifyMasterLock(pin)) return false
        prefs.edit()
            .putBoolean(PREF_LOCK_ENABLED, false)
            .remove(PREF_PIN_HASH)
            .remove(PREF_PIN_SALT)
            .remove(PREF_PIN_ITERATIONS)
            .remove(PREF_PIN_LOCKOUT_UNTIL)
            .putInt(PREF_PIN_FAILED_ATTEMPTS, 0)
            .apply()
        return true
    }

    private fun hashPin(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, PBKDF2_KEY_LENGTH)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun deriveBackupKey(password: String, salt: ByteArray, iterations: Int): SecretKey {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, PBKDF2_KEY_LENGTH)
        return try {
            SecretKeySpec(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).encoded,
                "AES"
            )
        } finally {
            spec.clearPassword()
        }
    }

    // --- Theme Settings ---

    fun getAppTheme(): String {
        return prefs.getString(PREF_THEME, "system") ?: "system"
    }

    fun setAppTheme(theme: String) {
        prefs.edit().putString(PREF_THEME, theme).apply()
    }

    // --- Encrypted Backup Export & Import ---

    fun encryptBackupPayload(jsonContent: String, exportPassword: String): String {
        require(exportPassword.isNotBlank() && exportPassword.length in 12..MAX_BACKUP_PASSWORD_LENGTH) {
            "Use a non-empty backup passphrase between 12 and 1024 characters."
        }
        require(jsonContent.length <= MAX_BACKUP_PAYLOAD_CHARS) {
            "Backup content is too large to export."
        }
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)

        val secretKey = deriveBackupKey(exportPassword, salt, BACKUP_PBKDF2_ITERATIONS)

        val iv = ByteArray(GCM_IV_LENGTH)
        secureRandom.nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH, iv))

        val cipherBytes = cipher.doFinal(jsonContent.toByteArray(Charsets.UTF_8))

        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val cipherB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)

        // Envelope structure. Keep exports within the same limit enforced by import.
        val envelope = """
            {
              "app": "PassGen",
              "format": "encrypted_vault_v2",
              "iterations": $BACKUP_PBKDF2_ITERATIONS,
              "salt": "$saltB64",
              "iv": "$ivB64",
              "ciphertext": "$cipherB64"
            }
        """.trimIndent()
        require(envelope.length <= MAX_BACKUP_PAYLOAD_CHARS) {
            "Encrypted backup is too large to import."
        }
        return envelope
    }

    fun decryptBackupPayload(payloadJson: String, exportPassword: String): String {
        require(payloadJson.length <= MAX_BACKUP_PAYLOAD_CHARS) {
            "Backup file is too large."
        }
        require(exportPassword.isNotEmpty() && exportPassword.length <= MAX_BACKUP_PASSWORD_LENGTH) {
            "Invalid backup passphrase length."
        }

        val envelope = JSONObject(payloadJson)
        check(envelope.optString("app") == "PassGen") {
            "This file is not a PassGen backup."
        }
        val format = envelope.optString("format")
        check(format == "encrypted_vault_v1" || format == "encrypted_vault_v2") {
            "Unsupported PassGen backup format."
        }
        check(envelope.has("salt")) { "Invalid backup format: missing salt" }
        check(envelope.has("iv")) { "Invalid backup format: missing iv" }
        check(envelope.has("ciphertext")) { "Invalid backup format: missing ciphertext" }

        val salt = Base64.decode(envelope.getString("salt"), Base64.NO_WRAP)
        val iv = Base64.decode(envelope.getString("iv"), Base64.NO_WRAP)
        val cipherBytes = Base64.decode(envelope.getString("ciphertext"), Base64.NO_WRAP)
        require(salt.size == 16) { "Invalid backup salt." }
        require(iv.size == GCM_IV_LENGTH) { "Invalid backup initialization vector." }
        require(cipherBytes.size >= GCM_TAG_LENGTH / 8) { "Backup ciphertext is truncated." }

        val iterations = if (envelope.has("iterations")) {
            envelope.getInt("iterations")
        } else {
            check(format == "encrypted_vault_v1") {
                "Invalid backup format: missing key-derivation settings."
            }
            LEGACY_BACKUP_PBKDF2_ITERATIONS
        }
        require(iterations in MIN_ACCEPTED_PBKDF2_ITERATIONS..MAX_ACCEPTED_PBKDF2_ITERATIONS) {
            "Unsupported backup key-derivation settings."
        }

        val secretKey = deriveBackupKey(exportPassword, salt, iterations)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH, iv))
        return String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }
}
