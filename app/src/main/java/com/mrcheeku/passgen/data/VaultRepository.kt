package com.mrcheeku.passgen.data

import com.mrcheeku.passgen.security.VaultSecurityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import org.json.JSONArray
import org.json.JSONObject

private const val MAX_BACKUP_ENTRIES = 10_000


private fun JSONObject.optionalStringField(key: String, defaultValue: String): String {
    if (!has(key) || isNull(key)) return defaultValue
    return get(key) as? String
        ?: throw IllegalArgumentException("Backup field '$key' must be a string.")
}

private fun JSONObject.optionalBooleanField(key: String, defaultValue: Boolean): Boolean {
    if (!has(key) || isNull(key)) return defaultValue
    return get(key) as? Boolean
        ?: throw IllegalArgumentException("Backup field '$key' must be a boolean.")
}

private fun JSONObject.optionalTimestampField(key: String, defaultValue: Long): Long {
    if (!has(key) || isNull(key)) return defaultValue
    val number = get(key) as? Number
        ?: throw IllegalArgumentException("Backup field '$key' must be a number.")
    val timestamp = try {
        BigDecimal(number.toString()).longValueExact()
    } catch (error: NumberFormatException) {
        throw IllegalArgumentException(
            "Backup field '$key' must be a non-negative whole-number timestamp.",
            error
        )
    } catch (error: ArithmeticException) {
        throw IllegalArgumentException(
            "Backup field '$key' is outside the supported timestamp range.",
            error
        )
    }
    require(timestamp >= 0L) {
        "Backup field '$key' must be a non-negative whole-number timestamp."
    }
    return timestamp
}

class VaultRepository(
    private val vaultDao: VaultDao,
    private val securityManager: VaultSecurityManager
) {

    val allVaultItems: Flow<List<VaultItem>> = vaultDao.getAllVaultItems().map { entities ->
        val items = ArrayList<VaultItem>(entities.size)
        for (entity in entities) {
            val title = securityManager.decryptAtRest(entity.title)
            val username = securityManager.decryptAtRest(entity.username)
            val password = securityManager.decryptAtRest(entity.encryptedPassword)
            val website = securityManager.decryptAtRest(entity.website)
            val notes = securityManager.decryptAtRest(entity.encryptedNotes)

            // Migrate metadata written in older versions as plaintext. Existing
            // encrypted values are left untouched; legacy values remain readable.
            val migratedEntity = entity.copy(
                title = if (entity.title.isEmpty() || entity.title.startsWith("v1:")) {
                    entity.title
                } else {
                    securityManager.encryptAtRest(title)
                },
                username = if (entity.username.isEmpty() || entity.username.startsWith("v1:")) {
                    entity.username
                } else {
                    securityManager.encryptAtRest(username)
                },
                website = if (entity.website.isEmpty() || entity.website.startsWith("v1:")) {
                    entity.website
                } else {
                    securityManager.encryptAtRest(website)
                }
            )
            if (migratedEntity != entity) {
                withContext(Dispatchers.IO) {
                    vaultDao.update(migratedEntity)
                }
            }

            items += VaultItem(
                id = entity.id,
                title = title,
                username = username,
                password = password,
                website = website,
                notes = notes,
                isFavorite = entity.isFavorite,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt
            )
        }
        items
    }

    suspend fun saveItem(item: VaultItem): Long = withContext(Dispatchers.IO) {
        val entity = VaultEntity(
            id = item.id,
            title = securityManager.encryptAtRest(item.title.trim()),
            username = securityManager.encryptAtRest(item.username.trim()),
            encryptedPassword = securityManager.encryptAtRest(item.password),
            website = securityManager.encryptAtRest(item.website.trim()),
            encryptedNotes = securityManager.encryptAtRest(item.notes.trim()),
            isFavorite = item.isFavorite,
            createdAt = if (item.createdAt == 0L) System.currentTimeMillis() else item.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        if (item.id == 0L) {
            vaultDao.insert(entity)
        } else {
            vaultDao.update(entity)
            item.id
        }
    }

    suspend fun toggleFavorite(item: VaultItem) = withContext(Dispatchers.IO) {
        val updated = item.copy(isFavorite = !item.isFavorite, updatedAt = System.currentTimeMillis())
        saveItem(updated)
    }

    suspend fun deleteItem(item: VaultItem) = withContext(Dispatchers.IO) {
        vaultDao.deleteById(item.id)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        vaultDao.deleteAll()
    }

    suspend fun exportEncryptedBackup(items: List<VaultItem>, exportPassword: String): String = withContext(Dispatchers.Default) {
        require(items.size <= MAX_BACKUP_ENTRIES) {
            "Backup contains too many entries (maximum $MAX_BACKUP_ENTRIES)."
        }
        val jsonArray = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("title", item.title)
                put("username", item.username)
                put("password", item.password)
                put("website", item.website)
                put("notes", item.notes)
                put("isFavorite", item.isFavorite)
                put("createdAt", item.createdAt)
                put("updatedAt", item.updatedAt)
            }
            jsonArray.put(obj)
        }
        val rawJson = jsonArray.toString()
        securityManager.encryptBackupPayload(rawJson, exportPassword)
    }

    suspend fun importEncryptedBackup(encryptedPayload: String, exportPassword: String): Int = withContext(Dispatchers.IO) {
        val decryptedJson = securityManager.decryptBackupPayload(encryptedPayload, exportPassword)
        val jsonArray = JSONArray(decryptedJson)
        require(jsonArray.length() <= MAX_BACKUP_ENTRIES) {
            "Backup contains too many entries (maximum $MAX_BACKUP_ENTRIES)."
        }
        val entitiesToInsert = mutableListOf<VaultEntity>()

        val now = System.currentTimeMillis()
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val title = obj.optionalStringField("title", "Imported Item")
            val username = obj.optionalStringField("username", "")
            val rawPassword = obj.optionalStringField("password", "")
            val website = obj.optionalStringField("website", "")
            val notes = obj.optionalStringField("notes", "")
            val isFavorite = obj.optionalBooleanField("isFavorite", false)
            val createdAt = obj.optionalTimestampField("createdAt", now)
            val updatedAt = obj.optionalTimestampField("updatedAt", now)

            entitiesToInsert.add(
                VaultEntity(
                    id = 0,
                    title = securityManager.encryptAtRest(title),
                    username = securityManager.encryptAtRest(username),
                    encryptedPassword = securityManager.encryptAtRest(rawPassword),
                    website = securityManager.encryptAtRest(website),
                    encryptedNotes = securityManager.encryptAtRest(notes),
                    isFavorite = isFavorite,
                    createdAt = createdAt,
                    updatedAt = updatedAt
                )
            )
        }

        if (entitiesToInsert.isNotEmpty()) {
            vaultDao.insertAll(entitiesToInsert)
        }
        entitiesToInsert.size
    }
}
