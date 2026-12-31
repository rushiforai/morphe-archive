package arpit.morphe.patches.rpdiet.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.rpdiet.shared.Constants.COMPATIBILITY_RPDIET
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"

/** Hermes bytecode version shipped by RP Diet 1.58.10. */
private const val HERMES_VERSION = 96

private val HERMES_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03,
    0xC1.toByte(), 0x03, 0x19, 0x1F,
)

/**
 * Stock bundle identity for RP Diet 1.58.10 (3443).
 *
 * The embedded `assets/index.android.bundle` is 6,981,796 bytes; the last 20 bytes
 * are the Hermes SHA-1 trailer over the preceding bytes
 * (`4efe1aac32bf7929f58007052e1987796097b9e3`) and the full-file SHA-256 is
 * `859c6bcb12078ba2b73194f12f1482d44a7a6dc81c29fc5d0ae85ec6bed4809a`. Any other
 * bundle fails the patch before a single byte is rewritten, so a different release
 * or an already-patched bundle can never be corrupted.
 */
private const val EXPECTED_BUNDLE_SIZE = 6_981_796
private const val EXPECTED_STOCK_SHA1 = "4efe1aac32bf7929f58007052e1987796097b9e3"
private const val EXPECTED_STOCK_SHA256 = "859c6bcb12078ba2b73194f12f1482d44a7a6dc81c29fc5d0ae85ec6bed4809a"

// Header/table layout (128-byte header, 16-byte v96 small function headers, 20-byte trailer).
private const val HEADER_SIZE = 128
private const val HEADER_FIELDS_OFFSET = 32
private const val HEADER_FIELD_COUNT = 19
private const val SMALL_FUNCTION_HEADER_SIZE = 16
private const val HASH_SIZE = 20

// Header fields at offset 32 (u32 LE) for the verified v96 layout.
private const val EXPECTED_FUNCTION_COUNT = 35_641
private const val EXPECTED_STRING_KIND_COUNT = 3
private const val EXPECTED_IDENTIFIER_COUNT = 22_761
private const val EXPECTED_STRING_COUNT = 40_573
private const val EXPECTED_OVERFLOW_STRING_COUNT = 454
private const val EXPECTED_STRING_STORAGE_SIZE = 831_870

private const val SMALL_STRING_OFFSET_MASK = 0x7FFFFF
private const val OVERFLOW_LENGTH = 0xFF
private const val SMALL_FUNCTION_OFFSET_MASK = 0x1FFFFFF
private const val SMALL_FUNCTION_BYTECODE_SIZE_MASK = 0x7FFF
private const val OVERFLOWED_FLAG = 0x20

/**
 * String-table anchors resolved at patch time (never trusted from a hardcoded id
 * alone). The ids below are the verified 1.58.10 values:
 * - `showSubscribeModal` (32559) is the property read at Site B;
 * - `isHardLocked` (39091) is the property read at Site C;
 * - `SubExpiredError` (27952) and `validateSubscription` (25426) identify the
 *   subscription-validation thunk at Site A.
 * `showSubscribeModal` / `isHardLocked` are also compared with the 16-bit operand
 * stored in the `GetById` instructions at Sites B and C, and every id must fit in
 * that 16-bit operand (an id > 0xFFFF would mean a long `GetById` variant and an
 * unsupported build).
 */
private const val SHOW_SUBSCRIBE_MODAL = "showSubscribeModal"
private const val EXPECTED_SHOW_SUBSCRIBE_MODAL_ID = 32_559
private const val IS_HARD_LOCKED = "isHardLocked"
private const val EXPECTED_IS_HARD_LOCKED_ID = 39_091
private const val SUB_EXPIRED_ERROR = "SubExpiredError"
private const val EXPECTED_SUB_EXPIRED_ERROR_ID = 27_952
private const val VALIDATE_SUBSCRIPTION = "validateSubscription"
private const val EXPECTED_VALIDATE_SUBSCRIPTION_ID = 25_426

