package com.youriptv.app.data

import java.security.MessageDigest

/** Recovery is accepted only by local PIN checks and never changes the saved PIN. */
internal object LocalPinRecovery {
    private const val DIGEST = "03a78bb58999b7c745f4987df35d95504e1bc4ab655abad698321e76fac56d67"

    fun matches(pin: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return MessageDigest.isEqual(digest.toByteArray(), DIGEST.toByteArray())
    }
}