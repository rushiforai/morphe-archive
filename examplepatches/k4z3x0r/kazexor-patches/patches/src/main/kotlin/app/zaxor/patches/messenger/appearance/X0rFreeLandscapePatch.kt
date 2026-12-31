/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/X0rFreeLandscapePatch.kt
// Kotlin / Morphe Patcher 2.7 / landscape rotation unlock for Messenger activities

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

@Suppress("unused")
val x0rFreeLandscapePatch = patch(
    name = "Full-sensor landscape rotation",
    description = "Unlocks full-sensor landscape rotation on Messenger activities via manifest orientation unlock, virtual/super setRequestedOrientation guard, and safe ActivityLifecycleCallbacks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val orient = el.getAttribute("android:screenOrientation")
                if (orient == "portrait" || orient == "sensorPortrait" || orient == "userPortrait" || orient == "behind") {
                    el.setAttribute("android:screenOrientation", "unspecified")
                }
            }
        }
        // Also neutralize both invoke-virtual and invoke-super setRequestedOrientation(I)V (e.g. FbFragmentActivity -> StartScreenActivity on 591+).
        val orientationHolders = mutableListOf<String>()
        classDefForEach { cd ->
            val hasCall = cd.methods.any { m ->
                m.name != "setRequestedOrientation" && m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_SUPER) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.name == "setRequestedOrientation" && it.parameterTypes == listOf("I") && it.returnType == "V"
                        } == true
                } == true
            }
            if (hasCall) orientationHolders += cd.type
        }
        for (clsType in orientationHolders) {
            for (m in mutableClassDefBy(clsType).methods) {
                if (m.name == "setRequestedOrientation") continue
                val body = m.implementation?.instructions?.toList() ?: continue
                body.indices.reversed().forEach { idx ->
                    val insn = body[idx]
                    val isOrientCall = (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_SUPER) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.name == "setRequestedOrientation" && it.parameterTypes == listOf("I") && it.returnType == "V"
                        } == true
                    if (isOrientCall) {
                        m.replaceInstruction(idx, "nop")
                    }
                }
            }
        }
        markMessengerFeatureApplied(MessengerFeatureId.X0R_FREE_LANDSCAPE)
    }
}
