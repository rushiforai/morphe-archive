/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.videooverlays

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val OVERLAY_CONTROLS = "Lapp/morphe/extension/pinedrama/feed/FeedOverlayControls;"
internal const val LOCATION_BADGES = "Lapp/morphe/extension/pinedrama/feedfilter/LocationBadgeFilter;"

/** The cell slot that draws the Full screen pill on a landscape video. Named on every build. */
internal const val FULLSCREEN_COMPONENT = "Lcom/ss/android/ugc/aweme/feed/landscape/LandscapeEntranceAssem;"
internal const val CELL_SLOT = "Lcom/ss/android/ugc/feed/platform/cell/BaseCellSlotComponent;"

/** The gate key behind the Report button PineDrama shows above the creator's picture in some regions. */
internal const val FEED_REPORT_GATE_KEY = "id_hide_report_entrance"

internal const val OVERLAY_AWEME = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val ANCHOR = "Lcom/ss/android/ugc/aweme/feed/model/AnchorCommonStruct;"
/** The slot that draws a video's badges above its description, places among them. */
internal const val MULTI_TAG = "Lcom/ss/android/ugc/aweme/fcpanchor/access/VideoFeedMultiTagAssem;"

/**
 * Whether the feed shows its regional Report button. `ReportViewAssem` and the right area's
 * `onViewCreated` build the button only when this answers true, which only happens where the
 * server turns it on and `id_hide_report_entrance` doesn't hide it. Its class is renamed on every
 * build (`LX/0Fu7` on 48.3.3), so it's found as the one static `()Z` that reads the gate key. The
 * other method naming that key registers it and returns nothing.
 */
internal fun isFeedReportButtonGate(method: Method): Boolean =
    AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
        method.parameterTypes.isEmpty() &&
        method.implementation?.instructions?.any {
            it.getReference<StringReference>()?.string == FEED_REPORT_GATE_KEY
        } == true

/** Asks the switch in front of the gate. False is the state every region without the button runs in. */
internal fun MutableMethod.hideReportButton() = guardAtEntry(
    "Hide video overlays",
    "invoke-static {}, $OVERLAY_CONTROLS->shouldHideReportButton()Z",
    """
        const/4 v0, 0x0
        return v0
    """,
)

/**
 * The renderer's list of a video's badges. PineDrama 48.3.3 builds it in a lambda (`LX/0XOt`)
 * that copies `getAnchors()` into a new list for VideoFeedMultiTagAssem; TikTok's later static
 * `(Aweme, Z, ?, ?)List` factory is taken too, the shape Hushfeed holds for TikTok 46.9 and up.
 */
internal fun isLocationBadgeListFactory(method: Method): Boolean {
    val params = method.parameterTypes.map(CharSequence::toString)
    val lambda = method.name == "invoke" && params.isEmpty() && method.returnType == "Ljava/lang/Object;" &&
        !AccessFlags.STATIC.isSet(method.accessFlags)
    val factory = params.size == 4 && params[0] == OVERLAY_AWEME && params[1] == "Z" &&
        params.drop(2).all { it.startsWith("L") } && method.returnType == "Ljava/util/List;" &&
        AccessFlags.STATIC.isSet(method.accessFlags)
    if (!lambda && !factory) return false
    val instructions = method.implementation?.instructions ?: return false
    var anchors = 0
    var component = false
    var viewOwner = false
    var copy = false
    for (instruction in instructions) {
        instruction.getReference<MethodReference>()?.let { call ->
            if (call.definingClass == OVERLAY_AWEME && call.name == "getAnchors" &&
                call.parameterTypes.isEmpty() && call.returnType == "Ljava/util/List;") anchors++
            if (call.definingClass == ANCHOR && call.name == "getComponentKey" &&
                call.parameterTypes.isEmpty() && call.returnType == "Ljava/lang/String;") component = true
            if (call.definingClass == "Ljava/util/ArrayList;" && call.name == "<init>" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Collection;")) copy = true
        }
        if (instruction.getReference<FieldReference>()?.definingClass == MULTI_TAG) viewOwner = true
    }
    return anchors == 1 && component && viewOwner && copy
}

/** Where the badge list's anchors land: the instruction right after the move-result of getAnchors(). */
internal fun locationBadgeHookIndex(method: Method): Int {
    val instructions = method.implementation!!.instructions.toList()
    val getter = instructions.indexOfFirst {
        it.getReference<MethodReference>()?.let { call -> call.definingClass == OVERLAY_AWEME && call.name == "getAnchors" } == true
    }
    val result = instructions.getOrNull(getter + 1)
    if (getter < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT || result !is OneRegisterInstruction)
        throw PatchException("Hide video overlays: location badge list result changed")
    // The hook goes in front of the instruction after the result, so nothing may branch onto it:
    // a jump there would skip the filter.
    val at = getter + 2
    if (at >= instructions.size) throw PatchException("Hide video overlays: the badge list ends at its getter")
    var address = 0
    val addresses = instructions.map { instruction -> address.also { address += instruction.codeUnits } }
    val landsThere = instructions.indices.any { i ->
        val branch = instructions[i]
        branch is OffsetInstruction && addresses[i] + branch.codeOffset == addresses[at]
    }
    if (landsThere) throw PatchException("Hide video overlays: something branches onto the badge list's hook point")
    return at
}

/** Resolves the badge list hook before returning the write, so a changed list changes nothing. */
internal fun MutableMethod.resolveLocationBadgeList(): () -> Unit {
    if (!isLocationBadgeListFactory(this))
        throw PatchException("Hide video overlays: location badge renderer contract changed")
    val at = locationBadgeHookIndex(this)
    val register = (implementation!!.instructions.elementAt(at - 1) as OneRegisterInstruction).registerA
    return {
        // Only the renderer's read changes, never the getter or the list the video model keeps.
        addInstructions(
            at,
            """
                invoke-static/range { v$register .. v$register }, $LOCATION_BADGES->visibleAnchors(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}

internal fun isFullscreenBind(method: Method): Boolean =
    method.definingClass == FULLSCREEN_COMPONENT && method.name == "onViewCreated" &&
        method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
        method.returnType == "V" && !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.implementation != null

/** Checks the Full screen pill's slot before returning the write, which hands its view over first thing. */
internal fun resolveFullscreen(fullscreen: MutableMethod, classOf: (String) -> ClassDef?): () -> Unit {
    if (!isFullscreenBind(fullscreen) || fullscreen.implementation!!.registerCount < 2 ||
        classOf(FULLSCREEN_COMPONENT)?.superclass != CELL_SLOT)
        throw PatchException("Hide video overlays: incompatible Full screen entry")
    return {
        fullscreen.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $OVERLAY_CONTROLS->bindFullscreen(Landroid/view/View;)V",
        )
    }
}