/**
 * Site A — no-access branch of the `PURCHASES/validateSubscription` thunk
 * (Hermes generator body #11749, 494 bytes at file offset `0x00349a17`).
 *
 * The thunk dispatches `recordValidation(Date.now())`, refreshes the user from
 * the server, then computes `filterHasDietAccess(user.activeSubscriptions)` and
 * takes the `JmpTrue` at body `+0x11b` (`08 05 06 90 33 06` = `Mov r5, r6;
 * JmpTrue +51, r6`) to the success path when a diet subscription exists. On the
 * no-access branch at `+0x11e` (file offset `0x00349b35`) it constructs and
 * throws `SubExpiredError`, and the catch handler dispatches `removeIap()`,
 * clearing `local.activeSub` and appending a failure record to
 * `local.iapValidation.failures`.
 *
 * Verifying the preceding branch (`90 33 06` jumps to `+0x14e`) and the first
 * 20 bytes of the throw block pins the exact instruction boundary before the
 * rewrite:
 *
 *   2e 07 02 00  LoadFromEnvironment r7, r2, 0
 *   2e 08 02 01  LoadFromEnvironment r8, r2, 1
 *   6e 06 0c 49  NewObject r6, cache 0x490c   ; SubExpiredError
 *   06 08 06     ...
 *   53 06 07 04 06 ... (rest of the throw block, now unreachable)
 *
 * The 5-byte replacement `76 04 88 5c 04` is
 * `LoadConstUndefined r4; CompleteGenerator; Ret r4`. The generator resolves
 * `undefined` instead of throwing, so `removeIap()` / failure accumulation never
 * runs. Because `recordValidation(now)` is dispatched before the branch,
 * `local.iapValidation.lastValidationAtMs` still advances on every call, which is
 * what keeps `PurchaseManager.check()` from tripping its "too long without
 * validation" timer. Paid accounts keep hitting the untouched success path.
 */
private const val VALIDATE_SUBSCRIPTION_FUNCTION_ID = 11_749
private const val VALIDATE_SUBSCRIPTION_FUNCTION_OFFSET = 0x00349A17
private const val VALIDATE_SUBSCRIPTION_FUNCTION_SIZE = 494
private const val SITE_A_OFFSET = 0x00349B35 // function + 0x11e
private val SITE_A_PRE_BRANCH_BYTES = byteArrayOf(
    0x08, 0x05, 0x06,
    0x90.toByte(), 0x33, 0x06,
)
private val SITE_A_PRE_BYTES = byteArrayOf(
    0x2E, 0x07, 0x02, 0x00,
    0x2E, 0x08, 0x02, 0x01,
    0x6E, 0x06, 0x0C, 0x49,
    0x06, 0x08, 0x06, 0x53,
    0x06, 0x07, 0x04, 0x06,
)
private val SITE_A_PATCH_BYTES = byteArrayOf(
    0x76, 0x04, // LoadConstUndefined r4
    0x88.toByte(), // CompleteGenerator
    0x5C, 0x04, // Ret r4
)

/**
 * Site B — onboarding paywall read in the `DietGoalsCustom` screen's generator
 * body #25214 (198 bytes at file offset `0x00535dc5`, invoked by the
 * `leaveThisPlace` handler #25215).
 *
 * The generator reads `props.state.showSubscribeModal` at body `+0x3c` and,
 * when it is truthy, the `JmpTrue` at `+0x53` routes the Continue button to
 * `SCREENS.Subscribe` instead of `navigation.to(props.screenMeta.nextScreenKey)`.
 * The 6-byte `GetById r4, r0, cache 6, "showSubscribeModal"` at file offset
 * `0x00535e01` is preceded by the `GetByIdShort r0, r0, cache 5, "state"`
 * instruction (`36 00 00 05 dc`). Both bytes and the 16-bit string id are
 * verified before rewriting.
 *
 * The replacement `79 04 79 04 79 04` is three `LoadConstFalse r4` instructions
 * filling the same 6 bytes, so `r4 === false` and the branch falls through to the
 * normal next-screen navigation. The `editReturnToSummary` path jumps over this
 * block at `+0x14` and is untouched.
 */
