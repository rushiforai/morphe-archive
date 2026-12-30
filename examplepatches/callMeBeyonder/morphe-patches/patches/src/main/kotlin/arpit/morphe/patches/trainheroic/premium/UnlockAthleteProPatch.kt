package arpit.morphe.patches.trainheroic.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.trainheroic.ota.disableCodePushOtaPatch
import arpit.morphe.patches.trainheroic.shared.Constants.COMPATIBILITY_TRAINHEROIC
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

/** Hermes bytecode version shipped by TrainHeroic 9.9.0 (HBC v98, 0x62). */
private const val HERMES_VERSION = 98

private val HERMES_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03,
    0xC1.toByte(), 0x03, 0x19, 0x1F,
)

/**
 * The 39-byte body of the inline Athlete Pro selector, Hermes function #31186
 * (`0xb059a0` in the stock 9.9.0 bundle):
 *
 * ```
 * 0xb059a0  LoadParam           r1, 1
 * 0xb059a3  GetByIdShort        r1, r1, 0, #252    ; 'user'
 * 0xb059a8  GetById             r2, r1, 1, #22737  ; 'athleteProAccess'
 * 0xb059ae  LoadConstNull       r0
 * 0xb059b0  Eq                  r0, r2, r0
 * 0xb059b4  LoadConstUndefined  r1
 * 0xb059b6  JmpTrue             9, r0
 * 0xb059b9  GetById             r1, r2, 2, #22760  ; 'hasAthleteProAccess'
 * 0xb059bf  Not                 r0, r1
 * 0xb059c2  Not                 r0, r0
 * 0xb059c5  Ret                 r0
 * ```
 *
 * Semantics: `state => !!(state.user && state.user.athleteProAccess &&
 * state.user.athleteProAccess.hasAthleteProAccess)`.
 *
 * The body is not deduplicated by Hermes: the exact 39-byte sequence occurs once in
 * the stock bundle and is referenced by exactly one function header (checked against
 * all 42,894 headers). The patch fails loudly unless it still occurs exactly once.
 */
private val ATHLETE_PRO_SELECTOR = byteArrayOf(
    0x89.toByte(), 0x01, 0x01, 0x44, 0x01, 0x01, 0x00, 0xFC.toByte(),
    0x45, 0x02, 0x01, 0x01, 0xD1.toByte(), 0x58, 0x94.toByte(), 0x00,
    0x16, 0x00, 0x02, 0x00, 0x93.toByte(), 0x01, 0xB0.toByte(), 0x09,
    0x00, 0x45, 0x01, 0x02, 0x02, 0xE8.toByte(), 0x58, 0x13,
    0x00, 0x01, 0x13, 0x00, 0x00, 0x76, 0x00,
)

/**
 * Replacement for the selector: `LoadConstTrue r0` (`95 00`), `Ret r0` (`76 00`),
 * then 35 × `Unreachable` (`00`) padding. Same 39-byte length, so no header, table or
 * offset moves; `r0` is within the function's `frameSize=3`. Re-decoded cleanly against
 * the HBC v98 opcode table (LoadConstTrue 0, Ret 0, 35× Unreachable).
 */
private val ATHLETE_PRO_SELECTOR_PATCHED =
    byteArrayOf(0x95.toByte(), 0x00, 0x76, 0x00) + ByteArray(ATHLETE_PRO_SELECTOR.size - 4)

