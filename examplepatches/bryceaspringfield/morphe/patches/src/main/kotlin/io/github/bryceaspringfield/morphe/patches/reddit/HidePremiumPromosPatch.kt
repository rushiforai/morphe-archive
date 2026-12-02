package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.cloneMutable
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val PROMOTIONS_EXTENSION_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/Promotions;"
private const val SETTINGS_ROWS_LAMBDA = "Lcom/reddit/screen/settings/usersettings/UserSettingsViewModel\$2;"
private const val SETTINGS_ROWS_REGISTRY = "Ldefpackage/aqa0;"
private const val DRAWER_PRESENTER = "Lcom/reddit/screens/drawer/community/c;"
private const val PRO_PROMO_USE_CASE = "Lcom/reddit/pro/promo/domain/usecase/a;"
private const val PRO_PROMO_ELIGIBILITY = "Lcom/reddit/pro/promo/domain/model/ProPromoEligibility;"
private val promotionsLogger = Logger.getLogger("HidePremiumPromosPatch")

private fun app.morphe.patcher.patch.BytecodePatchContext.settingsRowsHook() {
    val method = mutableClassDefByOrNull(SETTINGS_ROWS_LAMBDA)?.methods?.firstOrNull { it.name == "invokeSuspend" }
    val reads = method?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.opcode == Opcode.IGET_OBJECT &&
                instruction.getReference<FieldReference>()?.let { it.definingClass == SETTINGS_ROWS_REGISTRY && it.name == "a" } == true
    }?.map { it.index } ?: emptyList()
    if (method == null || reads.isEmpty()) {
        promotionsLogger.warning("Could not find the settings screen's row list; Premium and ad promotion rows are not hidden")
        return
    }
    reads.sortedByDescending { it }.forEach { read ->
        val holder = method.getInstruction<OneRegisterInstruction>(read).registerA
        method.addInstructions(
            read + 1,
            "invoke-static/range { v$holder .. v$holder }, $PROMOTIONS_EXTENSION_CLASS->filterPromoSet(Ljava/util/Set;)Ljava/util/Set;\n" +
                    "move-result-object v$holder"
        )
    }
    promotionsLogger.info("Premium and ad promotion rows are filtered from the settings screen")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.drawerRowsHook() {
    val method = mutableClassDefByOrNull(DRAWER_PRESENTER)?.methods?.firstOrNull {
        it.name == "R" && it.parameterTypes.map { p -> p.toString() } ==
                listOf(DRAWER_PRESENTER, "Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
    }
    val puts = method?.instructions?.withIndex()?.filter { (_, instruction) ->
        instruction.opcode == Opcode.IPUT_OBJECT &&
                instruction.getReference<FieldReference>()?.let { it.definingClass == DRAWER_PRESENTER && it.name == "f1" } == true
    }?.map { (index, instruction) -> index to instruction } ?: emptyList()
    if (method == null || puts.isEmpty()) {
        promotionsLogger.warning("Could not find the drawer's resources list; the Reddit Premium drawer row is not hidden")
        return
    }
    puts.sortedByDescending { it.first }.forEach { (index, instruction) ->
        val holder = (instruction as com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction).registerA
        method.addInstructions(
            index,
            "invoke-static/range { v$holder .. v$holder }, $PROMOTIONS_EXTENSION_CLASS->filterDrawerItems(Ljava/util/List;)Ljava/util/List;\n" +
                    "move-result-object v$holder"
        )
    }
    promotionsLogger.info("The Reddit Premium and Reddit Ads rows are filtered from the navigation drawer")
}

private fun app.morphe.patcher.patch.BytecodePatchContext.proPromoHook() {
    val method = mutableClassDefByOrNull(PRO_PROMO_USE_CASE)?.methods?.firstOrNull {
        it.name == "a" && it.parameterTypes.map { p -> p.toString() } ==
                listOf("Ldefpackage/fd60;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;")
    }
    if (method == null) {
        promotionsLogger.warning("Could not find the Pro promo eligibility check; Premium promo banners are not hidden")
        return
    }
    val free = method.implementation!!.registerCount
    val original = method.instructions.size
    val cloned = method.cloneMutable(additionalRegisters = 1)
    val prologue = cloned.instructions.size - original
    mutableClassDefBy(method.definingClass).methods.apply {
        remove(method)
        add(cloned)
    }
    cloned.addInstructionsWithLabels(
        prologue,
        """
            invoke-static { p0 }, $PROMOTIONS_EXTENSION_CLASS->hidePromos(Ljava/lang/Object;)Z
            move-result v$free
            if-eqz v$free, :promoHookOff
            sget-object v$free, $PRO_PROMO_ELIGIBILITY->NONE $PRO_PROMO_ELIGIBILITY;
            return-object v$free
            :promoHookOff
        """.trimIndent()
    )
    promotionsLogger.info("The Pro promo eligibility check reports none while the switch is on")
}

@Suppress("unused")
val hidePremiumPromosPatch = bytecodePatch(
    name = "Hide Premium and ad promotions",
    description = "Adds a switch in Settings > Morphe, off by default, that hides Reddit Premium upsells and the " +
            "Advertise on Reddit rows in the settings screen, the Reddit Premium row in the navigation drawer, and " +
            "the Pro and publisher promo banners.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        enableFeature("hidePremiumPromos")
        settingsRowsHook()
        drawerRowsHook()
        proPromoHook()
    }
}
