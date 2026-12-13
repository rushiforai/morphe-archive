/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/CustomHomeHeaderPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val customHomeHeaderPatch = bytecodePatch(
    name = "Custom home header",
    description = "Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_HOME_HEADER)

        var target: Pair<String, String>? = null
        classDefForEach { cls ->
            if (target != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.size != 1 || m.implementation == null) continue
                val code = m.implementation!!.instructions.toList()
                val hasFitStart = code.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.toString() ==
                        "Landroid/widget/ImageView\$ScaleType;->FIT_START:Landroid/widget/ImageView\$ScaleType;"
                }
                val hasFitEnd = code.any { ins ->
                    ins.opcode == Opcode.SGET_OBJECT &&
                        ((ins as ReferenceInstruction).reference as? FieldReference)?.toString() ==
                        "Landroid/widget/ImageView\$ScaleType;->FIT_END:Landroid/widget/ImageView\$ScaleType;"
                }
                if (!hasFitStart || !hasFitEnd) continue
                val usesMigScheme = code.any { ins ->
                    ins.opcode == Opcode.INVOKE_INTERFACE &&
                        ((ins as ReferenceInstruction).reference as? MethodReference)?.definingClass ==
                        "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;"
                }
                if (!usesMigScheme) continue
                val hasDrawableCast = code.any { ins ->
                    ins.opcode == Opcode.CHECK_CAST &&
                        ((ins as ReferenceInstruction).reference as? TypeReference)?.type ==
                        "Landroid/graphics/drawable/Drawable;"
                }
                if (hasDrawableCast) {
                    target = cls.type to m.hookId()
                    break
                }
            }
        }
        val (clsType, methodId) = target
            ?: throw PatchException("Messenger customHomeHeader: Could not locate home wordmark Litho render method")

        val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
        val code = m.implementation!!.instructions.toList()
        val castIndices = code.indices.filter { idx ->
            code[idx].opcode == Opcode.CHECK_CAST &&
                ((code[idx] as ReferenceInstruction).reference as? TypeReference)?.type ==
                "Landroid/graphics/drawable/Drawable;"
        }
        if (castIndices.isEmpty()) {
            throw PatchException("Messenger customHomeHeader: Missing Drawable check-cast")
        }
        for (idx in castIndices.sortedDescending()) {
            val reg = (code[idx] as OneRegisterInstruction).registerA
            m.addInstructions(
                idx + 1,
                """
                    invoke-static/range {v$reg .. v$reg}, $APPEARANCE_NAV_CLASS->dressHomeHeaderDrawable(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }
    }
}
