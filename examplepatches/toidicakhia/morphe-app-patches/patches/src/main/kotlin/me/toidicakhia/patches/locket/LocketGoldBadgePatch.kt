package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val PATCH_NAME = "Keep Gold badge toggle state local"

/** SHA-1 of the 1.247.3 Hermes bundle without its 20-byte footer. */
private const val ORIGINAL_BUNDLE_SHA1 = "762558786869a28f3bcb885c283f312a4cb9067e"

/** Module that creates and exports the user-preferences helpers and MMKV. */
private const val USER_PREFERENCES_MODULE_ID = 1442

/**
 * The user module factory is relocated so it can publish its own `require`
 * function before returning. The prelude only installs Metro's global `__r`
 * when it is the first bundle, which is not guaranteed for Locket's release
 * bundle; without the explicit store the badge getter crashed with
 * `undefined is not a function`.
 */
private val FACTORY_GOLD_STORE = "7301f5a82a020401".hexToByteArray()

/**
 * Unique global property that receives the captured require function. Metro's
 * `__r` can be replaced by Locket's async-bundle runtime after startup, so the
 * getter must not depend on it.
 */
private const val GLOBAL_REQUIRE_KEY = "locket_gold_badge"

/**
 * Per-session copy of the toggle value so the UI keeps working even if the
 * preference helper is unavailable. `locket_gold` does not collide with any
 * existing global (writing to `gold_badge_enabled` on the Hermes global object
 * segfaults the VM).
 */
private const val GLOBAL_VALUE_KEY = "locket_gold"

/**
 * `LoadConstString r3, "dismissedProfileQrCodeDiscoveryTooltip"` in the
 * user-preferences factory. The existing profile-QR tooltip preference is
 * repurposed for the badge state: its helper already owns the real MMKV
 * instance in its closure environment, while the exported
 * `userPreferencesMMKV` getter returns a copy whose Nitro method binding is
 * gone.
 */
private val REPURPOSED_KEY_LOAD = byteArrayOf(0x73, 0x03, 0x16, 0x0E)

/** Profile-QR tooltip setter: key lookup followed by a hardcoded `true`. */
private val SETTER_PATTERN =
    "370100020083780054000203010076005c00".hexToByteArray()

/** Replacement that stores the incoming boolean argument instead. */
private val SETTER_REPLACEMENT =
    "3701000200836c04015400020301045c0000".hexToByteArray()

/** Original 16-byte body of `doesUserHaveGoldBadge()`. */
private val ORIGINAL_GETTER = "2900002e0100046c00010f0000015c00".hexToByteArray()

/** The server-sync effect closure in `useCustomization()`. */
private val ORIGINAL_SYNC_EFFECT =
    ("2904002e0104037600bc6001002901012e02010837030201aab62e05040077020e0605027602900906" +
        "37020502bb6453060300022e050403bc2b06052e03010e030240020678a5400205cba42e05040440" +
        "0205c4842e040401400204e6b153020300022e0101115c015c00").hexToByteArray()

/** Highest register used by the relocated getter is r11. */
private const val GETTER_FRAME_SIZE = 12

/** Highest read-cache slot used by the relocated getter. */
private const val GETTER_HIGHEST_READ_CACHE_INDEX = 4

/**
 * Persists the "Locket Gold badge" toggle in Locket's own MMKV store:
 *
 * - The user module factory publishes its `require` function through a global.
 * - `doesUserHaveGoldBadge()` is relocated before the Hermes footer. It calls
 *   the user-preferences helper, which owns the native MMKV instance.
 * - One rarely used preference (the dismissed profile QR tooltip) is re-keyed
 *   to `gold_badge_enabled` so the helper reads and writes the badge state.
 * - That helper's setter hardcodes `true`; it is rewritten to store its
 *   argument, so both the on and off positions persist.
 * - The `useCustomization()` effect writes the boolean through the same
 *   preference helper and keeps a per-session global copy for the UI.
 */
