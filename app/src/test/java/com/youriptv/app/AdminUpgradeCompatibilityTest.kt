package com.youriptv.app

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.youriptv.app.data.AdminStorageException
import com.youriptv.app.data.PinVault
import com.youriptv.app.data.Settings
import com.youriptv.app.data.SettingsLockPolicy
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy

/** Execute real Settings startup repeatedly before the installation first opens Admin storage. */
class AdminUpgradeCompatibilityTest {
    private class Preferences(initial: Map<String, Any> = emptyMap()) {
        val values = initial.toMutableMap()
        val preferences = Proxy.newProxyInstance(SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)) { proxy, method, arguments ->
            val args = arguments.orEmpty()
            when (method.name) {
                "getAll" -> values.toMap()
                "contains" -> values.containsKey(args[0] as String)
                "getBoolean", "getInt", "getLong", "getFloat", "getString", "getStringSet" ->
                    values[args[0] as String] ?: args[1]
                "edit" -> editor()
                "registerOnSharedPreferenceChangeListener", "unregisterOnSharedPreferenceChangeListener" -> null
                "toString" -> "Generated upgrade preferences"
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args[0]
                else -> error("Unexpected preferences operation")
            }
        } as SharedPreferences

        private fun editor(): SharedPreferences.Editor {
            val pending = mutableMapOf<String, Any?>()
            return Proxy.newProxyInstance(SharedPreferences.Editor::class.java.classLoader,
                arrayOf(SharedPreferences.Editor::class.java)) { proxy, method, arguments ->
                val args = arguments.orEmpty()
                when (method.name) {
                    "putBoolean", "putInt", "putLong", "putFloat", "putString", "putStringSet" -> {
                        pending[args[0] as String] = args[1]; proxy
                    }
                    "remove" -> { pending[args[0] as String] = null; proxy }
                    "commit", "apply" -> {
                        pending.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value }
                        if (method.name == "commit") true else null
                    }
                    "toString" -> "Generated upgrade editor"
                    "hashCode" -> System.identityHashCode(proxy)
                    "equals" -> proxy === args[0]
                    else -> error("Unexpected editor operation")
                }
            } as SharedPreferences.Editor
        }

        fun context() = object : ContextWrapper(null) {
            override fun getApplicationContext(): Context = this
            override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = preferences
        }
    }

    @Test fun customerToPlayPreservesExplicitLegacyDenialAcrossStartupBeforeFirstAdminUse() {
        for (lockChoice in listOf(false, true)) {
            val preferences = Preferences(mapOf(SettingsLockPolicy.ADMIN_INITIALIZED_KEY to true,
                SettingsLockPolicy.LOCAL_KEY to lockChoice, PinVault.LEGACY_ADMIN_KEY to "false"))
            val authority = MemoryAdminStore()
            repeat(3) {
                assertEquals(lockChoice, Settings(preferences.context(), authority).settingsLockEnabled)
                assertNull(authority.state)
                assertEquals("false", preferences.values[PinVault.LEGACY_ADMIN_KEY])
            }
            val reopened = Settings(preferences.context(), authority)
            assertTrue(reopened.pins.needsAdminSetup())
            assertFalse(reopened.pins.legacyAdminAllowed())
        }
    }

    @Test fun customerInitializedWithoutLegacyFlagCannotGainLegacyAuthorityOnPlayUpdate() {
        val preferences = Preferences(mapOf(SettingsLockPolicy.ADMIN_INITIALIZED_KEY to true))
        val authority = MemoryAdminStore()
        repeat(3) { Settings(preferences.context(), authority); assertNull(authority.state) }
        assertEquals("false", preferences.values[PinVault.LEGACY_ADMIN_KEY])
        val reopened = Settings(preferences.context(), authority)
        assertTrue(reopened.pins.needsAdminSetup())
        assertFalse(reopened.pins.legacyAdminAllowed())
    }

    @Test fun explicitLegacyDenialIsPreservedEvenWithoutEitherInitializationMarker() {
        val preferences = Preferences(mapOf(PinVault.LEGACY_ADMIN_KEY to "false"))
        val authority = MemoryAdminStore()
        repeat(3) { Settings(preferences.context(), authority); assertNull(authority.state) }
        assertEquals("false", preferences.values[PinVault.LEGACY_ADMIN_KEY])
        assertFalse(Settings(preferences.context(), authority).pins.legacyAdminAllowed())
    }

    @Test fun aValidPendingLegacyUpgradeRemainsEligibleAcrossBothInitializationMarkers() {
        val preferences = Preferences(mapOf(SettingsLockPolicy.ADMIN_INITIALIZED_KEY to true,
            PinVault.LEGACY_ADMIN_KEY to "true"))
        val authority = MemoryAdminStore()
        repeat(3) { Settings(preferences.context(), authority); assertNull(authority.state) }
        assertEquals("true", preferences.values[PinVault.LEGACY_ADMIN_KEY])
        val reopened = Settings(preferences.context(), authority)
        assertTrue(reopened.pins.legacyAdminAllowed())
        assertFalse(reopened.pins.needsAdminSetup())
    }

    @Test fun genuinePreMarkerInstallationKeepsLegacyUpgradeEligibility() {
        val preferences = Preferences(mapOf("resume_last" to true))
        val authority = MemoryAdminStore()
        repeat(3) { Settings(preferences.context(), authority); assertNull(authority.state) }
        assertEquals("true", preferences.values[PinVault.LEGACY_ADMIN_KEY])
        assertTrue(Settings(preferences.context(), authority).pins.legacyAdminAllowed())
    }

    @Test fun freshPlayReconstructionBeforeFirstAdminUseDoesNotCreateLegacyEligibility() {
        val preferences = Preferences()
        val authority = MemoryAdminStore()
        repeat(3) { assertFalse(Settings(preferences.context(), authority).settingsLockEnabled); assertNull(authority.state) }
        assertEquals("false", preferences.values[PinVault.LEGACY_ADMIN_KEY])
        val reopened = Settings(preferences.context(), authority)
        assertTrue(reopened.pins.needsAdminSetup())
        assertFalse(reopened.pins.legacyAdminAllowed())
    }

    @Test fun malformedCustomerMarkerCannotBeHiddenByPlayStartupOrAnExplicitLegacyFlag() {
        val preferences = Preferences(mapOf(SettingsLockPolicy.ADMIN_INITIALIZED_KEY to "invalid",
            SettingsLockPolicy.PLAY_INITIALIZED_KEY to true, PinVault.LEGACY_ADMIN_KEY to "false"))
        val authority = MemoryAdminStore()
        repeat(3) { Settings(preferences.context(), authority); assertNull(authority.state) }
        val reopened = Settings(preferences.context(), authority)
        try { reopened.pins.needsAdminSetup(); fail("Malformed provenance must be unavailable") }
        catch (_: AdminStorageException) { }
        assertNull(authority.state)
    }
}
