/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-12-01.
 */

package app.morphe.patches.youtube.video.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.mapping.ResourceType.STRING
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.patches.youtube.video.information.VideoQualityChangedFingerprint
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/**
 * The sizes the hardware video decoder supports. The stream selection drops the streams outside of them.
 */
internal object DeviceDimensionsModelToStringFingerprint : Fingerprint(
    returnType = "L",
    filters = listOf(
        string("minh."),
        string(";maxh.")
    )
)

internal object DeviceDimensionsModelConstructorFingerprint : Fingerprint(
    classFingerprint = DeviceDimensionsModelToStringFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "I", // Min height.
        "I", // Max height.
        "I", // Min width.
        "I"  // Max width.
    )
)

internal object PlaybackSpeedChangedFromRecyclerViewFingerprint : Fingerprint(
    classFingerprint = QualityChangedFromRecyclerViewFingerprint,
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET,
        Opcode.INVOKE_VIRTUAL
    ),
    custom = { method, _ ->
        method.indexOfFirstInstruction {
            opcode == Opcode.IGET &&
                    getReference<FieldReference>()?.type == "F"
        } >= 0
    }
)

internal object ModernPlaybackSpeedChangedFromRecyclerViewFingerprint : Fingerprint(
    classFingerprint = VideoQualityChangedFingerprint,
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT_OBJECT,
        Opcode.IGET,
        Opcode.INVOKE_VIRTUAL,
    ),
    custom = { method, _ ->
        method.indexOfFirstInstruction {
            opcode == Opcode.IGET &&
                    getReference<FieldReference>()?.type == "F"
        } >= 0
    }
)

// Fingerprint for the METHOD that returns PlayerConfigModel
private const val PCM_GETTER_FIELD_TYPE = "Lcom/google/android/libraries/youtube/innertube/model/media/PlayerConfigModel;"
internal object PcmGetterMethodFingerprint : Fingerprint(
    returnType = PCM_GETTER_FIELD_TYPE,
    parameters = listOf(),
    filters = OpcodesFilter.opcodesToFilters(Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
    custom = custom@{ method, _ ->
        val instructions = method.instructionsOrNull
        if (instructions == null || instructions.count() != 2) return@custom false

        ((method.instructionsOrNull?.firstOrNull() as? ReferenceInstruction)?.reference
                as? FieldReference)?.type == PCM_GETTER_FIELD_TYPE
    }
)

internal object LoadVideoParamsFingerprint : Fingerprint(
    classFingerprint = LoadVideoParamsParentFingerprint,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("L"),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.INVOKE_INTERFACE,
        Opcode.MOVE_RESULT,
        Opcode.IPUT,
        Opcode.INVOKE_INTERFACE,
    )
)

internal object LoadVideoParamsParentFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("J"),
    strings = listOf("LoadVideoParams.playerListener = null")
)

internal object QualityChangedFromRecyclerViewFingerprint : Fingerprint(
    returnType = "L",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == "Lcom/google/android/libraries/youtube/innertube/model/media/VideoQuality;"
        } == true &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.CONST_4 &&
                            (insn as? NarrowLiteralInstruction)?.narrowLiteral == 2
                } == true
    }
)

internal object NewFlyoutMenuFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(45712556)
    )
)

/**
 * The quality menu of a player. Regular videos, Shorts and the other players each have one.
 * It shows the quick menu, or the list of the qualities if its parameter is true,
 * and announces that the qualities are unavailable if it has none.
 */
internal object QualityMenuFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Z"),
    returnType = "V",
    filters = listOf(
        fieldAccess( // If the menu has qualities to select.
            opcode = Opcode.IGET_BOOLEAN,
            definingClass = "this",
            type = "Z"
        ),
        resourceLiteral(STRING, "video_quality_unavailable_announcement")
    )
)

/**
 * The quality menu of a player, created with the activity that shows it.
 */
internal object QualityMenuConstructorFingerprint : Fingerprint(
    classFingerprint = QualityMenuFingerprint,
    name = "<init>",
    filters = listOf(
        methodCall(smali = "Ljava/lang/Object;-><init>()V")
    )
)

/**
 * Creates the view of the list of the qualities, from the view of its style.
 */
internal object QualityListMenuViewFingerprint : Fingerprint(
    classFingerprint = VideoQualityItemOnClickParentFingerprint,
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            returnType = "Landroid/view/View;",
            parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")
        )
    )
)

/**
 * Sets the style of the list of the qualities, which comes from the server, and creates the view of that style:
 * with the current quality above the qualities, or without it.
 * The list is a field of the quality menu, so the style field is checked to be a field of the list.
 */
internal object QualityListStyleFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("[L", "I", "Z"),
    filters = listOf(
        string("menu_item_video_quality"),
        fieldAccess( // Style of the list.
            opcode = Opcode.IPUT,
            type = "I"
        ),
        opcode(Opcode.IF_NE, location = MatchAfterImmediately()),
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterImmediately()),
        opcode(Opcode.NEW_INSTANCE, location = MatchAfterWithin(4))
    )
)

internal object ShortsQualityChangeObserverPrimaryFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(45387052)
    )
)

internal object ShortsQualityChangeObserverSecondaryFeatureFlagFingerprint : Fingerprint(
    filters = listOf(
        literal(45399743)
    )
)

/**
 * Sizes the window of the older sheets of the app, such as the list of the qualities, when they are shown.
 * The window is as wide as the screen on phones, and narrower by a multiple of the action bar size on tablets.
 */
internal object OldSheetWindowLayoutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(0x010102eb), // android.R.attr.actionBarSize
        methodCall(smali = "Landroid/view/Window;->setLayout(II)V")
    )
)

internal object VideoQualityItemOnClickParentFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("VIDEO_QUALITIES_MENU_BOTTOM_SHEET_FRAGMENT")
)

internal object VideoQualityItemOnClickFingerprint : Fingerprint(
    classFingerprint = VideoQualityItemOnClickParentFingerprint,
    returnType = "V",
    parameters = listOf(
        "Landroid/widget/AdapterView;",
        "Landroid/view/View;",
        "I",
        "J"
    ),
    custom = { method, _ ->
        method.name == "onItemClick"
    }
)

internal object Vp9CapabilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    strings = listOf(
        "vp9_supported",
        "video/x-vnd.on2.vp9"
    )
)

/**
 * The 21.04+ load parameters override the legacy rate getter for the new player settings model.
 * Both feature-flag branches must be hooked: one reads the legacy field, the other the rate model.
 */
internal object ModernLoadPlaybackSpeedFingerprint : Fingerprint(
    returnType = "F",
    parameters = emptyList(),
    strings = listOf(
        "null cannot be cast to non-null type com.google.android.libraries.youtube.player.settings.control.models.PlayerSettingModel.PlaybackRateSettingModel"
    ),
)

/**
 * Checks if the audio offload supports changing the playback speed.
 */
internal object AudioOffloadVariableRateSupportedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            parameters = emptyList(),
            returnType = "Z"
        ),
        string("offloadVariableRateSupported")
    )
)

/**
 * Resolve the audio-offload gate called by the variable-rate capability check.
 */
context(_: BytecodePatchContext)
internal fun audioOffloadEnabledFingerprint() = Fingerprint(
    classFingerprint = AudioOffloadVariableRateSupportedFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        MethodUtil.methodSignaturesMatch(
            method,
            AudioOffloadVariableRateSupportedFingerprint.instructionMatches.first().methodReference
        )
    }
)