private const val DIET_GOALS_GENERATOR_FUNCTION_ID = 25_214
private const val DIET_GOALS_GENERATOR_OFFSET = 0x00535DC5
private const val DIET_GOALS_GENERATOR_SIZE = 198
private const val SITE_B_OFFSET = 0x00535E01 // function + 0x3c
private val SITE_B_PRE_STATE_BYTES = byteArrayOf(
    0x36, 0x00, 0x00, 0x05, 0xDC.toByte(),
)
private val SITE_B_PRE_BYTES = byteArrayOf(
    0x37, 0x04, 0x00, 0x06,
    0x2F, 0x7F,
)
private val SITE_B_PATCH_BYTES = byteArrayOf(
    0x79, 0x04,
    0x79, 0x04,
    0x79, 0x04,
)

/**
 * Site C (hardening) — period subscription validator `PurchaseManager.check`
 * generator body #35357 (450 bytes at file offset `0x00695448`, mounted in the
 * root tree).
 *
 * At body `+0x0f` the generator reads `props.isHardLocked` via
 * `GetById r1, r3, cache 1, "isHardLocked"`; the surrounding generator prologue
 * checks the resume state and then runs `this.validate()` and evaluates
 * `tooLongWithoutValidation` (15 days) / `tooManyFailures` (> 3), navigating to
 * `SCREENS.InvalidSubscriptionModal` when either trips. Site A already keeps the
 * online path from failing; this rewrite additionally makes the validator a
 * no-op so the offline > 15 days edge case cannot show the invalid-subscription
 * modal.
 *
 * The 6-byte replacement `76 00 88 5c 00 00` is
 * `LoadConstUndefined r0; CompleteGenerator; Ret r0; Unreachable`, so the
 * generator completes immediately. The 16-bit string id in the pre-bytes is
 * verified against the resolved `isHardLocked` id before rewriting.
 */
private const val PURCHASE_MANAGER_CHECK_FUNCTION_ID = 35_357
private const val PURCHASE_MANAGER_CHECK_OFFSET = 0x00695448
private const val PURCHASE_MANAGER_CHECK_SIZE = 450
private const val SITE_C_OFFSET = 0x00695457 // function + 0x0f
private val SITE_C_PRE_BYTES = byteArrayOf(
    0x37, 0x01, 0x03, 0x01,
    0xB3.toByte(), 0x98.toByte(),
)
private val SITE_C_PATCH_BYTES = byteArrayOf(
    0x76, 0x00, // LoadConstUndefined r0
    0x88.toByte(), // CompleteGenerator
    0x5C, 0x00, // Ret r0
    0x00, // Unreachable
)

