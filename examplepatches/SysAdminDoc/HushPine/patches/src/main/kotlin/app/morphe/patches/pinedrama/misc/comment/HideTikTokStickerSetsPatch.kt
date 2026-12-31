/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.misc.comment

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val STICKER_SETS_EXTENSION = "Lapp/morphe/extension/pinedrama/comment/StickerSets;"
internal const val STICKER_PANEL_VIEW_MODEL = "Lcom/ss/android/ugc/aweme/viewmodel/StickerPanelAssemViewModel;"
internal const val STICKER_SET_INFO = "Lcom/ss/android/ugc/aweme/im/sticker/api/model/StickerSetInfo;"

private val ITERABLES = setOf("Ljava/lang/Iterable;", "Ljava/util/Collection;", "Ljava/util/List;")

/** The view model's curated sets section: a (List, boolean) method returning the section's cells (MQ0 on PineDrama 48.3.4). */
internal fun MethodReference.isCuratedSectionCall(): Boolean =
    definingClass == STICKER_PANEL_VIEW_MODEL &&
        returnType == "Ljava/util/List;" &&
        parameterTypes.map { it.toString() } == listOf("Ljava/util/List;", "Z")

/** The curated check, a static (StickerSetInfo) -> boolean that compares setKind with CURATED (X.0U7A.LJII on PineDrama 48.3.4). */
internal fun MethodReference.isCuratedCheck(): Boolean =
    returnType == "Z" && parameterTypes.map { it.toString() } == listOf(STICKER_SET_INFO)

/**
 * The sticker panel's sets collector: the flow collector that gets the account's sticker sets as
 * one list and splits it with the curated check. Curated sets go to the curated sets section, the
 * rest become the sticker sets section's cells, and TikTok's own sets can land in either half.
 * It's an R8-merged lambda's emit (Y.AgS128S0100000_4.emit$64 on PineDrama 48.3.4), so it's found
 * by what it calls, never by its name.
 */
internal fun Method.isPanelSetsCollector(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags)) return false
    val calls = implementation?.instructions?.mapNotNull { it.getReference<MethodReference>() } ?: return false
    return calls.any { it.isCuratedSectionCall() } && calls.any { it.isCuratedCheck() }
}

internal object StickerPanelSetsCollectorFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = STICKER_PANEL_VIEW_MODEL,
            parameters = listOf("Ljava/util/List;", "Z"),
            returnType = "Ljava/util/List;",
        ),
    ),
    custom = { method, _ -> method.isPanelSetsCollector() },
)

/** Where the split loop asks the whole list for its iterator: the last iterator call before the first curated check. */
internal fun Method.panelSetsIteratorIndex(): Int? {
    val instructions = implementation?.instructions?.toList() ?: return null
    val check = instructions.indexOfFirst { it.getReference<MethodReference>()?.isCuratedCheck() == true }
    if (check < 0) return null
    return (check - 1 downTo 0).firstOrNull { index ->
        val instruction = instructions[index]
        val reference = instruction.getReference<MethodReference>()
        (instruction.opcode == Opcode.INVOKE_INTERFACE || instruction.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
            reference?.name == "iterator" && reference.definingClass in ITERABLES && reference.parameterTypes.isEmpty()
    }
}

/** The register an invoke hands as its first argument. */
private fun Instruction.stickerListRegister(): Int = when (this) {
    is RegisterRangeInstruction -> startRegister
    is FiveRegisterInstruction -> registerC
    else -> throw PatchException("Hide TikTok's sticker sets: $opcode names no registers")
}

/**
 * Hands the account's sets to the extension right before the split loop asks them for their
 * iterator, and puts its answer back in the same register, so both sections are built only from
 * the sets it keeps. Nothing jumps to that call (the list's null fallback joins four instructions
 * earlier on 48.3.4), and the method checks that before inserting.
 */
internal fun MutableMethod.filterPanelSets() {
    val index = panelSetsIteratorIndex()
        ?: throw PatchException("Hide TikTok's sticker sets: the sets collector no longer walks its list before the curated check")
    if (implementation!!.instructions.any { it is BuilderOffsetInstruction && it.target.location.index == index }) {
        throw PatchException("Hide TikTok's sticker sets: something in the sets collector jumps to its split loop's iterator")
    }
    val sets = getInstruction(index).stickerListRegister()
    if (sets > 255) {
        throw PatchException("Hide TikTok's sticker sets: the sets list is in v$sets, past move-result-object's reach")
    }
    addInstructions(
        index,
        """
            invoke-static/range { v$sets .. v$sets }, $STICKER_SETS_EXTENSION->panelSets(Ljava/util/List;)Ljava/util/List;
            move-result-object v$sets
        """,
    )
}

/**
 * PineDrama carries TikTok's sticker panel for comments and chats, sets collector and all, so the
 * sets TikTok's own sticker accounts made reach it the same way. Ported from Hushfeed (#640 there).
 */
@Suppress("unused")
val hideTikTokStickerSetsPatch = bytecodePatch(
    name = "Hide TikTok's sticker sets",
    description = "Hides TikTok's own sticker sets in the sticker panel in comments and chats, " +
        "the ones it adds for you and any from its sticker store. Sets you made stay. " +
        "Starts off. Turn it on in HushPine settings > Comments.",
    default = true,
) {
    category("Comments")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        StickerPanelSetsCollectorFingerprint.method.filterPanelSets()
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableHideTikTokStickerSets()V",
        )
    }
}
