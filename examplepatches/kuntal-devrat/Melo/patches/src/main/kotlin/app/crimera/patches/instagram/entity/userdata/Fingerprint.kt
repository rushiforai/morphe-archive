/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.entity.userdata

import app.crimera.patches.instagram.entity.decoder.USER_MODEL_CLASS_NAME
import app.crimera.patches.instagram.utils.Constants
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val EXTENSION_CLASS_DESCRIPTOR = "${Constants.ENTITY_CLASS}/UserData;"

internal object ProfileUserRequestFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(Constants.USER_SESSION_CLASS, "Ljava/lang/String;"),
    returnType = USER_MODEL_CLASS_NAME,
    filters = listOf(
        string("users/%s/info/"),
        methodCall(parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;")),
        fieldAccess(type = USER_MODEL_CLASS_NAME, opcode = Opcode.IGET_OBJECT),
    ),
)

internal object FetchProfileUserExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "fetchProfileUser",
)