/**
 * Unlocks RP Diet premium access.
 *
 * RP Diet is a React Native app: the subscription model lives in JavaScript
 * compiled to Hermes bytecode (HBC v96) inside `assets/index.android.bundle` of
 * the base APK. The DEX only holds the React Native shell, the native billing
 * wrapper (`RPPaymentsModule`) and SDKs; the JS posts Play purchase tokens to the
 * server and derives access solely from the server-provided
 * `user.activeSubscriptions`.
 *
 * The verified client gate model (see `analysis/rpdiet/notes/`):
 * 1. `DietGoalsCustom` (onboarding) computes `showSubscribeModal` from
 *    `getActiveSubscriptions(state).length < 1` and `leaveThisPlace` routes to
 *    `SCREENS.Subscribe` when the flag is truthy — Site B.
 * 2. `PURCHASES/validateSubscription` refreshes the user from the server, then
 *    `filterHasDietAccess(user.activeSubscriptions)`; when the result is empty
 *    it throws `SubExpiredError` and the catch handler dispatches `removeIap()`,
 *    which clears `local.activeSub` and appends a failure record — Site A.
 * 3. `PurchaseManager.check()` (root tree) periodically re-runs validation and
 *    navigates to `SCREENS.InvalidSubscriptionModal` once validation has not
 *    succeeded for 15 days or more than 3 failures accumulated — Site C disables
 *    that periodic navigator.
 *
 * Why these sites rather than the selectors / `filterHasDietAccess`:
 * - `filterHasDietAccess(subs)` (#7173) only filters an array; for a free account
 *   the input `activeSubscriptions` is already empty (`[]`), so forcing its
 *   predicate cannot conjure an element, and a synthetic subscription object would
 *   require building a fresh object literal in bytecode.
 * - `getActiveSubscriptions` (#19126) returns that filtered array; returning a
 *   non-array truthy value breaks `.length`, `.find`, `.some` and `.map` in
 *   `validateSubscription` and the subscribe screens.
 * Rewriting the two decision points (plus the periodic validator) is smaller,
 * exact, and leaves all paid-account code paths untouched.
 *
 * Stock verification: the bundle must match the 1.58.10 size, Hermes magic,
 * version 96, header table counts, SHA-1 trailer (both recomputed and expected)
 * and full-file SHA-256 before any byte is changed. Site function headers, exact
 * pre-patch instruction bytes, the preceding branch/state anchors and the
 * string-table ids resolved at patch time are all checked; then the trailing
 * 20-byte SHA-1 trailer is recomputed over the patched body. The 20-byte
 * `sourceHash` at offset 12 is the hash of the original JS sources and is left
 * untouched.
 *
 * Limitations — server-authoritative data is not changed:
 * - The backend still owns the account's `activeSubscriptions`; `refreshUser`
 *   still calls `GET /user` and its response is unchanged.
 * - Server-enforced endpoints, `/verifyTransactions`, `claimStoreEntitlements`,
 *   `restorePurchases` and Google Play Billing are untouched.
 * - Settings → Subscriptions / the Upgrade screen still read
 *   `getActiveSubscriptions` and will still show the account's real
 *   "no subscription" state if opened manually.
 * - The server force-upgrade hard lock (`serverForceUpgrade` /
 *   `isForceUpgradeVersionMismatch` -> `getIsHardLocked` screen) is a separate
 *   version gate and remains in effect if the backend raises the minimum version.
 * - The `PURCHASE_ACTIVE_MONTH` analytics event is not emitted on the no-access
 *   path after Site A.
 *
 * No Expo/CodePush OTA updater exists in this app (verified in
 * `analysis/rpdiet/notes/protections.md`), so no OTA-disable dependency is needed.
 */
@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock Premium",
    description = "Unlocks RP Diet premium access by rewriting the client-side " +
        "subscription gates in the Hermes bytecode bundle: the onboarding " +
        "`showSubscribeModal` check that routes to the Subscribe screen, the " +
        "`validateSubscription` thunk that throws `SubExpiredError` for accounts " +
        "without a diet subscription, and the periodic `PurchaseManager.check` " +
        "validator. The stock bundle is verified before patching and the bundle's " +
        "SHA-1 trailer is refreshed. Server-side account data and Google Play " +
        "Billing are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RPDIET)

    execute {
        val bundle = get(BUNDLE_PATH)
        if (!bundle.exists()) {
            throw PatchException("$BUNDLE_PATH not found in the base APK.")
        }

        val bytes = bundle.readBytes()
        val hermes = HermesBundle(bytes)
        hermes.verifyStock()
        hermes.patchPremiumGates()
        hermes.updateTrailingHash()
        bundle.writeBytes(bytes)
    }
}

