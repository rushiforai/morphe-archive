package app.aqua.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAIN_TAB_FRAME_LAYOUT = "Lcom/zing/zalo/uicontrol/MainTabFrameLayout;"
private const val MAIN_TAB_VIEW = "Lcom/zing/zalo/ui/maintab/MainTabView;"
private const val CUSTOM_MAIN_TAB = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;"
private const val TAB_MAIN_VIEW = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab\$TabMainView;"

private object MainTabInsetsFingerprint : Fingerprint(
    definingClass = MAIN_TAB_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        methodCall(definingClass = MAIN_TAB_FRAME_LAYOUT, name = "setBottomSpacing"),
        methodCall(definingClass = CUSTOM_MAIN_TAB, name = "getOriginMainTabHeight"),
    ),
)

@Suppress("unused")
val liquidGlassNavBarPatch = patch(
    name = "Liquid Glass navigation bar",
    description = "Transform Zalo's bottom navigation bar into a floating translucent Liquid Glass capsule " +
        "with live blurred backdrop refraction and a fluid active-tab indicator when enabled in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Attach Liquid Glass styling when CustomMainTab binds to its ViewPager.
        val customMainTab = mutableClassDefBy(CUSTOM_MAIN_TAB)
        val setViewPager = customMainTab.methods.single {
            it.name == "setViewPager" && it.parameterTypes.size == 1 && it.returnType == "V"
        }
        val setViewPagerReturns = setViewPager.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        check(setViewPagerReturns.isNotEmpty())
        setViewPagerReturns.asReversed().forEach { index ->
            setViewPager.addInstructions(
                index,
                "invoke-static {p0, p1}, $LIQUID_GLASS_NAV_BAR->attach(Landroid/view/View;Ljava/lang/Object;)V",
            )
        }

        // 2. Track real-time tab swipe/tap progress for the fluid active-tab droplet.
        val tabMainView = mutableClassDefBy(TAB_MAIN_VIEW)
        val setProgress = tabMainView.methods.single {
            it.name == "setProgess" && it.parameterTypes == listOf("F") && it.returnType == "V"
        }
        setProgress.addInstructions(
            0,
            "invoke-static {p0, p1}, $LIQUID_GLASS_NAV_BAR->onTabProgress(Landroid/view/View;F)V",
        )

        // 3. Re-apply floating pill height & bottom inset margin after MainTabView applies window insets.
        check(MainTabInsetsFingerprint.matchAll(1..1).size == 1)
        val insetsMethod = MainTabInsetsFingerprint.method
        val insetsInstructions = insetsMethod.implementation!!.instructions.toList()
        val insetRead = insetsInstructions.last {
            it.opcode == Opcode.IGET &&
                ((it as ReferenceInstruction).reference as FieldReference).type == "I"
        } as TwoRegisterInstruction
        val tabRead = insetsInstructions.last {
            it.opcode == Opcode.IGET_OBJECT &&
                ((it as ReferenceInstruction).reference as FieldReference).type == CUSTOM_MAIN_TAB
        } as TwoRegisterInstruction
        val insetReg = insetRead.registerA
        val tabReg = tabRead.registerA
        check(insetReg < 16 && tabReg < 16)
        val insetsReturnIndex = insetsInstructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        check(insetsReturnIndex > 0)
        insetsMethod.addInstructions(
            insetsReturnIndex,
            "invoke-static {v$tabReg, v$insetReg}, $LIQUID_GLASS_NAV_BAR->onInsetsApplied(Landroid/view/View;I)V",
        )

        // 4. Let the ViewPager extend behind the floating Liquid Glass capsule when enabled.
        val frameLayout = mutableClassDefBy(MAIN_TAB_FRAME_LAYOUT)
        val onMeasure = frameLayout.methods.single {
            it.name == "onMeasure" && it.parameterTypes == listOf("I", "I") && it.returnType == "V"
        }
        val measureInsns = onMeasure.implementation!!.instructions.toList()
        val dimenCallIndex = measureInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as MethodReference).let {
                    it.definingClass == "Landroid/content/res/Resources;" && it.name == "getDimensionPixelSize"
                }
        }
        check(dimenCallIndex >= 1 && dimenCallIndex + 4 < measureInsns.size) {
            "Unexpected MainTabFrameLayout.onMeasure structure"
        }
        val dimenInvoke = measureInsns[dimenCallIndex] as FiveRegisterInstruction
        val scratchReg = dimenInvoke.registerD
        val moveTabHeight = measureInsns[dimenCallIndex + 1] as OneRegisterInstruction
        check(moveTabHeight.opcode == Opcode.MOVE_RESULT)
        val tabHeightReg = moveTabHeight.registerA

        val subTabHeight = measureInsns[dimenCallIndex + 2] as TwoRegisterInstruction
        check(subTabHeight.opcode == Opcode.SUB_INT_2ADDR && subTabHeight.registerB == tabHeightReg)
        val heightReg = subTabHeight.registerA

        val readSpacing = measureInsns[dimenCallIndex + 3] as TwoRegisterInstruction
        check(
            readSpacing.opcode == Opcode.IGET &&
                ((readSpacing as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == MAIN_TAB_FRAME_LAYOUT && it.type == "I"
                },
        )
        val spacingField = (readSpacing as ReferenceInstruction).reference as FieldReference
        val thisReg = readSpacing.registerB

        val subSpacing = measureInsns[dimenCallIndex + 4] as TwoRegisterInstruction
        check(
            subSpacing.opcode == Opcode.SUB_INT_2ADDR &&
                subSpacing.registerA == heightReg &&
                subSpacing.registerB == readSpacing.registerA,
        )
        check(thisReg < 16 && tabHeightReg < 16 && scratchReg < 16 && heightReg < 16)
        check(scratchReg != tabHeightReg && scratchReg != thisReg && scratchReg != heightReg)

        // Replace `sub height, tabHeight; iget spacing; sub height, spacing` with
        // `iget scratch, this, d; invoke pagerBottomReserve(this, tabHeight, scratch); move-result tabHeight; sub height, tabHeight`.
        onMeasure.removeInstruction(dimenCallIndex + 4)
        onMeasure.removeInstruction(dimenCallIndex + 3)
        onMeasure.removeInstruction(dimenCallIndex + 2)
        onMeasure.addInstructions(
            dimenCallIndex + 2,
            """
                iget v$scratchReg, v$thisReg, $spacingField
                invoke-static {v$thisReg, v$tabHeightReg, v$scratchReg}, $LIQUID_GLASS_NAV_BAR->pagerBottomReserve(Landroid/view/View;II)I
                move-result v$tabHeightReg
                sub-int/2addr v$heightReg, v$tabHeightReg
            """.trimIndent(),
        )

        attachAquaSettings("attachLiquidGlassNavBar")
    }
}