@Suppress("unused")
val locketGoldBadgePatch = resourcePatch(
    name = PATCH_NAME,
    description = "Makes the 'Locket Gold badge' toggle work without a subscription. " +
        "The last on/off position is stored in Locket's local MMKV state file and " +
        "restored after a restart, instead of being written to Locket's servers, " +
        "which reject badge changes from unsubscribed accounts. Client-side only: " +
        "the badge is not stored on Locket's servers.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraMenuPatch)

    execute {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)
        bytecode.requireOriginalBundle()

        val keyId = bytecode.hermesStringId("gold_badge_enabled")
        val requireGlobalId = bytecode.hermesStringId(GLOBAL_REQUIRE_KEY)
        val valueGlobalId = bytecode.hermesStringId(GLOBAL_VALUE_KEY)
        val preferencesId = bytecode.hermesStringId("userPreferences")
        val methodsId = bytecode.hermesStringId("methods")
        val getBadgeMethodId = bytecode.hermesStringId("getDismissedProfileQrCodeDiscoveryTooltip")
        val setBadgeMethodId = bytecode.hermesStringId("setDismissedProfileQrCodeDiscoveryTooltip")
        val functionTypeId = bytecode.hermesStringId("function")

        // Re-key the profile-QR tooltip preference to the badge state.
        val repurposedKeyOffset = bytecode.uniqueOffset(
            REPURPOSED_KEY_LOAD,
            "the dismissed profile QR tooltip preference key"
        )
        byteArrayOf(
            0x73,
            0x03,
            keyId.toByte(),
            (keyId ushr 8).toByte()
        ).copyInto(bytecode, repurposedKeyOffset)

        // The profile-QR tooltip setter hardcodes true; make it store the
        // incoming boolean so the badge toggle can persist both states.
        val setterOffset = bytecode.uniqueOffset(
            SETTER_PATTERN,
            "the profile QR tooltip setter"
        )
        SETTER_REPLACEMENT.copyInto(bytecode, setterOffset)

        val getterOffset = bytecode.uniqueOffset(ORIGINAL_GETTER, "doesUserHaveGoldBadge()")
        val getterHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            getterOffset,
            ORIGINAL_GETTER.size
        )

        val effectOffset = bytecode.uniqueOffset(
            ORIGINAL_SYNC_EFFECT,
            "Locket Gold badge state sync effect"
        )

        // Relocate the user module factory and append a store of its require
        // function. This runs before the badge getter is ever called.
        val factoryStoreOffset = bytecode.uniqueOffset(
            FACTORY_GOLD_STORE,
            "the user module's locket_gold environment slot"
        )
        val factoryHeaderOffset = bytecode.findHermesFunctionContainingOffset(factoryStoreOffset)
        val factoryOffset = bytecode.readUInt32(factoryHeaderOffset) and 0x01FFFFFF
        val factorySize = bytecode.readUInt32(factoryHeaderOffset + 4) and 0x7FFF
        val relocatedFactory = buildRelocatedFactory(
            bytecode = bytecode,
            factoryOffset = factoryOffset,
            factorySize = factorySize,
            requireGlobalId = requireGlobalId
        )

        val patchedGetter = buildPatchedGetter(
            requireGlobalId = requireGlobalId,
            valueGlobalId = valueGlobalId,
            preferencesId = preferencesId,
            methodsId = methodsId,
            getBadgeMethodId = getBadgeMethodId,
            functionTypeId = functionTypeId
        )
        val effectHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            effectOffset,
            ORIGINAL_SYNC_EFFECT.size
        )
        val patchedEffect = buildPatchedSyncEffect(
            requireGlobalId = requireGlobalId,
            valueGlobalId = valueGlobalId,
            preferencesId = preferencesId,
            methodsId = methodsId,
            setBadgeMethodId = setBadgeMethodId,
            functionTypeId = functionTypeId
        )

        val footerOffset = bytecode.size - HERMES_SHA1_SIZE
        val patched = bytecode.copyOf(bytecode.size + patchedGetter.size + relocatedFactory.size)

        // Move the original SHA-1 footer to the new end of the file and use the
        // space it occupied for the relocated getter and factory.
        bytecode.copyInto(patched, 0, 0, footerOffset)
        bytecode.copyInto(patched, patched.size - HERMES_SHA1_SIZE, footerOffset)
        patchedGetter.copyInto(patched, footerOffset)
        val relocatedFactoryOffset = footerOffset + patchedGetter.size
        relocatedFactory.copyInto(patched, relocatedFactoryOffset)

        val originalWord0 = patched.readUInt32(getterHeaderOffset)
        val paramCount = (originalWord0 ushr 25) and 0x7F
        val functionName = (patched.readUInt32(getterHeaderOffset + 4) ushr 15) and 0x1FFFF
        val infoOffset = patched.readUInt32(getterHeaderOffset + 8) and 0x01FFFFFF
        val flags = (patched.readUInt32(getterHeaderOffset + 12) ushr 24) and 0xFF

        patched.writeUInt32(
            getterHeaderOffset,
            (footerOffset and 0x01FFFFFF) or (paramCount shl 25)
        )
        patched.writeUInt32(
            getterHeaderOffset + 4,
            (patchedGetter.size and 0x7FFF) or (functionName shl 15)
        )
        patched.writeUInt32(
            getterHeaderOffset + 8,
            infoOffset or (GETTER_FRAME_SIZE shl 25)
        )
        patched.writeUInt32(
            getterHeaderOffset + 12,
            (GETTER_HIGHEST_READ_CACHE_INDEX shl 8) or (flags shl 24)
        )

        patched.updateRelocatedHeader(
            headerOffset = factoryHeaderOffset,
            newOffset = relocatedFactoryOffset,
            newSize = relocatedFactory.size
        )

        val effectBodyOffset = effectOffset + 13
        val effectReturnOffset = effectOffset + ORIGINAL_SYNC_EFFECT.size - 2
        if (effectBodyOffset + patchedEffect.size > effectReturnOffset) {
            throw PatchException("The patched Gold badge effect does not fit in its original body.")
        }
        val effectWord3 = patched.readUInt32(effectHeaderOffset + 12)
        patched.writeUInt32(
            effectHeaderOffset + 12,
            (effectWord3 and 0xFFFF00FF.toInt()) or (5 shl 8)
        )
        patchedEffect.copyInto(patched, effectBodyOffset)
        patched.fill(0, effectBodyOffset + patchedEffect.size, effectReturnOffset)

        patched.writeUInt32(32, patched.size)
        patched.rehashHermes()

        bundle.writeBytes(patched)
    }
}

