package com.youriptv.app.data

/** One-time import from the pre-transactional local security preferences. */
object AdminMigration {
    fun initialState(snapshot: Map<String, *>): AdminState = try {
        val initialized = listOf(SettingsLockPolicy.PLAY_INITIALIZED_KEY, SettingsLockPolicy.ADMIN_INITIALIZED_KEY)
            .map { key ->
                check(!snapshot.containsKey(key) || snapshot[key] is Boolean) {
                    "Invalid local Admin upgrade provenance"
                }
                snapshot[key] == true
            }.any { it }
        val salt = snapshot["admin_pin_salt"]
        val hash = snapshot["admin_pin_hash"]
        if (salt != null || hash != null) {
            check(salt is String && hash is String) { "Incomplete local Admin credential" }
            AdminState(AdminCredential(salt, hash))
        } else {
            val legacy = if (snapshot.containsKey(PinVault.LEGACY_ADMIN_KEY)) {
                when (snapshot[PinVault.LEGACY_ADMIN_KEY]) {
                    "true" -> true
                    "false" -> false
                    else -> throw AdminStorageException()
                }
            } else {
                // Neither previously initialized delivery can acquire legacy authority on update.
                !initialized && snapshot.isNotEmpty()
            }
            AdminState(legacyAllowed = legacy)
        }
    } catch (error: RuntimeException) {
        if (error is AdminStorageException) throw error
        throw AdminStorageException(error)
    }
}
