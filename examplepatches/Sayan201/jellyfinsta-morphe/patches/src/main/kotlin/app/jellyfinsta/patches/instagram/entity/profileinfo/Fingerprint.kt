/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.entity.profileinfo

import app.jellyfinsta.patches.instagram.utils.Constants.ENTITY_CLASS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS = "$ENTITY_CLASS/ProfileInfo;"

internal object GetProfileRelatedDetailsExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getProfileRelatedDetails",
)

internal object IsSelfProfileExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "isSelfProfile",
)

object ProfileUserInfoViewBinderFingerprint : Fingerprint(
    filters = listOf(
        string("ProfileUserInfoViewBinder.newView"),
        opcode(Opcode.MOVE_RESULT_OBJECT),
    ),
)

internal object ProfileRelatedDetailsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("is_self", "trigger", "content_source", "destination"),
)