/**
 * Reader/rewriter for the Hermes bytecode container shipped in RP Diet 1.58.10
 * (v96).
 *
 * Layout verified against the stock bundle:
 * 128-byte header; `functionCount` 16-byte v96 small function headers; string-kind
 * table; identifier hashes; small string table; overflow string table; string
 * storage; ...; 20-byte trailing SHA-1 trailer.
 *
 * v96 small function header (16 bytes at `128 + id * 16`):
 * - word0 bits 0..24 = bytecode offset (absolute file offset, mask `0x1FFFFFF`),
 *   bits 25..31 = parameter count;
 * - word1 bits 0..14 = bytecode size (mask `0x7FFF`), bits 15..31 = function name
 *   string id;
 * - byte 15 bit 5 = overflowed flag (the three functions patched here are not
 *   overflowed).
 *
 * String table entries: bit0 = UTF-16 flag, bits 1..23 = offset, bits 24..31 =
 * length; length `0xFF` means the offset field indexes the 8-byte `(offset,
 * length)` overflow table.
 */
private class HermesBundle(private val bytes: ByteArray) {
    private val header = IntArray(HEADER_FIELD_COUNT) { bytes.readUInt32(HEADER_FIELDS_OFFSET + it * 4) }

    private val functionCount get() = header[2]
    private val identifierCount get() = header[4]
    private val stringCount get() = header[5]
    private val overflowStringCount get() = header[6]
    private val stringStorageSize get() = header[7]

    private var stringTableOffset = 0
    private var overflowStringTableOffset = 0
    private var stringStorageOffset = 0

    /** Verifies this is the exact stock 1.58.10 bundle before any rewrite. */
    fun verifyStock() {
        if (bytes.size != EXPECTED_BUNDLE_SIZE) {
            throw PatchException(
                "Unsupported RP Diet bundle: expected $EXPECTED_BUNDLE_SIZE bytes for " +
                    "1.58.10 (3443), found ${bytes.size}."
            )
        }
        if (bytes.size < HEADER_SIZE + HASH_SIZE) {
            throw PatchException("RP Diet bundle is too small to be Hermes bytecode.")
        }
        for (index in HERMES_MAGIC.indices) {
            if (bytes[index] != HERMES_MAGIC[index]) {
                throw PatchException("RP Diet bundle is not Hermes bytecode (bad magic).")
            }
        }
        val version = bytes.readUInt32(8)
        if (version != HERMES_VERSION) {
            throw PatchException(
                "Unsupported RP Diet Hermes bytecode version: $version " +
                    "(expected $HERMES_VERSION for 1.58.10)."
            )
        }
        if (header[0] != bytes.size) {
            throw PatchException(
                "RP Diet bundle length mismatch: header declares ${header[0]} bytes, " +
                    "file has ${bytes.size}."
            )
        }

        requireHeaderField("functionCount", functionCount, EXPECTED_FUNCTION_COUNT)
        requireHeaderField("stringKindCount", header[3], EXPECTED_STRING_KIND_COUNT)
        requireHeaderField("identifierCount", identifierCount, EXPECTED_IDENTIFIER_COUNT)
        requireHeaderField("stringCount", stringCount, EXPECTED_STRING_COUNT)
        requireHeaderField("overflowStringCount", overflowStringCount, EXPECTED_OVERFLOW_STRING_COUNT)
        requireHeaderField("stringStorageSize", stringStorageSize, EXPECTED_STRING_STORAGE_SIZE)

        val kindsOffset = HEADER_SIZE.toLong() + functionCount.toLong() * SMALL_FUNCTION_HEADER_SIZE
        val identifierOffset = kindsOffset + header[3].toLong() * 4
        val stringsOffset = identifierOffset + identifierCount.toLong() * 4
        val overflowOffset = stringsOffset + stringCount.toLong() * 4
        val storageOffset = overflowOffset + overflowStringCount.toLong() * 8
        if (storageOffset + stringStorageSize > bytes.size - HASH_SIZE) {
            throw PatchException(
                "RP Diet bundle tables extend past the end of the file: string storage " +
                    "ends at ${storageOffset + stringStorageSize}, file data ends at " +
                    "${bytes.size - HASH_SIZE}."
            )
        }
        stringTableOffset = stringsOffset.toInt()
        overflowStringTableOffset = overflowOffset.toInt()
        stringStorageOffset = storageOffset.toInt()

        val bodyEnd = bytes.size - HASH_SIZE
        val storedTrailer = bytes.copyOfRange(bodyEnd, bytes.size)
        val computedDigest = sha1OfPrefix(bytes, bodyEnd)
        if (!computedDigest.contentEquals(storedTrailer)) {
            throw PatchException(
                "RP Diet bundle SHA-1 trailer mismatch: stored ${storedTrailer.toHex()}, " +
                    "computed ${computedDigest.toHex()}. Refusing to patch a corrupt or " +
                    "unexpected bundle."
            )
        }
        val computedHex = computedDigest.toHex()
        if (computedHex != EXPECTED_STOCK_SHA1) {
            throw PatchException(
                "Unsupported RP Diet bundle: expected stock SHA-1 $EXPECTED_STOCK_SHA1 " +
                    "for 1.58.10 (3443), found $computedHex. Refusing to patch an " +
                    "unexpected or already-modified bundle."
            )
        }
        val sha256Hex = MessageDigest.getInstance("SHA-256").digest(bytes).toHex()
        if (sha256Hex != EXPECTED_STOCK_SHA256) {
            throw PatchException(
                "Unsupported RP Diet bundle: expected stock SHA-256 $EXPECTED_STOCK_SHA256 " +
                    "for 1.58.10 (3443), found $sha256Hex."
            )
        }
    }

