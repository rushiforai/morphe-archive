package arpit.morphe.patches.themovementathlete.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.themovementathlete.shared.Constants.COMPATIBILITY_THEMOVEMENTATHLETE
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

/** Hermes bytecode version shipped by The Movement Athlete 1.70.64 (HBC v96). */
private const val HERMES_VERSION = 96

private val HERMES_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03,
)

/** `LoadConstTrue r0; Ret r0` — the 4-byte stub that forces a function to return `true`. */
private val RETURN_TRUE = byteArrayOf(0x78, 0x00, 0x5C, 0x00)

/**
 * First 24 bytes of the unguarded `isPremiumUser(user)` prologue
 * (`LoadParam r0, p1; GetById r2, r0, 'valid_until'; JmpFalse …`).
 * Occurs exactly 3× in the 1.70.64 bundle (funcs 11473, 25195, 27843).
 */
private val UNGUARDED_PREFIX = byteArrayOf(
    0x6C, 0x00, 0x01, 0x37, 0x02, 0x00, 0x01, 0x90.toByte(),
    0xC3.toByte(), 0x92.toByte(), 0x43, 0x02, 0x30, 0x01, 0x39, 0x05,
    0x01, 0x02, 0x07, 0x00, 0x37, 0x06, 0x00, 0x01,
)

/**
 * First 24 bytes of the guarded `isPremiumUser`/`isPremiumFromProfile`
 * prologue (adds a null-profile guard at entry, otherwise identical).
 * Occurs exactly 4× in the 1.70.64 bundle (funcs 11491, 19162, 27496, 34230).
 */
private val GUARDED_PREFIX = byteArrayOf(
    0x6C, 0x00, 0x01, 0x90.toByte(), 0x07, 0x00, 0x79, 0x01,
    0x5C, 0x01, 0x37, 0x02, 0x00, 0x01, 0x90.toByte(), 0xC3.toByte(),
    0x92.toByte(), 0x43, 0x02, 0x30, 0x01, 0x39, 0x05, 0x01,
)

/**
 * Unlocks premium for The Movement Athlete.
 *
 * The app is a React Native (Expo) app: the premium decision is JavaScript
 * compiled to Hermes bytecode inside `assets/index.android.bundle`. Every
 * screen derives premium from the backend user object with
 * `isPremiumUser(user) = valid_until > now && isPremiumPlanStatus(plan_status)`,
 * and Metro duplicated that function into 7 module-local copies (6×
 * `isPremiumUser`, 1× `isPremiumFromProfile`, in unguarded and guarded
 * prologue variants). RevenueCat/Play Billing never feed this decision —
 * after a purchase the app posts the receipt to
 * `/api/payments/revenuecat/verify/` and the backend flips the fields — so
 * a native entitlement force cannot unlock the app.
 *
 * The patch overwrites the first 4 bytes of each of the 7 copies with
 * `LoadConstTrue r0; Ret r0` and recomputes the Hermes SHA-1 trailer.
 * Occurrence counts (3 unguarded + 4 guarded) are re-verified at patch
 * time and the patch fails loudly on any mismatch, so a future build
 * with shifted bytecode is never patched at wrong offsets. All 7
 * functions have no exception handlers or debug info, so the dead bytes
 * after the inserted `Ret` are unreachable and need no repair.
 *
 * Client-side only: content the backend generates for premium users may
 * still require a server-side entitlement.
 */
@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock Premium",
    description = "Unlocks premium features by forcing every `isPremiumUser` / " +
        "`isPremiumFromProfile` check in the Hermes bundle to return true. " +
        "Content generated server-side for premium accounts is not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THEMOVEMENTATHLETE)

    execute {
        val bundle = get(BUNDLE_PATH)
        if (!bundle.exists()) throw PatchException("$BUNDLE_PATH not found.")

        val bytes = bundle.readBytes()
        verifyHermesBundle(bytes)

        val unguardedSites = findAll(bytes, UNGUARDED_PREFIX)
        if (unguardedSites.size != 3) {
            throw PatchException(
                "Expected 3 unguarded isPremiumUser copies, found ${unguardedSites.size}."
            )
        }
        val guardedSites = findAll(bytes, GUARDED_PREFIX)
        if (guardedSites.size != 4) {
            throw PatchException(
                "Expected 4 guarded isPremiumUser copies, found ${guardedSites.size}."
            )
        }

        for (site in unguardedSites + guardedSites) {
            RETURN_TRUE.copyInto(bytes, site)
        }

        updateTrailingHash(bytes)
        bundle.writeBytes(bytes)
    }
}

/** Verifies magic, bytecode version, declared length and the SHA-1 trailer. */
private fun verifyHermesBundle(bytes: ByteArray) {
    if (bytes.size < HEADER_SIZE + HASH_SIZE) {
        throw PatchException("Bundle is too small to be Hermes bytecode.")
    }
    for (index in HERMES_MAGIC.indices) {
        if (bytes[index] != HERMES_MAGIC[index]) {
            throw PatchException("Bundle is not Hermes bytecode.")
        }
    }
    val version = bytes.readUInt32(8)
    if (version != HERMES_VERSION) {
        throw PatchException("Unsupported Hermes bytecode version: $version")
    }
    if (bytes.readUInt32(HEADER_FIELDS_OFFSET) != bytes.size) {
        throw PatchException("Bundle length mismatch.")
    }
    val expected = MessageDigest.getInstance("SHA-1")
        .digest(bytes.copyOfRange(0, bytes.size - HASH_SIZE))
    val actual = bytes.copyOfRange(bytes.size - HASH_SIZE, bytes.size)
    if (!expected.contentEquals(actual)) {
        throw PatchException("Bundle SHA-1 trailer mismatch.")
    }
}

/** Returns every offset at which [pattern] occurs in [bytes]. */
private fun findAll(bytes: ByteArray, pattern: ByteArray): List<Int> {
    val sites = mutableListOf<Int>()
    if (pattern.isEmpty() || pattern.size > bytes.size) return sites
    var index = 0
    while (index <= bytes.size - pattern.size) {
        var matches = true
        for (position in pattern.indices) {
            if (bytes[index + position] != pattern[position]) {
                matches = false
                break
            }
        }
        if (matches) sites.add(index)
        index++
    }
    return sites
}

/**
 * Refreshes the SHA-1 trailer Hermes keeps over the bundle body.
 * The 20-byte field at offset 12 is the source-code hash and is left untouched.
 */
private fun updateTrailingHash(bytes: ByteArray) {
    val content = bytes.copyOfRange(0, bytes.size - HASH_SIZE)
    MessageDigest.getInstance("SHA-1").digest(content).copyInto(bytes, bytes.size - HASH_SIZE)
}

private const val HEADER_FIELDS_OFFSET = 32
private const val HEADER_SIZE = 128
private const val HASH_SIZE = 20

private fun ByteArray.readUInt32(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)