private fun ByteArray.requireOriginalBundle() {
    val footerOffset = size - HERMES_SHA1_SIZE
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(this, 0, footerOffset)
    val actual = digest.digest()

    if (!copyOfRange(footerOffset, size).contentEquals(actual)) {
        throw PatchException("The Hermes footer in $HERMES_BUNDLE_PATH does not match its contents.")
    }

    val actualSha1 = actual.joinToString("") { "%02x".format(it) }
    if (actualSha1 != ORIGINAL_BUNDLE_SHA1) {
        throw PatchException(
            "Unsupported $HERMES_BUNDLE_PATH (sha1=$actualSha1); expected the " +
                "Locket 1.247.3 bundle."
        )
    }
}

private fun ByteArray.uniqueOffset(pattern: ByteArray, label: String): Int {
    val offset = indexOfSequence(pattern)
    if (offset == -1) {
        throw PatchException("Could not locate $label in $HERMES_BUNDLE_PATH.")
    }
    if (indexOfSequence(pattern, offset + 1) != -1) {
        throw PatchException("$label is not unique in $HERMES_BUNDLE_PATH.")
    }
    return offset
}

/**
 * Copies the user module factory without its final `Ret` and appends a store of
 * the factory's `require` parameter into a global.
 */
private fun buildRelocatedFactory(
    bytecode: ByteArray,
    factoryOffset: Int,
    factorySize: Int,
    requireGlobalId: Int
): ByteArray {
    val bodySize = factorySize - 2
    if (bodySize < 0 ||
        !bytecode.copyOfRange(factoryOffset + bodySize, factoryOffset + factorySize)
            .contentEquals(byteArrayOf(0x5C, 0x00))
    ) {
        throw PatchException("The user module factory does not end with Ret.")
    }

    val relocated = ByteArray(bodySize + 13)
    bytecode.copyInto(relocated, 0, factoryOffset, factoryOffset + bodySize)

    var position = bodySize
    // LoadParam r3, 2
    relocated[position++] = 0x6C
    relocated[position++] = 0x03
    relocated[position++] = 0x02
    // GetGlobalObject r1
    relocated[position++] = 0x30
    relocated[position++] = 0x01
    // PutById r1, r3, 0, "locket_gold_badge"
    relocated[position++] = 0x3B
    relocated[position++] = 0x01
    relocated[position++] = 0x03
    relocated[position++] = 0x00
    relocated[position++] = requireGlobalId.toByte()
    relocated[position++] = (requireGlobalId ushr 8).toByte()
    // Ret r0
    relocated[position++] = 0x5C
    relocated[position] = 0x00
    return relocated
}

