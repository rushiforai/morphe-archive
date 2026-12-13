/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/SwipeBetweenTabsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Horizontal gesture swipe between bottom tabs on M4TabNavigationFragment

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
import app.zaxor.patches.messenger.shared.ensureMessengerLifecycleHooked
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexOriginalName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val swipeBetweenTabsPatch = bytecodePatch(
    name = "Swipe between bottom tabs",
    description = "Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SWIPE_BETWEEN_TABS)
        var homeCls: ClassDef? = null
        classDefForEach { cls ->
            if (homeCls != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.redexOriginalName() == "M4TabNavigationFragment") {
                homeCls = cls
            }
        }
        val cls = homeCls
            ?: throw PatchException("Messenger swipeBetweenTabs: Could not locate M4TabNavigationFragment")

        // 1) Structurally discover tabReader (indexField, configField, tabsField, tabType)
        var indexField: String? = null
        var configField: String? = null
        var tabsField: String? = null
        var tabType: String? = null
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.parameterTypes.isNotEmpty() || !m.returnType.startsWith("L")) continue
            val code = m.implementation?.instructions?.toList() ?: continue
            val getIdx = code.indexOfFirst { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Ljava/util/List;->get(I)Ljava/lang/Object;"
            }
            if (getIdx < 2) continue
            val castIns = code.getOrNull(getIdx + 2)
            val castType = if (castIns?.opcode == Opcode.CHECK_CAST) {
                ((castIns as ReferenceInstruction).reference as? TypeReference)?.type
            } else null
            if (castType != m.returnType) continue

            val igets = code.take(getIdx).filter { it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET }
                .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
            val cfg = igets.firstOrNull { it.definingClass == cls.type && it.type.startsWith("L") && it.type != "Ljava/util/List;" }
            val listF = igets.firstOrNull { it.type == "Ljava/util/List;" }
            val idxF = igets.firstOrNull { it.definingClass == cls.type && it.type == "I" }
            if (cfg != null && listF != null && idxF != null) {
                indexField = idxF.name
                configField = cfg.name
                tabsField = listF.name
                tabType = castType
                break
            }
        }

        // 2) Structurally discover tabSelect (<Tab>)V calling (Bundle, <Tab>)Z
        var selectMethod: String? = null
        val tType = tabType
        if (tType != null) {
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V") continue
                if (m.parameterTypes.map { it.toString() } != listOf(tType)) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                if (code.size > 6) continue
                val delegates = code.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == cls.type && ref.returnType == "Z" &&
                        ref.parameterTypes.map { it.toString() } == listOf("Landroid/os/Bundle;", tType)
                }
                if (delegates) {
                    selectMethod = m.name
                    break
                }
            }
        }

        if (indexField != null && configField != null && tabsField != null && selectMethod != null) {
            val route = "$indexField|$configField|$tabsField|$selectMethod"
            val onCreate = ensureMessengerLifecycleHooked()
            onCreate.addInstructions(
                0,
                """
                    const-string/jumbo v0, "$route"
                    invoke-static {v0}, $APPEARANCE_W3_CLASS->setTabSwipeRoute(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }

        // 3) Wrap M4TabNavigationFragment.onCreateView return-object with SwipeFrame wrapper
        val mutCls = mutableClassDefBy(cls)
        val onCreateView = mutCls.methods.firstOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.name == "onCreateView" &&
                it.returnType == "Landroid/view/View;" &&
                it.implementation != null
        } ?: throw PatchException("Messenger swipeBetweenTabs: Missing M4TabNavigationFragment.onCreateView")

        val code = onCreateView.implementation!!.instructions.toList()
        val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
        if (rets.isEmpty()) {
            throw PatchException("Messenger swipeBetweenTabs: Missing return-object in onCreateView")
        }
        val selfReg = onCreateView.parameterRegister(0)
        var wrapped = 0
        for (retIdx in rets.sortedDescending()) {
            val viewReg = (code[retIdx] as OneRegisterInstruction).registerA
            if (viewReg < 16 && selfReg < 16) {
                onCreateView.replaceInstruction(
                    retIdx,
                    "invoke-static {v$viewReg, v$selfReg}, $APPEARANCE_W3_CLASS->wrapTabRootForSwipe(Landroid/view/View;Ljava/lang/Object;)Landroid/view/View;",
                )
                onCreateView.addInstructions(
                    retIdx + 1,
                    """
                        move-result-object v$viewReg
                        return-object v$viewReg
                    """.trimIndent(),
                )
                wrapped++
            } else if (onCreateView.localRegisterCount() >= 2) {
                onCreateView.replaceInstruction(retIdx, "move-object/from16 v0, v$viewReg")
                onCreateView.addInstructions(
                    retIdx + 1,
                    """
                        move-object/from16 v1, v$selfReg
                        invoke-static {v0, v1}, $APPEARANCE_W3_CLASS->wrapTabRootForSwipe(Landroid/view/View;Ljava/lang/Object;)Landroid/view/View;
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
                wrapped++
            }
        }
        if (wrapped == 0) {
            throw PatchException("Messenger swipeBetweenTabs: Could not wrap onCreateView return register")
        }
    }
}
