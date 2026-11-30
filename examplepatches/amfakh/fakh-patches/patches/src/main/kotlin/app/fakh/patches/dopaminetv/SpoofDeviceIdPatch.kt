/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv

import app.fakh.patches.dopaminetv.shared.Constants.COMPATIBILITY_DOPAMINETV
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The device-identity holder (located through the `unique_device_id_v1` pref key) derives the ID
 * the license server binds the trial to: first from `Settings.Secure.ANDROID_ID`, else from a
 * SHA-256 over `Build.FINGERPRINT|BOARD|HARDWARE|MODEL`. Making its provider return a per-install
 * random ID instead gives every fresh install a new trial window.
 *
 * The HTTP clients that send `X-Device-Model` and the settings "Tentang Perangkat" screen read
 * `Build.MANUFACTURER`, `Build.MODEL`, `Build.HARDWARE`, and `Build.BOARD` directly; replacing
 * those reads with a persisted per-install random phone or Android TV profile avoids fingerprinting
 * the real device in server logs and keeps the settings screen consistent.
 */
private const val DEVICE_ID_PREF = "unique_device_id_v1"
private const val DEVICE_MODEL_HEADER = "X-Device-Model"
private const val DEVICE_INFO_LABEL = "Model Perangkat"
private const val DEVICE_ID_CLASS = "Lapp/fakh/extension/shared/DeviceId;"

@Suppress("unused")
val spoofDeviceIdPatch = patch(
    name = "Spoof device ID",
    description = "Replaces the device ID the trial is bound to with a random per-install ID and " +
        "sends a generic phone model in server requests, so a reinstall starts a fresh trial.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Privacy")
    extendWith("extensions/extension.mpe")

    execute {
        val holderClassDef = classDefByStrings(DEVICE_ID_PREF).singleOrNull()
            ?: throw PatchException("DopamineTV: device identity class not found.")
        val holder = mutableClassDefBy(holderClassDef)
        val provider = holder.methods.firstOrNull { candidate ->
            val body = candidate.implementation ?: return@firstOrNull false
            candidate.returnType == "Ljava/lang/String;" &&
                candidate.parameterTypes.isEmpty() &&
                body.instructions.any { inst ->
                    ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string == DEVICE_ID_PREF
                }
        } ?: throw PatchException("DopamineTV: device ID provider method not found.")

        val contextField = holder.fields.singleOrNull { it.type == "Landroid/content/Context;" }
            ?: throw PatchException("DopamineTV: context field not found in the device identity holder.")

        provider.addInstructions(
            0,
            """
                iget-object v0, p0, ${holder.type}->${contextField.name}:${contextField.type}
                invoke-static { v0 }, Lapp/fakh/extension/shared/DeviceId;->get(Landroid/content/Context;)Ljava/lang/String;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        var modelReadsPatched = 0
        val targets = (classDefByStrings(DEVICE_MODEL_HEADER) + classDefByStrings(DEVICE_INFO_LABEL)).distinctBy { it.type }
        for (clientClassDef in targets) {
            val clientClass = mutableClassDefBy(clientClassDef)
            for (method in clientClass.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val edits = insns.mapIndexedNotNull { idx, inst ->
                    val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapIndexedNotNull null
                    val call = when {
                        inst.opcode == Opcode.SGET_OBJECT && ref.definingClass == "Landroid/os/Build;" -> when (ref.name) {
                            "MANUFACTURER" -> Pair("manufacturer()Ljava/lang/String;", "move-result-object")
                            "MODEL" -> Pair("model()Ljava/lang/String;", "move-result-object")
                            "HARDWARE" -> Pair("hardware()Ljava/lang/String;", "move-result-object")
                            "BOARD" -> Pair("board()Ljava/lang/String;", "move-result-object")
                            else -> null
                        }
                        inst.opcode == Opcode.SGET_OBJECT && ref.definingClass == "Landroid/os/Build\$VERSION;" && ref.name == "RELEASE" ->
                            Pair("release()Ljava/lang/String;", "move-result-object")
                        inst.opcode == Opcode.SGET && ref.definingClass == "Landroid/os/Build\$VERSION;" && ref.name == "SDK_INT" ->
                            Pair("sdkInt()I", "move-result")
                        else -> null
                    } ?: return@mapIndexedNotNull null
                    val reg = (inst as OneRegisterInstruction).registerA
                    Triple(idx, reg, call)
                }
                for ((idx, reg, call) in edits.sortedByDescending { it.first }) {
                    val (sig, moveOp) = call
                    method.replaceInstruction(idx, "invoke-static {}, $DEVICE_ID_CLASS->$sig")
                    method.addInstruction(idx + 1, "$moveOp v$reg")
                    modelReadsPatched++
                }
            }
        }
        if (modelReadsPatched == 0) {
            throw PatchException("DopamineTV: no Build.MANUFACTURER/MODEL reads found in X-Device-Model clients.")
        }
    }
}
