/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/HideTabBarWhileScrollingPatch.kt
// Kotlin / Morphe Patcher 2.7 / Auto-hide bottom tab bar while scrolling Chats (0 hardcoded MC IDs)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.redexOriginalName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTabBarWhileScrollingPatch = bytecodePatch(
    name = "Auto-collapse bottom bar on scroll",
    description = "Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_TAB_BAR_SCROLLING)
        val slideInterfaces = LinkedHashSet<Pair<String, String>>() // ifaceType -> methodName

        // 1) Structurally discover the scroll-away interface method (<PageIface>-><shouldSlide>()Z)
        //    called inside M4TabNavigationFragment's tab-bar padding/layout method (never Back-press EkI()Z!)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.redexOriginalName() != "M4TabNavigationFragment") return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (m.returnType != "V") continue
                val code = impl.instructions.toList()
                val callsSetPadding = code.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                        "Landroid/view/View;->setPadding(IIII)V"
                }
                val callsMeasuredHeight = code.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                        "Landroid/view/View;->getMeasuredHeight()I"
                }
                if (!callsSetPadding || !callsMeasuredHeight) continue
                for (ins in code) {
                    if (ins.opcode != Opcode.INVOKE_INTERFACE) continue
                    val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                    if (ref.returnType == "Z" && ref.parameterTypes.isEmpty()) {
                        slideInterfaces.add(ref.definingClass to ref.name)
                    }
                }
            }
        }

        // 2) Hook strictly the exact discovered (iface, methodName) scroll-away getters (never unrelated methods like Back press)
        val targets = LinkedHashSet<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val allowedNames = slideInterfaces.filter { (iface, _) -> iface in cls.interfaces }
                .mapTo(HashSet()) { it.second }
            if (allowedNames.isEmpty()) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || m.returnType != "Z") continue
                if (m.name !in allowedNames) continue
                val code = impl.instructions.toList()
                val readsMc = code.any { it.opcode == Opcode.CONST_WIDE } &&
                    code.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.returnType == "Z" && ref.parameterTypes.lastOrNull()?.toString() == "J"
                    }
                if (readsMc && code.size <= 30) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Messenger hideTabBarWhileScrolling: Could not resolve nested-scroll tab bar slide gates")
        }

        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$r .. v$r}, $APPEARANCE_W3_CLASS->tabBarScrollAwayFlag(Z)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$r
                        return v$r
                    """.trimIndent(),
                )
            }
        }
    }
}
