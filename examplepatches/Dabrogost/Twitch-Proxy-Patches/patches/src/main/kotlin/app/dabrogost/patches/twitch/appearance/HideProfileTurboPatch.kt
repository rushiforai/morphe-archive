package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.findSingleClass
import app.dabrogost.patches.twitch.common.hasToStringLiteral
import app.dabrogost.patches.twitch.common.indexOfFirstInsn
import app.dabrogost.patches.twitch.player.enableRnOverlayHideFlag
import app.dabrogost.patches.twitch.player.rnPlayerOverlayBasePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val HERMES_MAGIC = 0x1f1903c103bc1fc6L
private const val HERMES_MODERN_HEADER_SIZE = 128
private const val OP_GET_BY_ID: Byte = 0x45
private const val OP_LOAD_CONST_UNDEFINED: Byte = 0x93.toByte()
private const val OP_LOAD_CONST_NULL: Byte = 0x94.toByte()
private const val OP_LOAD_CONST_TRUE: Byte = 0x95.toByte()

private val hideProfileTurboResourcesPatch = resourcePatch {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        patchRnHideProfileTurboBanner(get("assets/index.android.bundle", copy = true))
    }
}

@Suppress("unused")
val hideProfileTurboPatch = bytecodePatch(
    name = "Hide Try Ad-Free in Profile",
    description = "Hides the Try Ad-Free / Go Ad-Free Twitch Turbo banner from the Profile page.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(rnPlayerOverlayBasePatch, hideProfileTurboResourcesPatch)
    extendWith("extensions/twitch.mpe")

    execute {
        // 1. React Native Fabric belt-and-suspenders guard for channel-profile-turbo-button
        enableRnOverlayHideFlag("isHideRnProfileTurboEnabled")

        // 2. Native Android ProfileCardViewModel: force turboIngressState to Hidden
        val profileCardClass = findSingleClass("ProfileCardViewModel") { cls ->
            cls.hasToStringLiteral("ProfileCardViewModel(bannerImageUrl=") &&
                cls.hasToStringLiteral(", turboIngressState=")
        }
        val visibleStateClass = findSingleClass("TurboIngressState.Visible") { cls ->
            cls.hasToStringLiteral("Visible(ingressType=")
        }
        val turboStateBaseType = visibleStateClass.superclass
            ?: throw PatchException("Superclass missing on ${visibleStateClass.type}")
        val turboStateField = profileCardClass.fields.firstOrNull { it.type == turboStateBaseType }
            ?: throw PatchException(
                "turboIngressState field of type $turboStateBaseType not found on ${profileCardClass.type}",
            )

        val hiddenStateClass = findSingleClass("TurboIngressState.Hidden") { cls ->
            cls.type != visibleStateClass.type &&
                cls.fields.any { f ->
                    AccessFlags.STATIC.isSet(f.accessFlags) && f.type == cls.type
                } &&
                (cls.superclass == turboStateBaseType ||
                    cls.superclass?.let { sc -> classDefByOrNull(sc)?.superclass == turboStateBaseType } == true)
        }
        val hiddenSingleton = hiddenStateClass.fields.first {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == hiddenStateClass.type
        }

        val profileCardCtor = profileCardClass.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.implementation?.instructions?.any { ins ->
                    ins.opcode == Opcode.IPUT_OBJECT &&
                        ins.fieldRef()?.let {
                            it.definingClass == profileCardClass.type && it.name == turboStateField.name
                        } == true
                } == true
        } ?: throw PatchException(
            "ProfileCardViewModel <init> storing ${turboStateField.name} not found on ${profileCardClass.type}",
        )

        val putIdx = profileCardCtor.indexOfFirstInsn("iput ${turboStateField.name}") { ins ->
            ins.opcode == Opcode.IPUT_OBJECT &&
                ins.fieldRef()?.let {
                    it.definingClass == profileCardClass.type && it.name == turboStateField.name
                } == true
        }
        val reg = (profileCardCtor.instructions[putIdx] as TwoRegisterInstruction).registerA
        profileCardCtor.addInstructions(
            putIdx,
            "sget-object v$reg, ${hiddenStateClass.type}->${hiddenSingleton.name}:${hiddenStateClass.type}",
        )
    }
}

/**
 * Dynamically patches React Native's `OwnProfileActions` inside `assets/index.android.bundle` so
 * the "Try Ad-Free" (`channel-profile-turbo-button`) banner is never mounted, avoiding any Yoga
 * gap below Stream Manager / Analytics without spoofing `hasActiveTurbo` anywhere else:
 *
 * ```
 *   LoadConstUndefined rHasTurbo                     (2 bytes) <-- LoadConstTrue rHasTurbo
 *   JmpTrue            +9, rIsNull                   (3 bytes)
 *   GetById            rHasTurbo, rStatus, _, "hasActiveTurbo" (6 bytes) <-- LoadConstTrue rHasTurbo x3
 *   LoadConstNull      rResult                       (2 bytes)
 *   JmpTrue            +rel, rHasTurbo               (3 bytes) -> skips mounting channel-profile-turbo-button
 *   ...
 *   GetById            _, _, _, "IconTurbo"
 * ```
 */
