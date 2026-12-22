package com.nth.patches.gaminik.bypasssecurity

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/**
 * Fingerprint matching KSec static initializer (<clinit>).
 */
object KSecClinitFingerprint : Fingerprint(
    definingClass = "Lcom/gaminik/nativelib/KSec;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Fingerprint matching Gaminik's native security check entry point KSec.OooO0oo.
 */
object GaminikSecurityFingerprint : Fingerprint(
    definingClass = "Lcom/gaminik/nativelib/KSec;",
    name = "OooO0oo",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Fingerprint matching the dialog dispatcher method in yy.run() which contains the title_app_invalid dialog.
 * Anchored via unique string literal "confirmConfigReset quit app".
 */
object GaminikAppInvalidDialogFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("confirmConfigReset quit app")
)

/**
 * Fingerprint matching the OnClickListener that calls System.exit(0) when the unofficial dialog is confirmed.
 */
object GaminikExitOnClickFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/DialogInterface;", "I"),
    custom = { method, _ ->
        val instructions = try {
            method.implementation?.instructions?.toList().orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
        instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()
            ref.contains("Ljava/lang/System;->exit")
        }
    }
)
