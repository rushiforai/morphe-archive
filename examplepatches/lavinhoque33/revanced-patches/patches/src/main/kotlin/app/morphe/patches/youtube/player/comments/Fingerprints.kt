/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * Modified by lavinhoque33, 2026-12-03.
 * Modified by lavinhoque33, 2026-12-04.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.youtube.player.comments

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.resourceLiteral
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ShortsLiveStreamEmojiPickerOnClickListenerFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("L"),
    filters = listOf(
        literal(126326492L),
    )
)

internal object ShortsLiveStreamEmojiPickerOpacityFingerprint : Fingerprint(
    returnType = "Landroid/widget/ImageView;",
    accessFlags = listOf(AccessFlags.PROTECTED, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "emoji_picker_icon"),
    )
)

/**
 * Reads the payload of an entity sent by the server. Its field number is the type of the entity.
 */
internal object EntityMutationPayloadFingerprint : Fingerprint(
    returnType = "[B",
    strings = listOf("There can be only one field in EntityMutationPayload")
)

/**
 * Returns the container of the live chat gift button, which the app looks up by its id.
 */
internal object JewelsButtonContainerFingerprint : Fingerprint(
    returnType = "Landroid/view/ViewGroup;",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "jewels_button_container"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById"
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately())
    )
)

/**
 * Returns the container of the inline extra buttons of the live chat input bar, which the app looks up by its id.
 * The Super Chat ($) button is one of them.
 */
internal object InlineExtraButtonsContainerFingerprint : Fingerprint(
    returnType = "Landroid/view/ViewGroup;",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, "inline_extra_buttons_container"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            name = "findViewById"
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately())
    )
)

/**
 * 21.46+ Shows the live chat gift button as an overlay above a placeholder in the chat input bar.
 */
internal object LiveChatJewelsButtonOverlayFeatureFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        literal(45858211L)
    )
)