private fun patchRnHideProfileTurboBanner(bundle: File) {
    if (!bundle.isFile) {
        throw PatchException("Could not find Twitch's React Native bundle")
    }
    val data = bundle.readBytes()
    if (data.size < HERMES_MODERN_HEADER_SIZE + 20) {
        throw PatchException("React Native bundle is unexpectedly small (${data.size} bytes)")
    }

    val bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    val magic = bb.getLong(0)
    if (magic != HERMES_MAGIC) {
        throw PatchException("Unsupported React Native bundle magic: 0x${magic.toString(16)}")
    }
    val version = bb.getInt(8)
    if (version < 97) {
        throw PatchException("Expected modern Hermes bytecode (v97+), found v$version")
    }

    val fnCount = bb.getInt(32 + 2 * 4)
    val strKindCount = bb.getInt(32 + 3 * 4)
    val idCount = bb.getInt(32 + 4 * 4)
    val strCount = bb.getInt(32 + 5 * 4)
    val overflowStrCount = bb.getInt(32 + 6 * 4)

    fun align4(v: Int): Int = (v + 3) and 3.inv()

    var pos = align4(HERMES_MODERN_HEADER_SIZE)
    pos = align4(pos + fnCount * 12)
    pos = align4(pos + strKindCount * 4)
    pos = align4(pos + idCount * 4)
    val smallStrOff = pos
    pos = align4(pos + strCount * 4)
    val overflowStrOff = pos
    pos = align4(pos + overflowStrCount * 8)
    val strStorageOff = pos

    if (strStorageOff <= 0 || strStorageOff >= data.size - 20) {
        throw PatchException("Failed parsing Hermes string table layout (strStorageOff=$strStorageOff)")
    }

    var hasProfileTurboTestId = false
    var hasActiveTurboId = -1
    var iconTurboId = -1

    for (sid in 0 until strCount) {
        val entry = bb.getInt(smallStrOff + sid * 4)
        if ((entry and 1) != 0) continue // Skip UTF-16 entries
        var off = (entry ushr 1) and 0x7FFFFF
        var len = (entry ushr 24) and 0xFF
        if (len == 0xFF) {
            val ovfIdx = off
            off = bb.getInt(overflowStrOff + ovfIdx * 8)
            len = bb.getInt(overflowStrOff + ovfIdx * 8 + 4)
        }
        if (len != 9 && len != 14 && len != 28) continue
        val absOff = strStorageOff + off
        if (absOff < 0 || absOff + len > data.size - 20) continue
        when (String(data, absOff, len, Charsets.US_ASCII)) {
            "channel-profile-turbo-button" -> hasProfileTurboTestId = true
            "hasActiveTurbo" -> hasActiveTurboId = sid
            "IconTurbo" -> iconTurboId = sid
        }
        if (hasProfileTurboTestId && hasActiveTurboId >= 0 && iconTurboId >= 0) break
    }

    // Older Twitch versions rendered Profile natively without RN OwnProfileActions.
    if (!hasProfileTurboTestId) {
        return
    }

    if (hasActiveTurboId < 0 || iconTurboId < 0) {
        throw PatchException(
            "Could not resolve Hermes OwnProfileActions string IDs " +
                "(hasActiveTurbo=$hasActiveTurboId, IconTurbo=$iconTurboId)",
        )
    }
    if (hasActiveTurboId > 0xFFFF || iconTurboId > 0xFFFF) {
        throw PatchException(
            "Hermes OwnProfileActions string IDs exceed 16-bit GetById range " +
                "(hasActiveTurbo=$hasActiveTurboId, IconTurbo=$iconTurboId)",
        )
    }

    val hatLo = (hasActiveTurboId and 0xFF).toByte()
    val hatHi = ((hasActiveTurboId ushr 8) and 0xFF).toByte()
    val icoLo = (iconTurboId and 0xFF).toByte()
    val icoHi = ((iconTurboId ushr 8) and 0xFF).toByte()

    val hits = mutableListOf<Pair<Int, Byte>>()
    val scanLimit = data.size - 20 - 80
    var i = strStorageOff + 5
    while (i <= scanLimit) {
        if (data[i] == OP_GET_BY_ID &&
            data[i + 4] == hatLo && data[i + 5] == hatHi &&
            data[i - 5] == OP_LOAD_CONST_UNDEFINED &&
            data[i - 4] == data[i + 1] &&
            data[i - 2] == 9.toByte() &&
            data[i + 6] == OP_LOAD_CONST_NULL
        ) {
            var foundIconTurbo = false
            var k = i + 8
            val windowEnd = i + 74
            while (k <= windowEnd) {
                if (data[k] == OP_GET_BY_ID && data[k + 4] == icoLo && data[k + 5] == icoHi) {
                    foundIconTurbo = true
                    break
                }
                k++
            }
            if (foundIconTurbo) {
                hits += i to data[i + 1]
                i += 12
                continue
            }
        }
        i++
    }

    if (hits.size != 1) {
        throw PatchException(
            "Expected exactly 1 OwnProfileActions hasActiveTurbo bytecode match in assets/index.android.bundle, found ${hits.size}",
        )
    }

    val (getByIdOff, regHasTurbo) = hits[0]
    // Replace LoadConstUndefined rHasTurbo (2 bytes) -> LoadConstTrue rHasTurbo
    data[getByIdOff - 5] = OP_LOAD_CONST_TRUE
    // Replace GetById rHasTurbo, rStatus, _, "hasActiveTurbo" (6 bytes) -> LoadConstTrue rHasTurbo x3
    data[getByIdOff] = OP_LOAD_CONST_TRUE
    data[getByIdOff + 1] = regHasTurbo
    data[getByIdOff + 2] = OP_LOAD_CONST_TRUE
    data[getByIdOff + 3] = regHasTurbo
    data[getByIdOff + 4] = OP_LOAD_CONST_TRUE
    data[getByIdOff + 5] = regHasTurbo

    val hashOffset = data.size - 20
    MessageDigest.getInstance("SHA-1").digest(data.copyOfRange(0, hashOffset))
        .copyInto(data, hashOffset)
    bundle.writeBytes(data)
}
