/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/BlurBehindMenusPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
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
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val REACTIONS_BAR_FRAGMENT =
    "Lcom/facebook/xapp/messaging/reactions/sendbar/fragment/ReactionsBarFragment;"

@Suppress("unused")
val blurBehindMenusPatch = bytecodePatch(
    name = "Blur behind menus (Android 12+)",
    description = "Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.BLUR_BEHIND_MENUS)
        var hooked = 0

        // 1) DialogFragment.onStart() -> right after Dialog.show()
        var dialogFragTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (dialogFragTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.superclass != "Landroidx/fragment/app/Fragment;") return@classDefForEach
            val ifaces = cls.interfaces.toSet()
            if ("Landroid/content/DialogInterface\$OnDismissListener;" !in ifaces ||
                "Landroid/content/DialogInterface\$OnCancelListener;" !in ifaces
            ) return@classDefForEach
            if (cls.fields.none { it.type == "Landroid/app/Dialog;" }) return@classDefForEach
            val onStart = cls.methods.firstOrNull {
                it.name == "onStart" && it.parameterTypes.isEmpty() && it.implementation != null
            } ?: return@classDefForEach
            dialogFragTarget = cls.type to onStart.hookId()
        }
        dialogFragTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val showIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Landroid/app/Dialog;->show()V"
            }
            if (showIdx >= 0) {
                val dlgReg = code[showIdx].invokeRegisters().firstOrNull()
                if (dlgReg != null) {
                    m.addInstruction(
                        showIdx + 1,
                        "invoke-static/range {v$dlgReg .. v$dlgReg}, $APPEARANCE_NAV_CLASS->onDialogStarted(Landroid/app/Dialog;)V",
                    )
                    hooked++
                }
            }
        }

        // 2) ReactionsBarFragment.onViewCreated(View, Bundle)
        val reactCls = classDefByOrNull(REACTIONS_BAR_FRAGMENT)
        val onViewCreated = reactCls?.methods?.firstOrNull {
            it.name == "onViewCreated" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                it.implementation != null
        }
        if (onViewCreated != null) {
            val m = mutableClassDefBy(reactCls).methods.first { it.hookId() == onViewCreated.hookId() }
            val viewReg = m.parameterRegister(1)
            m.addInstruction(
                0,
                "invoke-static/range {v$viewReg .. v$viewReg}, $APPEARANCE_NAV_CLASS->onReactionsBarCreated(Landroid/view/View;)V",
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Messenger blurBehindMenus: Could not locate DialogFragment or ReactionsBarFragment")
        }
    }
}
