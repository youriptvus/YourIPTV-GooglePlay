package com.youriptv.app

import com.youriptv.app.data.*
import org.junit.Assert.*
import org.junit.Test

/** Synthetic verifier inputs exercise policy without putting the owner's recovery input in source. */
class LocalPinRecoveryTest {
    private class Preferences : StringStore {
        val values = mutableMapOf<String, String>()
        override fun get(key: String) = values[key]
        override fun put(values: Map<String, String?>) {
            values.forEach { (key, value) -> if (value == null) this.values.remove(key) else this.values[key] = value }
        }
    }

    private fun vault(prefs: Preferences = Preferences(), admin: AdminStore = MemoryAdminStore()) =
        PinVault(prefs, admin, recoveryVerifier = { it == "synthetic-recovery-input" })

    @Test fun recoveryWorksInExistingSettingsParentalAndAdminChecksWithoutReplacingLocalPins() {
        val prefs = Preferences()
        val authority = MemoryAdminStore()
        val first = vault(prefs, authority)
        first.set(PinKind.PARENTAL, "3931")
        first.set(PinKind.SETTINGS, "7162")
        assertTrue(first.setAdmin("826431"))
        val saved = prefs.values.toMap()
        val savedAdmin = authority.state
        assertEquals(PinCheck.Ok, first.check(PinKind.PARENTAL, "synthetic-recovery-input"))
        assertEquals(PinCheck.Ok, first.check(PinKind.SETTINGS, "synthetic-recovery-input"))
        assertEquals(PinCheck.Ok, first.checkSettingsAccess("synthetic-recovery-input"))
        assertEquals(PinCheck.Ok, first.checkAdmin("synthetic-recovery-input"))
        assertEquals(saved, prefs.values)
        assertEquals(savedAdmin, authority.state)
        val reopened = vault(prefs, authority)
        assertEquals(PinCheck.Ok, reopened.check(PinKind.PARENTAL, "3931"))
        assertEquals(PinCheck.Ok, reopened.checkSettingsAccess("7162"))
        assertEquals(PinCheck.Ok, reopened.checkAdmin("826431"))
    }

    @Test fun recoveryCannotBypassPersistedParentalLockout() {
        val prefs = Preferences()
        val first = vault(prefs)
        first.set(PinKind.PARENTAL, "3931")
        repeat(PinVault.MAX_ATTEMPTS) { first.check(PinKind.PARENTAL, "9999") }
        val reopened = vault(prefs)
        assertTrue(reopened.check(PinKind.PARENTAL, "synthetic-recovery-input") is PinCheck.LockedOut)
        assertEquals(PinVault.MAX_ATTEMPTS, reopened.failures(PinKind.PARENTAL))
    }

    @Test fun allSettingsAuthenticationFieldsShareLockoutAndRecoveryCannotBypassIt() {
        val prefs = Preferences()
        val authority = MemoryAdminStore()
        val first = vault(prefs, authority)
        first.set(PinKind.SETTINGS, "7162")
        assertTrue(first.setAdmin("826431"))
        repeat(PinVault.MAX_ATTEMPTS) { first.checkAdmin("9999") }
        val reopened = vault(prefs, authority)
        assertTrue(reopened.check(PinKind.SETTINGS, "synthetic-recovery-input") is PinCheck.LockedOut)
        assertTrue(reopened.checkSettingsAccess("synthetic-recovery-input") is PinCheck.LockedOut)
        assertTrue(reopened.checkAdmin("synthetic-recovery-input") is PinCheck.LockedOut)
    }

    @Test fun recoveryDoesNotCreateAdminAuthorityOrRewriteAnAbsentPin() {
        val prefs = Preferences()
        val authority = MemoryAdminStore()
        val first = vault(prefs, authority)
        assertEquals(PinCheck.Ok, first.checkAdmin("synthetic-recovery-input"))
        assertTrue(first.needsAdminSetup())
        assertFalse(first.has(PinKind.SETTINGS))
        assertFalse(first.has(PinKind.PARENTAL))
        assertTrue(prefs.values.isEmpty())
        assertEquals(AdminState(), authority.state)
    }

    @Test fun unavailableAdminStorageStillFailsClosedWhileIndependentPinsRemainUsable() {
        val unavailable = object : AdminStore {
            override fun read(): AdminState? = throw AdminStorageException()
            override fun initialize(initial: AdminState): AdminState = throw AdminStorageException()
            override fun replace(credential: AdminCredential) = false
        }
        val first = vault(admin = unavailable)
        first.set(PinKind.PARENTAL, "3931")
        first.set(PinKind.SETTINGS, "7162")
        assertEquals(PinCheck.Ok, first.checkSettingsAccess("7162"))
        assertEquals(PinCheck.Ok, first.check(PinKind.PARENTAL, "synthetic-recovery-input"))
        try { first.checkAdmin("synthetic-recovery-input"); fail("Unavailable authority must remain unavailable") }
        catch (_: AdminStorageException) { }
        assertFalse(first.setAdmin("826431"))
    }

    @Test fun firstEnrollmentSelectsExistingPrivateSettingsProtectionBeforeParentalFallback() {
        val first = vault()
        assertNull(first.adminEnrollmentProtection(false))
        first.set(PinKind.PARENTAL, "3931")
        assertNull(first.adminEnrollmentProtection(false))
        assertEquals(PinKind.PARENTAL, first.adminEnrollmentProtection(true))
        first.set(PinKind.SETTINGS, "7162")
        assertEquals(PinKind.SETTINGS, first.adminEnrollmentProtection(true))
        assertEquals(PinCheck.Ok, first.check(PinKind.SETTINGS, "synthetic-recovery-input"))
        assertTrue(first.needsAdminSetup())
    }
}