/**
 * Unlocks the client-side Athlete Pro features.
 *
 * TrainHeroic is a React Native (Expo SDK 57) app. The DEX only holds the Expo shell,
 * the react-native-iap Nitro bridge, Play Billing and the Revopush CodePush client; the
 * business logic is JavaScript compiled to Hermes bytecode (HBC v98) inside
 * `assets/index.android.bundle`, so this patch rewrites the bundle instead of any smali.
 *
 * The verified client gate (see `analysis/trainheroic/notes/premium-bypass.md`):
 * `GET v5/athletePro/access` feeds the Redux boolean
 * `user.athleteProAccess.hasAthleteProAccess` (via the response thunk #42389 and the
 * `user` reducer #12295). Exactly one place reads that flag to gate the UI: the inline
 * `useSelector` selector **#31186** (`0xb059a0`, 39 bytes), used by
 * `useHasAthleteProAccess()` (#17067) and every Pro component/hook through
 * `ProAccessControl` (trends, StackUp / PR trophy case / lift goals, lifetime stats,
 * exercise stats, Pro preferences/analytics). The patch replaces that selector's body
 * with `LoadConstTrue r0; Ret r0`, so `useHasAthleteProAccess()` and every
 * `ProAccessControl` return true and the Pro screens stop showing the upsell/fake data.
 * The fallback/hook bodies and the write paths (reducer, response thunk) are left
 * untouched.
 *
 * The bundle is validated before a byte is rewritten: Hermes v98 magic, version 98 at
 * +8, `fileLength` (u32 at +32) equal to the file size, and the trailing 20-byte SHA-1
 * trailer equal to `SHA1(bundle[:-20])` (stock bundle: 14,249,096 bytes, trailer
 * `caf0934715eee94bf0788771e2830e627429ccfe`). The selector bytes must occur exactly
 * once, the replacement keeps the exact 39-byte length, and the trailing SHA-1 is
 * recomputed over the patched body; the 20-byte source hash at offset 12 is untouched.
 *
 * The patch depends on [disableCodePushOtaPatch]: the app initialises Revopush CodePush
 * with `checkFrequency: ON_APP_START` / `installMode: IMMEDIATE` against
 * `https://api.revopush.org`, so a downloaded OTA bundle would replace the patched
 * embedded bundle on the next launch/restart. That patch rejects `downloadUpdate` and
 * pins the native bundle path to `assets://index.android.bundle`.
 *
 * Limits (honest scope):
 * - **Client-side Athlete Pro features only.** The endpoints the Pro screens call
 *   (`v5/monitoring/trends/...`, `v5/trainingHistory/personalRecords...`,
 *   `v5/users/goals/lifts...`) may still enforce Pro server-side; a free account gets
 *   whatever the backend returns.
 * - **Paid coach programs remain locked.** Teams/programs are server-issued licenses
 *   (`userProgramming`, `v5/userLicenses/...`, access codes via `POST v5/teamAccess/code`,
 *   in-app purchases validated by `POST v5/marketplace/playStore/receipt`); the app has no
 *   client-side program gate to patch, and program workouts are not on the device.
 * - `ProSubscriptionSettings` still shows the real server subscription from
 *   `GET v5/athletePro/subscription`. Play Billing is untouched.
 */
@Suppress("unused")
val unlockAthleteProPatch = rawResourcePatch(
    name = "Unlock Athlete Pro",
    description = "Unlocks the client-side Athlete Pro features by forcing the app's " +
        "`hasAthleteProAccess` selector in the Hermes bytecode bundle to true. Paid " +
        "coach programs are server-licensed and remain locked. CodePush OTA updates " +
        "are disabled so a downloaded bundle cannot replace the patched one.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRAINHEROIC)

    // The bundle rewrite is pointless if CodePush can replace it on the next launch.
    dependsOn(disableCodePushOtaPatch)

    execute {
        val bundle = get(BUNDLE_PATH)
        if (!bundle.exists()) throw PatchException("$BUNDLE_PATH not found.")

        val bytes = bundle.readBytes()
        verifyHermesBundle(bytes)

        val sites = findAll(bytes, ATHLETE_PRO_SELECTOR)
        if (sites.size != 1) {
            throw PatchException(
                "Expected exactly one Athlete Pro access selector in the TrainHeroic " +
                    "bundle, found ${sites.size} (version-pinned 9.9.0 patch)."
            )
        }

        ATHLETE_PRO_SELECTOR_PATCHED.copyInto(bytes, sites.single())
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