    /**
     * Resolves the string anchors, verifies the three patch sites against the
     * stock bytes, and rewrites the two subscription decision points plus the
     * periodic validator.
     */
    fun patchPremiumGates() {
        // Resolve the anchors from the string table first. `showSubscribeModal`
        // and `isHardLocked` are the property ids stored in the GetById operands
        // at Sites B and C; `SubExpiredError` / `validateSubscription` pin the
        // identity of the throw branch rewritten at Site A.
        val showSubscribeModalId = requireStringId(
            SHOW_SUBSCRIBE_MODAL,
            EXPECTED_SHOW_SUBSCRIBE_MODAL_ID,
        )
        val isHardLockedId = requireStringId(IS_HARD_LOCKED, EXPECTED_IS_HARD_LOCKED_ID)
        val subExpiredErrorId = requireStringId(SUB_EXPIRED_ERROR, EXPECTED_SUB_EXPIRED_ERROR_ID)
        val validateSubscriptionId = requireStringId(
            VALIDATE_SUBSCRIPTION,
            EXPECTED_VALIDATE_SUBSCRIPTION_ID,
        )
        for ((name, id) in listOf(
            SHOW_SUBSCRIBE_MODAL to showSubscribeModalId,
            IS_HARD_LOCKED to isHardLockedId,
            SUB_EXPIRED_ERROR to subExpiredErrorId,
            VALIDATE_SUBSCRIPTION to validateSubscriptionId,
        )) {
            if (id > 0xFFFF) {
                throw PatchException(
                    "RP Diet '$name' string id $id does not fit in the 16-bit GetById " +
                        "operand; this build is not supported."
                )
            }
        }

        // Site A: validateSubscription thunk no-access branch.
        requireFunctionHeader(
            VALIDATE_SUBSCRIPTION_FUNCTION_ID,
            VALIDATE_SUBSCRIPTION_FUNCTION_OFFSET,
            VALIDATE_SUBSCRIPTION_FUNCTION_SIZE,
            "validateSubscription thunk",
        )
        requireBytes(
            SITE_A_OFFSET - SITE_A_PRE_BRANCH_BYTES.size,
            SITE_A_PRE_BRANCH_BYTES,
            "Site A preceding Mov/JmpTrue branch",
        )
        requireBytes(SITE_A_OFFSET, SITE_A_PRE_BYTES, "Site A SubExpiredError throw block")
        SITE_A_PATCH_BYTES.copyInto(bytes, SITE_A_OFFSET)

        // Site B: DietGoalsCustom leaveThisPlace showSubscribeModal read.
        requireFunctionHeader(
            DIET_GOALS_GENERATOR_FUNCTION_ID,
            DIET_GOALS_GENERATOR_OFFSET,
            DIET_GOALS_GENERATOR_SIZE,
            "DietGoalsCustom leaveThisPlace generator",
        )
        requireBytes(
            SITE_B_OFFSET - SITE_B_PRE_STATE_BYTES.size,
            SITE_B_PRE_STATE_BYTES,
            "Site B preceding GetByIdShort 'state'",
        )
        requireBytes(SITE_B_OFFSET, SITE_B_PRE_BYTES, "Site B GetById 'showSubscribeModal'")
        if (bytes.readUInt16(SITE_B_OFFSET + 4) != showSubscribeModalId) {
            throw PatchException(
                "RP Diet Site B reads string id ${bytes.readUInt16(SITE_B_OFFSET + 4)}, " +
                    "expected $showSubscribeModalId ('$SHOW_SUBSCRIBE_MODAL')."
            )
        }
        SITE_B_PATCH_BYTES.copyInto(bytes, SITE_B_OFFSET)

        // Site C: PurchaseManager.check isHardLocked read (periodic validator no-op).
        requireFunctionHeader(
            PURCHASE_MANAGER_CHECK_FUNCTION_ID,
            PURCHASE_MANAGER_CHECK_OFFSET,
            PURCHASE_MANAGER_CHECK_SIZE,
            "PurchaseManager.check generator",
        )
        requireBytes(SITE_C_OFFSET, SITE_C_PRE_BYTES, "Site C GetById 'isHardLocked'")
        if (bytes.readUInt16(SITE_C_OFFSET + 4) != isHardLockedId) {
            throw PatchException(
                "RP Diet Site C reads string id ${bytes.readUInt16(SITE_C_OFFSET + 4)}, " +
                    "expected $isHardLockedId ('$IS_HARD_LOCKED')."
            )
        }
        SITE_C_PATCH_BYTES.copyInto(bytes, SITE_C_OFFSET)
    }

