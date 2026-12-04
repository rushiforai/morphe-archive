package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/** SHA-1 of the 1.247.3 Hermes bundle without its 20-byte footer. */
private const val ORIGINAL_BUNDLE_SHA1 = "762558786869a28f3bcb885c283f312a4cb9067e"

/** Module that creates and exports the user-preferences helpers and MMKV. */
private const val USER_PREFERENCES_MODULE_ID = 1442

/**
 * `LoadConstString r1, "locket_gold"` in the module that exports
 * `doesUserHaveGoldBadge()`. Relocating that factory lets it force the
 * user-preferences module to load before any badge getter can run.
 */
private val USER_MODULE_FACTORY_MARKER = "7301f5a82a020401".hexToByteArray()

/**
 * `LoadConstString r3, "dismissedProfileQrCodeDiscoveryTooltip"` in the
 * user-preferences factory. The load is only used to locate the factory; the
 * QR-tooltip key itself is left untouched.
 */
private val USER_PREFERENCES_FACTORY_MARKER = byteArrayOf(0x73, 0x03, 0x16, 0x0E)

/**
 * Global property that receives the real MMKV instance owned by the
 * user-preferences factory. The exported `userPreferencesMMKV` getter returns
 * a copy whose Nitro method binding is gone, while this object is the same one
 * the preference helpers call.
 */
private const val GLOBAL_MMKV_KEY = "locket_gold_badge"

/**
 * Per-session copy of the toggle value so the UI keeps working even if the
 * MMKV instance is unavailable. `locket_gold` does not collide with any
 * existing global (writing to `gold_badge_enabled` on the Hermes global object
 * segfaults the VM).
 */
private const val GLOBAL_VALUE_KEY = "locket_gold"

/** Original 16-byte body of `doesUserHaveGoldBadge()`. */
private val ORIGINAL_GETTER = "2900002e0100046c00010f0000015c00".hexToByteArray()

/** The server-sync effect closure in `useCustomization()`. */
private val ORIGINAL_SYNC_EFFECT =
    ("2904002e0104037600bc6001002901012e02010837030201aab62e05040077020e0605027602900906" +
        "37020502bb6453060300022e050403bc2b06052e03010e030240020678a5400205cba42e05040440" +
        "0205c4842e040401400204e6b153020300022e0101115c015c00").hexToByteArray()

/** Highest register used by the relocated getter is r6. */
private const val GETTER_FRAME_SIZE = 12

/** Highest read-cache slot used by the relocated getter. */
private const val GETTER_HIGHEST_READ_CACHE_INDEX = 2

/**
 * Persists the "Locket Gold badge" toggle in Locket's own MMKV store:
 *
 * - The user module factory is relocated so it loads the user-preferences
 *   module when the app initializes. That module's factory is relocated too
 *   and publishes its real MMKV instance through a global.
 * - `doesUserHaveGoldBadge()` is relocated before the Hermes footer. It reads
 *   the stored boolean straight from that MMKV instance.
 * - The `useCustomization()` effect writes the boolean through the same MMKV
 *   instance and keeps a per-session global copy for the UI.
 *
 * The profile-QR discovery preference is left alone. It used to be repurposed
 * for the badge state, but its setter is called without arguments when the QR
 * tooltip is dismissed; the rewritten setter then passed `undefined` to the
 * native MMKV `set`, which crashed the app when opening the profile QR code.
 */