private fun ByteArray.updateRelocatedHeader(
    headerOffset: Int,
    newOffset: Int,
    newSize: Int
) {
    val word0 = readUInt32(headerOffset)
    val word1 = readUInt32(headerOffset + 4)
    val word2 = readUInt32(headerOffset + 8)
    val word3 = readUInt32(headerOffset + 12)

    val paramCount = (word0 ushr 25) and 0x7F
    val functionName = (word1 ushr 15) and 0x1FFFF
    val infoOffset = word2 and 0x01FFFFFF
    val frameSize = word2 ushr 25

    writeUInt32(headerOffset, (newOffset and 0x01FFFFFF) or (paramCount shl 25))
    writeUInt32(headerOffset + 4, (newSize and 0x7FFF) or (functionName shl 15))
    writeUInt32(headerOffset + 8, infoOffset or (frameSize shl 25))
    // Keep the original environment size, cache limits and flags.
    writeUInt32(headerOffset + 12, word3)
}

/**
 * Reads the badge state through `userPreferences.methods`. The setter is
 * invoked directly by the patched `useCustomization()` effect; this function is
 * used by the hook to seed its local state on startup.
 */
private fun buildPatchedGetter(
    requireGlobalId: Int,
    valueGlobalId: Int,
    preferencesId: Int,
    methodsId: Int,
    getBadgeMethodId: Int,
    functionTypeId: Int
): ByteArray {
    val fallback = Label()

    return HermesBytecodeBuilder().apply {
        getGlobalObject(0)
        getById(1, 0, 1, requireGlobalId)
        typeOf(10, 1)
        loadConstString(0, functionTypeId)
        jStrictNotEqualLong(fallback, 10, 0)
        loadConstInt(2, USER_PREFERENCES_MODULE_ID)
        loadConstUndefined(0)
        call2(3, 1, 0, 2)

        getById(4, 3, 2, preferencesId)
        getById(5, 4, 3, methodsId)
        getById(6, 5, 4, getBadgeMethodId)
        loadConstUndefined(0)
        call2(11, 6, 5, 0)
        not(9, 11)
        not(11, 9)
        ret(11)

        // No usable preference helper: use the per-session global.
        mark(fallback)
        getGlobalObject(0)
        getById(1, 0, 4, valueGlobalId)
        not(9, 1)
        not(1, 9)
        ret(1)
    }.build()
}

/**
 * Body written after the original undefined check. It stores the boolean in a
 * per-session global and persists it through the user-preferences helper.
 */
private fun buildPatchedSyncEffect(
    requireGlobalId: Int,
    valueGlobalId: Int,
    preferencesId: Int,
    methodsId: Int,
    setBadgeMethodId: Int,
    functionTypeId: Int
): ByteArray {
    val done = Label()
    return HermesBytecodeBuilder().apply {
        // Session fallback: works even if the preference helper is unavailable.
        getGlobalObject(2)
        putById(2, 1, 0, valueGlobalId)

        // Persist through the user-preferences helper, which owns MMKV.
        getGlobalObject(2)
        getById(1, 2, 1, requireGlobalId)
        typeOf(10, 1)
        loadConstString(0, functionTypeId)
        jStrictNotEqualLong(done, 10, 0)
        loadConstInt(2, USER_PREFERENCES_MODULE_ID)
        loadConstUndefined(0)
        call2(3, 1, 0, 2)

        getById(4, 3, 2, preferencesId)
        getById(5, 4, 3, methodsId)
        getById(6, 5, 4, setBadgeMethodId)
        getGlobalObject(2)
        getById(7, 2, 5, valueGlobalId)
        call2(8, 6, 5, 7)

        mark(done)
        loadConstUndefined(0)
        ret(0)
    }.build()
}

