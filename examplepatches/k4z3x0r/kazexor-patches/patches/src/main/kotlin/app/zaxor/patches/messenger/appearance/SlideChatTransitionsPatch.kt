/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/SlideChatTransitionsPatch.kt
package app.zaxor.patches.messenger.appearance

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
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.redexOriginalName

private const val FRAGMENT_CLASS = "Landroidx/fragment/app/Fragment;"

@Suppress("unused")
val slideChatTransitionsPatch = bytecodePatch(
    name = "Fluid horizontal chat slide transitions",
    description = "Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SLIDE_CHAT_TRANSITIONS)

        var msysChatType: String? = null
        var legacyChatType: String? = null
        var inboxTabType: String? = null
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            when (cls.redexOriginalName()) {
                "MsysThreadViewFragment" -> msysChatType = cls.type
                "ThreadViewFragment" -> legacyChatType = cls.type
                "M4TabNavigationFragment" -> inboxTabType = cls.type
            }
        }
        val msys = msysChatType ?: throw PatchException("Messenger slideChatTransitions: Missing MsysThreadViewFragment")
        val inbox = inboxTabType ?: throw PatchException("Messenger slideChatTransitions: Missing M4TabNavigationFragment")

        // 1) Hook Fragment.onCreateAnimation(IZI)Animation for MsysThreadViewFragment (role=1) & M4TabNavigationFragment (role=2)
        val fragCls = classDefByOrNull(FRAGMENT_CLASS)
            ?: throw PatchException("Messenger slideChatTransitions: Missing $FRAGMENT_CLASS")
        val baseAnim = fragCls.methods.firstOrNull {
            it.name == "onCreateAnimation" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("I", "Z", "I") &&
                it.returnType == "Landroid/view/animation/Animation;" &&
                it.implementation != null
        } ?: throw PatchException("Messenger slideChatTransitions: Missing Fragment.onCreateAnimation")

        val mutBase = mutableClassDefBy(fragCls).methods.first { it.hookId() == baseAnim.hookId() }
        val origFirst = mutBase.getInstruction(0)
        // Base Fragment.onCreateAnimation has p0=this, p1=transit, p2=enter, p3=nextAnim, v0=local
        if (mutBase.localRegisterCount() < 1) {
            throw PatchException("Messenger slideChatTransitions: Fragment.onCreateAnimation needs >= 1 local")
        }
        val selfReg = mutBase.parameterRegister(0)
        val transitReg = mutBase.parameterRegister(1)
        val enterReg = mutBase.parameterRegister(2)
        if (selfReg >= 16 || transitReg >= 16 || enterReg >= 16) {
            throw PatchException("Messenger slideChatTransitions: Unexpected high parameter registers on Fragment.onCreateAnimation")
        }
        mutBase.addInstructionsWithLabels(
            0,
            """
                instance-of v0, v$selfReg, $msys
                if-eqz v0, :check_inbox_slide
                const/4 v0, 0x1
                goto :call_slide_anim
                :check_inbox_slide
                instance-of v0, v$selfReg, $inbox
                if-eqz v0, :stock_frag_anim
                const/4 v0, 0x2
                :call_slide_anim
                invoke-static {v0, v$transitReg, v$enterReg}, $APPEARANCE_NAV_CLASS->createSlideAnimation(IIZ)Landroid/view/animation/Animation;
                move-result-object v0
                if-eqz v0, :stock_frag_anim
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_frag_anim", origFirst),
        )

        // 2) Also hook ThreadViewFragment.onCreateAnimation if it overrides Fragment.onCreateAnimation
        legacyChatType?.let { lt ->
            val legCls = classDefByOrNull(lt)
            val legAnim = legCls?.methods?.firstOrNull {
                it.name == "onCreateAnimation" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("I", "Z", "I") &&
                    it.returnType == "Landroid/view/animation/Animation;" &&
                    it.implementation != null
            }
            if (legAnim != null && legAnim.localRegisterCount() >= 1) {
                val mutLeg = mutableClassDefBy(legCls).methods.first { it.hookId() == legAnim.hookId() }
                val legFirst = mutLeg.getInstruction(0)
                val tReg = mutLeg.parameterRegister(1)
                val eReg = mutLeg.parameterRegister(2)
                if (tReg < 16 && eReg < 16) {
                    mutLeg.addInstructionsWithLabels(
                        0,
                        """
                            const/4 v0, 0x1
                            invoke-static {v0, v$tReg, v$eReg}, $APPEARANCE_NAV_CLASS->createSlideAnimation(IIZ)Landroid/view/animation/Animation;
                            move-result-object v0
                            if-eqz v0, :stock_legacy_anim
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("stock_legacy_anim", legFirst),
                    )
                }
            }
        }
    }
}