@Suppress("unused")
val locketGoldBadgePatch = resourcePatch(
    name = "Keep Gold badge toggle state local",
    description = "Stores the Gold badge toggle locally so it works without a subscription.",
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
        val mmkvGlobalId = bytecode.hermesStringId(GLOBAL_MMKV_KEY)
        val valueGlobalId = bytecode.hermesStringId(GLOBAL_VALUE_KEY)
        val getBooleanId = bytecode.hermesStringId("getBoolean")
        val setMethodId = bytecode.hermesStringId("set")
        val objectTypeId = bytecode.hermesStringId("object")
        val functionTypeId = bytecode.hermesStringId("function")

        val getterOffset = bytecode.uniqueOffset(ORIGINAL_GETTER, "doesUserHaveGoldBadge()")
        val getterHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            getterOffset,
            ORIGINAL_GETTER.size
        )

        val effectOffset = bytecode.uniqueOffset(
            ORIGINAL_SYNC_EFFECT,
            "Locket Gold badge state sync effect"
        )
        val effectHeaderOffset = bytecode.findHermesFunctionHeaderOffset(
            effectOffset,
            ORIGINAL_SYNC_EFFECT.size
        )

        // Force the user-preferences module to load when the badge module is
        // initialized, so the MMKV instance is available to the getter.
        val userFactoryMarkerOffset = bytecode.uniqueOffset(
            USER_MODULE_FACTORY_MARKER,
            "the user module factory marker"
        )
        val userFactoryHeaderOffset =
            bytecode.findHermesFunctionContainingOffset(userFactoryMarkerOffset)
        val userFactoryOffset = bytecode.readUInt32(userFactoryHeaderOffset) and 0x01FFFFFF
        val userFactorySize = bytecode.readUInt32(userFactoryHeaderOffset + 4) and 0x7FFF
        val relocatedUserFactory = buildRelocatedUserFactory(
            bytecode = bytecode,
            factoryOffset = userFactoryOffset,
            factorySize = userFactorySize
        )

        // Publish the user-preferences factory's real MMKV instance through a
        // global. The factory still owns the object; nothing is copied.
        val preferencesFactoryMarkerOffset = bytecode.uniqueOffset(
            USER_PREFERENCES_FACTORY_MARKER,
            "the user-preferences factory key load"
        )
        val preferencesFactoryHeaderOffset =
            bytecode.findHermesFunctionContainingOffset(preferencesFactoryMarkerOffset)
        val preferencesFactoryOffset =
            bytecode.readUInt32(preferencesFactoryHeaderOffset) and 0x01FFFFFF
        val preferencesFactorySize =
            bytecode.readUInt32(preferencesFactoryHeaderOffset + 4) and 0x7FFF
        val relocatedPreferencesFactory = buildRelocatedPreferencesFactory(
            bytecode = bytecode,
            factoryOffset = preferencesFactoryOffset,
            factorySize = preferencesFactorySize,
            mmkvGlobalId = mmkvGlobalId
        )

        val patchedGetter = buildPatchedGetter(
            mmkvGlobalId = mmkvGlobalId,
            valueGlobalId = valueGlobalId,
            keyId = keyId,
            getBooleanId = getBooleanId,
            objectTypeId = objectTypeId,
            functionTypeId = functionTypeId
        )
        val patchedEffect = buildPatchedSyncEffect(
            mmkvGlobalId = mmkvGlobalId,
            valueGlobalId = valueGlobalId,
            keyId = keyId,
            setMethodId = setMethodId,
            objectTypeId = objectTypeId,
            functionTypeId = functionTypeId
        )

        val footerOffset = bytecode.size - HERMES_SHA1_SIZE
        val patched = bytecode.copyOf(
            bytecode.size +
                patchedGetter.size +
                relocatedUserFactory.size +
                relocatedPreferencesFactory.size
        )

        // Move the original SHA-1 footer to the new end of the file and use the
        // space it occupied for the relocated functions.
        bytecode.copyInto(patched, 0, 0, footerOffset)
        bytecode.copyInto(patched, patched.size - HERMES_SHA1_SIZE, footerOffset)
        patchedGetter.copyInto(patched, footerOffset)
        val relocatedUserFactoryOffset = footerOffset + patchedGetter.size
        relocatedUserFactory.copyInto(patched, relocatedUserFactoryOffset)
        val relocatedPreferencesFactoryOffset =
            relocatedUserFactoryOffset + relocatedUserFactory.size
        relocatedPreferencesFactory.copyInto(patched, relocatedPreferencesFactoryOffset)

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
            headerOffset = userFactoryHeaderOffset,
            newOffset = relocatedUserFactoryOffset,
            newSize = relocatedUserFactory.size
        )
        patched.updateRelocatedHeader(
            headerOffset = preferencesFactoryHeaderOffset,
            newOffset = relocatedPreferencesFactoryOffset,
            newSize = relocatedPreferencesFactory.size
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
 * Copies the user module factory without its final `Ret` and appends a
 * `require(1442)` call. Loading the user-preferences module there publishes
 * its MMKV instance before the relocated badge getter can be called.
 */
private fun buildRelocatedUserFactory(
    bytecode: ByteArray,
    factoryOffset: Int,
    factorySize: Int
): ByteArray {
    val bodySize = factorySize - 2
    if (bodySize < 0 ||
        !bytecode.copyOfRange(factoryOffset + bodySize, factoryOffset + factorySize)
            .contentEquals(byteArrayOf(0x5C, 0x00))
    ) {
        throw PatchException("The user module factory does not end with Ret.")
    }

    val appended = HermesBytecodeBuilder().apply {
        loadParam(3, 2)
        loadConstInt(2, USER_PREFERENCES_MODULE_ID)
        loadConstUndefined(0)
        call2(1, 3, 0, 2)
        ret(0)
    }.build()

    val relocated = ByteArray(bodySize + appended.size)
    bytecode.copyInto(relocated, 0, factoryOffset, factoryOffset + bodySize)
    appended.copyInto(relocated, bodySize)
    return relocated
}

/**
 * Copies the user-preferences factory without its final `Ret` and appends a
 * store of its environment slot 0, the real MMKV instance, into a global.
 */
private fun buildRelocatedPreferencesFactory(
    bytecode: ByteArray,
    factoryOffset: Int,
    factorySize: Int,
    mmkvGlobalId: Int
): ByteArray {
    val bodySize = factorySize - 2
    if (bodySize < 0 ||
        !bytecode.copyOfRange(factoryOffset + bodySize, factoryOffset + factorySize)
            .contentEquals(byteArrayOf(0x5C, 0x00))
    ) {
        throw PatchException("The user-preferences factory does not end with Ret.")
    }

    val appended = HermesBytecodeBuilder().apply {
        // The factory created its environment in r2 and keeps it there until
        // the final Ret, so slot 0 is still the MMKV instance here.
        loadFromEnvironment(1, 2, 0)
        getGlobalObject(2)
        putById(2, 1, 0, mmkvGlobalId)
        ret(0)
    }.build()

    val relocated = ByteArray(bodySize + appended.size)
    bytecode.copyInto(relocated, 0, factoryOffset, factoryOffset + bodySize)
    appended.copyInto(relocated, bodySize)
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
 * Reads the badge state from the MMKV instance published by the
 * user-preferences factory. Falls back to the per-session global if the module
 * was not initialized.
 */
private fun buildPatchedGetter(
    mmkvGlobalId: Int,
    valueGlobalId: Int,
    keyId: Int,
    getBooleanId: Int,
    objectTypeId: Int,
    functionTypeId: Int
): ByteArray {
    val fallback = Label()

    return HermesBytecodeBuilder().apply {
        getGlobalObject(0)
        getById(1, 0, 0, mmkvGlobalId)
        typeOf(2, 1)
        loadConstString(0, objectTypeId)
        jStrictNotEqualLong(fallback, 2, 0)
        getById(2, 1, 1, getBooleanId)
        typeOf(3, 2)
        loadConstString(0, functionTypeId)
        jStrictNotEqualLong(fallback, 3, 0)
        loadConstString(3, keyId)
        call2(4, 2, 1, 3)
        not(5, 4)
        not(6, 5)
        ret(6)

        mark(fallback)
        getGlobalObject(0)
        getById(1, 0, 2, valueGlobalId)
        not(2, 1)
        not(3, 2)
        ret(3)
    }.build()
}

/**
 * Body written after the original undefined check. It stores the boolean in a
 * per-session global and persists it through the user-preferences MMKV.
 */
private fun buildPatchedSyncEffect(
    mmkvGlobalId: Int,
    valueGlobalId: Int,
    keyId: Int,
    setMethodId: Int,
    objectTypeId: Int,
    functionTypeId: Int
): ByteArray {
    val done = Label()
    return HermesBytecodeBuilder().apply {
        // Session fallback: works even if the MMKV instance is unavailable.
        getGlobalObject(2)
        putById(2, 1, 0, valueGlobalId)

        // Persist through the instance owned by the user-preferences module.
        getById(3, 2, 1, mmkvGlobalId)
        typeOf(10, 3)
        loadConstString(0, objectTypeId)
        jStrictNotEqualLong(done, 10, 0)
        getById(4, 3, 2, setMethodId)
        typeOf(10, 4)
        loadConstString(0, functionTypeId)
        jStrictNotEqualLong(done, 10, 0)
        loadConstString(5, keyId)
        call3(6, 4, 3, 5, 1)

        mark(done)
        loadConstUndefined(0)
        ret(0)
    }.build()
}

internal class Label {
    var position: Int = -1
}

/** Minimal Hermes 96 bytecode emitter for the relocated Locket functions. */
internal class HermesBytecodeBuilder {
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

    fun loadFromEnvironment(register: Int, environment: Int, slot: Int) {
        opcode(0x2E)
        byte(register)
        byte(environment)
        byte(slot)
    }

    fun loadParam(register: Int, index: Int) {
        opcode(0x6C)
        byte(register)
        byte(index)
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

    fun jmpTrue(label: Label, register: Int) {
        opcode(0x90)
        val addressOffset = output.size()
        byte(0)
        byte(register)
        branchFixups.add(addressOffset to label)
    }

    fun loadConstFalse(register: Int) {
        opcode(0x79)
        byte(register)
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