private class Label {
    var position: Int = -1
}

/** Minimal Hermes 96 bytecode emitter for the functions above. */
private class HermesBytecodeBuilder {
    private val output = java.io.ByteArrayOutputStream()
    private val branchFixups = mutableListOf<Pair<Int, Label>>()
    private val longBranchFixups = mutableListOf<Pair<Int, Label>>()

    fun build(): ByteArray {
        val bytes = output.toByteArray()
        branchFixups.forEach { (addressOffset, label) ->
            if (label.position < 0) {
                throw PatchException("Unresolved Hermes branch label.")
            }
            val instructionOffset = addressOffset - 1
            val delta = label.position - instructionOffset
            require(delta in -128..127) { "Hermes branch out of range: $delta" }
            bytes[addressOffset] = delta.toByte()
        }
        longBranchFixups.forEach { (addressOffset, label) ->
            if (label.position < 0) {
                throw PatchException("Unresolved Hermes branch label.")
            }
            val instructionOffset = addressOffset - 1
            val delta = label.position - instructionOffset
            bytes[addressOffset] = delta.toByte()
            bytes[addressOffset + 1] = (delta ushr 8).toByte()
            bytes[addressOffset + 2] = (delta ushr 16).toByte()
            bytes[addressOffset + 3] = (delta ushr 24).toByte()
        }
        return bytes
    }

    fun mark(label: Label) {
        label.position = output.size()
    }

    fun getGlobalObject(register: Int) {
        opcode(0x30)
        byte(register)
    }

    fun loadConstInt(register: Int, value: Int) {
        opcode(0x6F)
        byte(register)
        int(value)
    }

    fun loadConstUndefined(register: Int) {
        opcode(0x76)
        byte(register)
    }

    fun loadConstString(register: Int, stringId: Int) {
        opcode(0x73)
        byte(register)
        short(stringId)
    }

    fun getById(dst: Int, obj: Int, cacheIndex: Int, stringId: Int) {
        opcode(0x37)
        byte(dst)
        byte(obj)
        byte(cacheIndex)
        short(stringId)
    }

    fun putById(obj: Int, value: Int, cacheIndex: Int, stringId: Int) {
        opcode(0x3B)
        byte(obj)
        byte(value)
        byte(cacheIndex)
        short(stringId)
    }

    fun typeOf(dst: Int, src: Int) {
        opcode(0x0D)
        byte(dst)
        byte(src)
    }

    fun not(dst: Int, src: Int) {
        opcode(0x0B)
        byte(dst)
        byte(src)
    }

    fun call2(result: Int, callee: Int, thisRegister: Int, argument: Int) {
        opcode(0x53)
        byte(result)
        byte(callee)
        byte(thisRegister)
        byte(argument)
    }

    fun call3(result: Int, callee: Int, thisRegister: Int, firstArgument: Int, secondArgument: Int) {
        opcode(0x54)
        byte(result)
        byte(callee)
        byte(thisRegister)
        byte(firstArgument)
        byte(secondArgument)
    }

    fun jStrictNotEqualLong(label: Label, left: Int, right: Int) {
        opcode(0xBF)
        val addressOffset = output.size()
        int(0)
        byte(left)
        byte(right)
        longBranchFixups.add(addressOffset to label)
    }

    fun ret(register: Int) {
        opcode(0x5C)
        byte(register)
    }

    private fun opcode(value: Int) = byte(value)

    private fun byte(value: Int) {
        require(value in 0..0xFF) { "Hermes byte operand out of range: $value" }
        output.write(value)
    }

    private fun short(value: Int) {
        require(value in 0..0xFFFF) { "Hermes short operand out of range: $value" }
        byte(value and 0xFF)
        byte((value ushr 8) and 0xFF)
    }

    private fun int(value: Int) {
        short(value and 0xFFFF)
        short(value ushr 16)
    }
}

private fun String.hexToByteArray(): ByteArray =
    chunked(2).map { it.toInt(16).toByte() }.toByteArray()
