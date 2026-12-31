/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val REQUEST_INSTALL_PACKAGES = "android.permission.REQUEST_INSTALL_PACKAGES"

private object OpenFileApkCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("openFile(): fileExt="),
        string("apk"),
        methodCall(definingClass = "Ljava/lang/String;", name = "equals"),
    ),
)

private val requestInstallPermissionPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val existing = manifest.getElementsByTagName("uses-permission").let { list ->
                (0 until list.length).any {
                    (list.item(it) as Element).getAttribute("android:name") == REQUEST_INSTALL_PACKAGES
                }
            }
            if (!existing) {
                manifest.documentElement.appendChild(
                    manifest.createElement("uses-permission").apply {
                        setAttribute("android:name", REQUEST_INSTALL_PACKAGES)
                    },
                )
            }
        }
    }
}

internal val installApkFilesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, requestInstallPermissionPatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INSTALL_APK_FILES_FROM_CHATS)
        check(OpenFileApkCheckFingerprint.matchAll(1..1).size == 1)
        val method = OpenFileApkCheckFingerprint.method
        val resultIdx = OpenFileApkCheckFingerprint.instructionMatches[2].index + 1
        val resultInsn = method.implementation!!.instructions[resultIdx]
        check(resultInsn.opcode == Opcode.MOVE_RESULT) { "Expected MOVE_RESULT after apk equals()" }
        val reg = (resultInsn as OneRegisterInstruction).registerA
        method.addInstructions(
            resultIdx + 1,
            """
                invoke-static/range {v$reg .. v$reg}, $ZAXOR_FILE_OPENER->filterApkCheck(Z)Z
                move-result v$reg
            """.trimIndent(),
        )
        registerHooks(PatchId.INSTALL_APK_FILES_FROM_CHATS, method)
        attachZaxorSettings("attachInstallApkFromChat")
    }
}
