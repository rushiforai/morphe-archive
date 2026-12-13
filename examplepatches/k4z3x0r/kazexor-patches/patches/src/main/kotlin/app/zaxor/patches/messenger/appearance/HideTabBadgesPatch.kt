/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/HideTabBadgesPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_NAV_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FB_BTN_CLASS =
    "Lcom/facebook/messaging/inbox/tab/plugins/core/tabtoolbarbutton/facebookbutton/facebooktoolbarbutton/FacebookButtonTabButtonImplementation;"

@Suppress("unused")
val hideTabBadgesPatch = bytecodePatch(
    name = "Clear unread tab badge counters",
    description = "Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_TAB_BADGES)
        var hooked = 0

        // 1) TabContentInterfaceSpec.getBadgeController dispatcher
        var badgeTarget: Pair<String, String>? = null
        classDefForEach { cls ->
            if (badgeTarget != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
                if (m.parameterTypes.map { it.toString() } != listOf("Ljava/lang/String;")) continue
                val strs = m.stringConstants()
                if ("messaging.navigation.home.tabs.tabcontent.TabContentInterfaceSpec" in strs &&
                    "getBadgeController" in strs
                ) {
                    badgeTarget = cls.type to m.hookId()
                    break
                }
            }
        }
        badgeTarget?.let { (clsType, methodId) ->
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val retType = m.returnType
            val noBadgeField = m.implementation!!.instructions.mapNotNull { ins ->
                if (ins.opcode != Opcode.SGET_OBJECT) return@mapNotNull null
                val ref = (ins as ReferenceInstruction).reference as? FieldReference ?: return@mapNotNull null
                if (ref.type == retType) ref else null
            }.distinct().singleOrNull()
            if (noBadgeField != null && m.localRegisterCount() >= 1) {
                val tabIdReg = m.parameterRegister(1)
                m.addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, v$tabIdReg
                        invoke-static {v0}, $APPEARANCE_NAV_CLASS->shouldHideTabBadge(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :stock_tab_badge
                        sget-object v0, $noBadgeField
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("stock_tab_badge", m.getInstruction(0)),
                )
                hooked++
            }
        }

        // 2) Facebook button badge dot
        val fbCls = classDefByOrNull(FB_BTN_CLASS)
        val fbMethod = fbCls?.methods?.firstOrNull { m ->
            m.parameterTypes.isEmpty() && m.returnType.startsWith("L") && m.implementation != null &&
                m.implementation!!.instructions.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION)
                }
        }
        if (fbMethod != null) {
            val m = mutableClassDefBy(fbCls).methods.first { it.hookId() == fbMethod.hookId() }
            val code = m.implementation!!.instructions.toList()
            val idx = code.indices.firstOrNull { i ->
                val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
                ref.returnType == "Z" && ref.parameterTypes.map { it.toString() } == listOf(FB_USER_SESSION) &&
                    code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT
            }
            if (idx != null) {
                val reg = (code[idx + 1] as OneRegisterInstruction).registerA
                if (reg < 16) {
                    m.addInstructions(
                        idx + 2,
                        """
                            invoke-static {v$reg}, $APPEARANCE_NAV_CLASS->filterFacebookTabBadge(Z)Z
                            move-result v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger hideTabBadges: Could not locate TabContentInterfaceSpec badge controller")
        }
    }
}
