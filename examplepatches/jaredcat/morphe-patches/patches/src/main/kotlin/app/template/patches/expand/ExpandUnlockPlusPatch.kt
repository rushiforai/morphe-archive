package app.template.patches.expand

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.template.patches.shared.Constants.COMPATIBILITY_EXPAND
import java.security.MessageDigest
import java.util.UUID

/**
 * Forces Expand's subscription gates to report an active Plus subscription.
 *
 * Expand 2.5.0 keeps these gates in its Hermes v96 bundle. The edits:
 * - set `usePremiumStatus`'s initial state to true
 * - force `getSubscriptionStatus` to return `isPremium=true` when entitlements are empty
 * - force `useEventExperienceAccess` to return `hasEventAccess=true`
 * - keep every `usePremiumStatus().isPremium` read true
 * - keep server `locked` / `isLocked` props at their false default
 * - suppress the Expand Plus and course-preview purchase cards
 *
 * Registers and string ids are from the 2.5.0 bundle. Offsets are never hard-coded.
 */
@Suppress("unused")
val unlockPlusPatch = patch(
    name = "Unlock Plus",
    description = "Unlocks Expand Plus without a subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXPAND)

    execute {
        val bundlePath = "assets/index.android.bundle"
        val bundle = resourceFile(bundlePath)
        if (!bundle.exists()) {
            throw PatchException(
                "$bundlePath missing. Use a base/merged APK that includes the Hermes bundle.",
            )
        }

        val bytes = bundle.readBytes()

        // usePremiumStatus:
        //   GetByIdShort r2, r2, 1, "useState" (string id 248)
        //   LoadConstUndefined r9
        //   LoadConstFalse r3                  <- initial isPremium
        //   Call2 r4, r2, r9, r3
        val initialPremiumAt = bytes.findUnique(
            byteArrayOf(
                0x36, 0x02, 0x02, 0x01, 0xF8.toByte(),
                0x76, 0x09,
                0x79, 0x03,
                0x53, 0x04, 0x02, 0x09, 0x03,
            ),
            "usePremiumStatus initial state",
        )

        // LoadConstFalse (0x79) -> LoadConstTrue (0x78), retaining destination r3.
        bytes[initialPremiumAt + 7] = 0x78

        // getSubscriptionStatus generator:
        //   GetById r5, r2, 2, "active" (string id 27344)
        //   Not r2, r5
        //   Not r7, r2                       <- r7 = Boolean(active), later stored as isPremium
        //   JmpTrue +11, r2                  <- skips to the non-premium result when empty
        val activeEntitlementAt = bytes.findUnique(
            byteArrayOf(
                0x37, 0x05, 0x02, 0x02, 0xD0.toByte(), 0x6A,
                0x0B, 0x02, 0x05,
                0x0B, 0x07, 0x02,
                0x90.toByte(), 0x0B, 0x02,
            ),
            "getSubscriptionStatus active-entitlement gate",
        )

        // Keep both three-byte instruction slots valid. The original JmpTrue stays in place:
        //   LoadConstFalse r2; AsyncBreakCheck  -> do not take the empty-result jump
        //   LoadConstTrue  r7; AsyncBreakCheck  -> return isPremium=true
        byteArrayOf(
            0x79, 0x02, 0x62,
            0x78, 0x07, 0x62,
        ).copyInto(bytes, destinationOffset = activeEntitlementAt + 6)

        // useEventExperienceAccess returns hasEventAccess by comparing the server response
        // with true. That flag controls lock badges and the subscribe button.
        //
        //   Call3 r1, r5, r6, r1, r0
        //   NewObject r0
        //   StrictEq r3, r3, r4              <- hasEventAccess
        //   PutNewOwnById r0, r3, 62028      <- "hasEventAccess"
        val eventAccessAt = bytes.findUnique(
            byteArrayOf(
                0x54, 0x01, 0x05, 0x06, 0x01, 0x00,
                0x03, 0x00,
                0x0F, 0x03, 0x03, 0x04,
                0x40, 0x00, 0x03, 0x4C, 0xF2.toByte(),
            ),
            "useEventExperienceAccess result",
        )

        // StrictEq occupies four bytes. Force its destination r3 true and fill the remaining
        // two bytes with operand-free AsyncBreakCheck instructions.
        byteArrayOf(
            0x78, 0x03, 0x62, 0x62,
        ).copyInto(bytes, destinationOffset = eventAccessAt + 8)

        val premiumReads = bytes.forcePremiumHookReads()
        if (premiumReads != EXPECTED_PREMIUM_HOOK_READS) {
            throw PatchException(
                "Expected $EXPECTED_PREMIUM_HOOK_READS usePremiumStatus().isPremium reads in " +
                    "Expand 2.5.0 (Hermes v96), found $premiumReads; refusing to patch.",
            )
        }

        val lockedProps = bytes.keepLockedPropsFalse()
        if (lockedProps != EXPECTED_LOCKED_PROPS) {
            throw PatchException(
                "Expected $EXPECTED_LOCKED_PROPS locked-prop normalizations in " +
                    "Expand 2.5.0 (Hermes v96), found $lockedProps; refusing to patch.",
            )
        }

        // CoursePreviewCtaCard renders the Gateway Voyage purchase panel.
        // LoadConstNull r0; Ret r0. The remainder of the component is unreachable.
        val gatewayPromotionAt = bytes.findUnique(
            byteArrayOf(
                0x6C, 0x04, 0x01,
                0x36, 0x0B, 0x04, 0x01, 0xEA.toByte(),
                0x37, 0x07, 0x04, 0x02, 0x49, 0xC2.toByte(),
            ),
            "CoursePreviewCtaCard Gateway promotion",
        )
        byteArrayOf(
            0x77, 0x00, 0x5C, 0x00,
        ).copyInto(bytes, destinationOffset = gatewayPromotionAt)

        // ExpandPlusCard is the "Unlock Expand Plus" promotion. It does not check
        // isPremium itself, so hide it for everyone.
        val expandPlusPromotionAt = bytes.findUnique(
            byteArrayOf(
                0x6C, 0x00, 0x01,
                0x37, 0x01, 0x00, 0x01, 0x9F.toByte(), 0xFA.toByte(),
                0x73, 0x13, 0xA1.toByte(), 0x39,
            ),
            "ExpandPlusCard promotion",
        )
        byteArrayOf(
            0x77, 0x00, 0x5C, 0x00,
        ).copyInto(bytes, destinationOffset = expandPlusPromotionAt)

        // Hermes v96 stores SHA-1(file without its final 20 bytes) in the footer.
        if (bytes.size < 20) {
            throw PatchException("$bundlePath is too small to be a valid Hermes bundle.")
        }
        val footerAt = bytes.size - 20
        val digest = MessageDigest.getInstance("SHA-1").digest(bytes.copyOf(footerAt))
        digest.copyInto(bytes, destinationOffset = footerAt)

        bundle.writeBytes(bytes)

        // Expo Updates caches the embedded Hermes bundle by the ID and commit time in
        // app.manifest. Without changing them, an in-place APK update can keep launching the
        // unpatched bundle copied by an earlier install. Give this modified embedded update a
        // deterministic ID based on its digest and a fresh commit time so Expo imports it.
        val manifestPath = "assets/app.manifest"
        val manifest = resourceFile(manifestPath)
        if (!manifest.exists()) {
            throw PatchException("$manifestPath missing; cannot refresh the Expo update identity.")
        }

        val manifestText = manifest.readText()
        val updateIdPattern = Regex(""""id":"[0-9a-fA-F-]{36}"""")
        val commitTimePattern = Regex(""""commitTime":\d+""")
        if (updateIdPattern.findAll(manifestText).count() != 1) {
            throw PatchException("Expected exactly one Expo update ID in $manifestPath.")
        }
        if (commitTimePattern.findAll(manifestText).count() != 1) {
            throw PatchException("Expected exactly one Expo commit time in $manifestPath.")
        }

        val patchedUpdateId = UUID.nameUUIDFromBytes(digest).toString()
        val patchedManifest = manifestText
            .replace(updateIdPattern, """"id":"$patchedUpdateId"""")
            .replace(commitTimePattern, """"commitTime":${System.currentTimeMillis()}""")
        manifest.writeText(patchedManifest)
    }
}

private const val EXPECTED_PREMIUM_HOOK_READS = 15
private const val EXPECTED_LOCKED_PROPS = 10

/**
 * `const { isPremium } = usePremiumStatus()` compiles to GetById of string 39576,
 * Call1, then GetById of string 63044. Replace that second read with LoadConstTrue
 * into the original destination register.
 */
private fun ByteArray.forcePremiumHookReads(): Int {
    var count = 0
    val last = size - 16
    var i = 0
    while (i <= last) {
        val callsLoadedHook = this[i] == GET_BY_ID &&
            this[i + 4] == USE_PREMIUM_STATUS_LOW &&
            this[i + 5] == USE_PREMIUM_STATUS_HIGH &&
            this[i + 6] == CALL1 &&
            this[i + 8] == this[i + 1] &&
            this[i + 9] == UNDEFINED_REGISTER
        if (callsLoadedHook) {
            val callResult = this[i + 7]
            val readAt = i + 10
            val readsPremium = this[readAt] == GET_BY_ID &&
                this[readAt + 2] == callResult &&
                this[readAt + 4] == IS_PREMIUM_LOW &&
                this[readAt + 5] == IS_PREMIUM_HIGH
            if (readsPremium) {
                val destination = this[readAt + 1]
                byteArrayOf(
                    LOAD_CONST_TRUE,
                    destination,
                    ASYNC_BREAK_CHECK,
                    ASYNC_BREAK_CHECK,
                    ASYNC_BREAK_CHECK,
                    ASYNC_BREAK_CHECK,
                ).copyInto(this, destinationOffset = readAt)
                count++
            }
        }
        i++
    }
    return count
}

/**
 * Cards copy a server `locked` or `isLocked` value over a local false default:
 *
 *   GetById <value>, ...
 *   LoadConstFalse <local>            (or LoadConstUndefined r3, then LoadConstFalse)
 *   JStrictEqual +7, <value>, r3
 *   Mov <local>, <value>
 *
 * Replace the Mov with LoadConstFalse of the same local so the server value is ignored.
 */
private fun ByteArray.keepLockedPropsFalse(): Int {
    var count = 0
    val last = size - 17
    var i = 0
    while (i <= last) {
        if (this[i] == GET_BY_ID && isLockString(i + 4)) {
            val serverValue = this[i + 1]
            val movAt = when {
                isDirectLockNormalization(i, serverValue) -> i + 12
                isUndefinedLockNormalization(i, serverValue) -> i + 14
                else -> -1
            }
            if (movAt >= 0) {
                val local = this[movAt + 1]
                this[movAt] = LOAD_CONST_FALSE
                this[movAt + 1] = local
                this[movAt + 2] = ASYNC_BREAK_CHECK
                count++
            }
        }
        i++
    }
    return count
}

private fun ByteArray.isLockString(at: Int): Boolean {
    val isLockedProp = this[at] == LOCKED_LOW && this[at + 1] == LOCKED_HIGH
    val isIsLockedProp = this[at] == IS_LOCKED_LOW && this[at + 1] == IS_LOCKED_HIGH
    return isLockedProp || isIsLockedProp
}

private fun ByteArray.isDirectLockNormalization(at: Int, serverValue: Byte): Boolean =
    this[at + 6] == LOAD_CONST_FALSE &&
        this[at + 8] == JSTRICT_EQUAL &&
        this[at + 9] == JSTRICT_EQUAL_OFFSET &&
        this[at + 10] == serverValue &&
        this[at + 11] == UNDEFINED_REGISTER &&
        this[at + 12] == MOV &&
        this[at + 14] == serverValue

private fun ByteArray.isUndefinedLockNormalization(at: Int, serverValue: Byte): Boolean =
    this[at + 6] == LOAD_CONST_UNDEFINED &&
        this[at + 7] == UNDEFINED_REGISTER &&
        this[at + 8] == LOAD_CONST_FALSE &&
        this[at + 10] == JSTRICT_EQUAL &&
        this[at + 11] == JSTRICT_EQUAL_OFFSET &&
        this[at + 12] == serverValue &&
        this[at + 13] == UNDEFINED_REGISTER &&
        this[at + 14] == MOV &&
        this[at + 16] == serverValue

/** Returns one match and rejects signatures that are missing or not unique. */
private fun ByteArray.findUnique(pattern: ByteArray, label: String): Int {
    if (pattern.isEmpty() || pattern.size > size) {
        throw PatchException("$label signature not found. $ONLY_250")
    }

    var found: Int? = null
    val last = size - pattern.size
    outer@ for (i in 0..last) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) continue@outer
        }
        if (found != null) {
            throw PatchException("$label signature matched more than once; refusing to patch.")
        }
        found = i
    }
    return found ?: throw PatchException("$label signature not found. $ONLY_250")
}