    /** Recomputes and writes the trailing 20-byte SHA-1 over the patched bundle body. */
    fun updateTrailingHash() {
        sha1OfPrefix(bytes, bytes.size - HASH_SIZE).copyInto(bytes, bytes.size - HASH_SIZE)
    }

    private fun requireHeaderField(name: String, actual: Int, expected: Int) {
        if (actual != expected) {
            throw PatchException(
                "Unsupported RP Diet bundle: header $name is $actual, expected $expected " +
                    "for 1.58.10 (3443)."
            )
        }
    }

    private fun requireFunctionHeader(
        functionId: Int,
        expectedOffset: Int,
        expectedSize: Int,
        label: String,
    ) {
        if (functionId < 0 || functionId >= functionCount) {
            throw PatchException("RP Diet function #$functionId ($label) is out of range.")
        }
        val entry = HEADER_SIZE + functionId * SMALL_FUNCTION_HEADER_SIZE
        val word0 = bytes.readUInt32(entry)
        val word1 = bytes.readUInt32(entry + 4)
        val overflowed = (bytes[entry + 15].toInt() and OVERFLOWED_FLAG) != 0
        if (overflowed) {
            throw PatchException(
                "RP Diet function #$functionId ($label) uses an overflowed large header; " +
                    "unsupported bundle layout."
            )
        }
        val offset = word0 and SMALL_FUNCTION_OFFSET_MASK
        val size = word1 and SMALL_FUNCTION_BYTECODE_SIZE_MASK
        if (offset != expectedOffset || size != expectedSize) {
            throw PatchException(
                "Unsupported RP Diet bundle: function #$functionId ($label) is at " +
                    "0x${offset.toString(16)} size $size, expected 0x" +
                    "${expectedOffset.toString(16)} size $expectedSize for 1.58.10."
            )
        }
    }

