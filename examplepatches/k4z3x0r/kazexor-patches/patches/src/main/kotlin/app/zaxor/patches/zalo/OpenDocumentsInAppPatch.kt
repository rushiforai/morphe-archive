/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val DOC_VIEWER_ACTIVITY_CLASS = "app.zaxor.extension.zalo.chat.ZaxorDocumentViewerActivity"

private object OpenFileIntentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("openFile(): fileExt="),
        methodCall(definingClass = "Landroid/content/Intent;", name = "setFlags"),
        methodCall(definingClass = "Landroid/content/Context;", name = "getPackageManager"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "resolveActivity"),
    ),
)

private val docViewerManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            val existing = app.getElementsByTagName("activity").let { nodes ->
                (0 until nodes.length).any {
                    (nodes.item(it) as Element).getAttribute("android:name") == DOC_VIEWER_ACTIVITY_CLASS
                }
            }
            if (!existing) {
                app.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", DOC_VIEWER_ACTIVITY_CLASS)
                        setAttribute("android:exported", "false")
                        setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                    },
                )
            }
        }
    }
}

internal val openDocumentsInAppPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, docViewerManifestPatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.OPEN_DOCUMENTS_IN_APP)
        check(OpenFileIntentFingerprint.matchAll(1..1).size == 1)
        val method = OpenFileIntentFingerprint.method
        val insns = method.implementation!!.instructions
        val pmIndex = OpenFileIntentFingerprint.instructionMatches[2].index
        val resolveIndex = OpenFileIntentFingerprint.instructionMatches[3].index

        val pmCall = insns[pmIndex] as FiveRegisterInstruction
        val ctxParamReg = method.implementation!!.registerCount - 3
        check(pmCall.registerC == ctxParamReg) { "Expected Context param register on getPackageManager()" }

        val tempInsn = insns[pmIndex + 1]
        check(tempInsn.opcode == Opcode.MOVE_RESULT_OBJECT)
        val tempReg = (tempInsn as OneRegisterInstruction).registerA
        val intentReg = (insns[resolveIndex] as FiveRegisterInstruction).registerC
        check(tempReg < 16 && intentReg < 16 && tempReg != intentReg)

        method.addInstructionsWithLabels(
            pmIndex,
            """
                invoke-static {p1, v$intentReg}, $ZAXOR_DOCUMENT_VIEWER->tryOpenInApp(Landroid/content/Context;Landroid/content/Intent;)Z
                move-result v$tempReg
                if-eqz v$tempReg, :zaxor_open_external_doc
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_open_external_doc", insns[pmIndex]),
        )

        registerHooks(PatchId.OPEN_DOCUMENTS_IN_APP, method)
        attachZaxorSettings("attachOpenDocumentsInApp")
    }
}