private const val ONLY_250 = "This patch only supports Expand 2.5.0 (Hermes v96)."

private const val GET_BY_ID: Byte = 0x37
private const val CALL1: Byte = 0x51
private const val MOV: Byte = 0x08
private const val LOAD_CONST_UNDEFINED: Byte = 0x76
private const val LOAD_CONST_TRUE: Byte = 0x78
private const val LOAD_CONST_FALSE: Byte = 0x79
private const val ASYNC_BREAK_CHECK: Byte = 0x62
private const val JSTRICT_EQUAL: Byte = 0xBC.toByte()
private const val JSTRICT_EQUAL_OFFSET: Byte = 0x07
private const val UNDEFINED_REGISTER: Byte = 0x03

// Little-endian string ids from the 2.5.0 bundle.
private const val USE_PREMIUM_STATUS_LOW: Byte = 0x98.toByte()
private const val USE_PREMIUM_STATUS_HIGH: Byte = 0x9A.toByte()
private const val IS_PREMIUM_LOW: Byte = 0x44
private const val IS_PREMIUM_HIGH: Byte = 0xF6.toByte()
private const val LOCKED_LOW: Byte = 0x9E.toByte()
private const val LOCKED_HIGH: Byte = 0x6E
private const val IS_LOCKED_LOW: Byte = 0xF7.toByte()
private const val IS_LOCKED_HIGH: Byte = 0xF5.toByte()