    private fun requireBytes(offset: Int, expected: ByteArray, label: String) {
        if (offset < 0 || offset.toLong() + expected.size > bytes.size - HASH_SIZE) {
            throw PatchException(
                "RP Diet $label at 0x${offset.toString(16)} is out of range."
            )
        }
        for (index in expected.indices) {
            if (bytes[offset + index] != expected[index]) {
                throw PatchException(
                    "RP Diet $label validation failed at 0x${offset.toString(16)}: " +
                        "expected ${expected.toHex()}, found " +
                        "${bytes.copyOfRange(offset, offset + expected.size).toHex()}."
                )
            }
        }
    }

    /** Resolves [value] in the string table and requires the expected stock id. */
    private fun requireStringId(value: String, expectedId: Int): Int {
        val ids = stringIds(value)
        if (ids.size != 1) {
            throw PatchException(
                "Expected exactly one '$value' entry in the RP Diet string table, " +
                    "found ${ids.size}."
            )
        }
        val id = ids.single()
        if (id != expectedId) {
            throw PatchException(
                "Unsupported RP Diet bundle: '$value' resolved to string id $id, " +
                    "expected $expectedId for 1.58.10 (3443)."
            )
        }
        return id
    }

    /** Returns every string-table index whose contents equal [value]. */
    private fun stringIds(value: String): List<Int> {
        val target = value.toByteArray(Charsets.UTF_8)
        if (target.any { (it.toInt() and 0xFF) > 0x7F }) {
            throw PatchException("Unsupported non-ASCII string lookup '$value'.")
        }
        val ids = ArrayList<Int>()
        for (index in 0 until stringCount) {
            val raw = bytes.readUInt32(stringTableOffset + index * 4)
            val isUtf16 = (raw and 1) != 0
            var offset = ((raw ushr 1) and SMALL_STRING_OFFSET_MASK).toLong()
            var length = ((raw ushr 24) and 0xFF).toLong()
            if (length == OVERFLOW_LENGTH.toLong()) {
                if (offset >= overflowStringCount) continue
                val entryOffset = overflowStringTableOffset + offset.toInt() * 8
                offset = bytes.readUInt32(entryOffset).toLong() and 0xFFFFFFFFL
                length = bytes.readUInt32(entryOffset + 4).toLong() and 0xFFFFFFFFL
            }
            if (length != target.size.toLong()) continue
            if (isUtf16) {
                if (offset * 2 + length * 2 > stringStorageSize) continue
                val start = stringStorageOffset + offset.toInt() * 2
                var matches = true
                for (position in target.indices) {
                    if (bytes.readUInt16(start + position * 2) != (target[position].toInt() and 0xFF)) {
                        matches = false
                        break
                    }
                }
                if (matches) ids += index
            } else {
                if (offset + length > stringStorageSize) continue
                val start = stringStorageOffset + offset.toInt()
                var matches = true
                for (position in target.indices) {
                    if (bytes[start + position] != target[position]) {
                        matches = false
                        break
                    }
                }
                if (matches) ids += index
            }
        }
        return ids
    }
}

private fun sha1OfPrefix(bytes: ByteArray, length: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").also { it.update(bytes, 0, length) }.digest()

private fun ByteArray.readUInt16(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8)

private fun ByteArray.readUInt32(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

private fun ByteArray.toHex(): String = joinToString("") { byte ->
    (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
}
