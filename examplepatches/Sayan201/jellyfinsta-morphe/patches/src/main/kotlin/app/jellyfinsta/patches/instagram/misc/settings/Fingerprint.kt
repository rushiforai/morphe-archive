/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.settings

import app.jellyfinsta.patches.instagram.utils.Constants.ACTIVITY_SETTINGS_STATUS_CLASS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object SettingsStatusLoadFingerprint : Fingerprint(
    definingClass = ACTIVITY_SETTINGS_STATUS_CLASS,
    name = "load",
)

internal object IgFragmentActivityOnCreate : Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/instagram/base/activity/IgFragmentActivity;",
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object IgFragmentActivityOnResume : Fingerprint(
    name = "onResume",
    definingClass = "Lcom/instagram/base/activity/IgFragmentActivity;",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(opcode(Opcode.RETURN_VOID)),
)

internal object ModalActivityOnCreate : Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/instagram/modal/ModalActivity;",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    strings = listOf("ModalActivity.onCreate"),
)

internal object ModalActivityOnPostCreate : Fingerprint(
    name = "onPostCreate",
    definingClass = "Lcom/instagram/modal/ModalActivity;",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal object ModalActivityInitStartingFragment : Fingerprint(
    definingClass = "Lcom/instagram/modal/ModalActivity;",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    strings = listOf("ModalActivity.initializeStartingFragment"),
)
