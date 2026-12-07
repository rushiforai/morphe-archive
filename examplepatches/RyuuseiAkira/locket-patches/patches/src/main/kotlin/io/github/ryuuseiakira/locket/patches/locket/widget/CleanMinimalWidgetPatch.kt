// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/widget/CleanMinimalWidgetPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Minimalist Home-Screen Widget customizer patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (AppWidgetManager.updateAppWidget RemoteViews cleaner hook concept)

package io.github.ryuuseiakira.locket.patches.locket.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_CLEAN_WIDGET_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.findDeadLocalRegister
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val REMOTE_VIEWS_TYPE = "Landroid/widget/RemoteViews;"
private const val APP_WIDGET_MANAGER_TYPE = "Landroid/appwidget/AppWidgetManager;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"

private val widgetUpdateApplyFingerprint = Fingerprint(
    returnType = BITMAP_TYPE,
    filters = listOf(
        methodCall(
            definingClass = REMOTE_VIEWS_TYPE,
            name = "setOnClickPendingIntent",
        ),
        methodCall(
            definingClass = APP_WIDGET_MANAGER_TYPE,
            name = "updateAppWidget",
        ),
    ),
)

/**
 * Attachment: Dynamically locates Locket's widget update method that invokes its renderer
 * (`->(?, RemoteViews, I, I)V`) immediately before `AppWidgetManager.updateAppWidget(I, RemoteViews)V`.
 * Mechanism: Reads the renderer's `Context` field into a verified-dead local register and calls
 * `LocketCleanWidget.apply(Context, RemoteViews)` right before `updateAppWidget`, selectively
 * hiding captions, sender avatar, unread/streak badges, or frame overlays by resource name.
 * Constraint: Zero hardcoded R8 names or resource IDs; live toggleable in Locket Patches Settings
 * (default OFF) with instant widget refresh.
 */
@Suppress("unused")
val cleanMinimalWidgetPatch = patch(
    name = "Minimalist home-screen widget",
    description = "Turns Locket's home-screen widget into a clean minimalist photo frame by selectively hiding caption overlays, sender avatar, unread/streak badges, or decorative frames live. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val hideCaptions by booleanOption(
        key = "hideCaptions",
        default = true,
        title = "Hide widget captions & overlays",
        description = "Hides text, music, weather, location, and review overlays on the home-screen widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideSenderAvatar by booleanOption(
        key = "hideSenderAvatar",
        default = false,
        title = "Hide sender avatar badge",
        description = "Hides the sender's circular profile photo in the bottom-left corner of the widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideBadges by booleanOption(
        key = "hideBadges",
        default = true,
        title = "Hide unread & streak badges",
        description = "Hides the top-right unread count pill and top-left streak flame badge on the widget.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val hideFrame by booleanOption(
        key = "hideFrame",
        default = false,
        title = "Hide decorative widget frame",
        description = "Strips decorative seasonal/Gold borders around the home-screen widget photo.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CLEAN_MINIMAL_WIDGET)

        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_CAPTIONS,
            (hideCaptions ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_SENDER_AVATAR,
            (hideSenderAvatar ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_BADGES,
            (hideBadges ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_HIDE_FRAME,
            (hideFrame ?: false).toString(),
        )

        // Dynamically locate the Locket widget update helper calling renderer->render(..., RemoteViews, I, I)V
        // immediately before AppWidgetManager.updateAppWidget(I, RemoteViews)V.
        val mutableMethod = widgetUpdateApplyFingerprint.method
        val insns = mutableMethod.instructions
        val updateIdx = insns.indexOfFirst { isUpdateAppWidget(it) }
        if (updateIdx <= 0) {
            throw PatchException(
                "Could not locate AppWidgetManager.updateAppWidget call in ${mutableMethod.definingClass}->${mutableMethod.name}.",
            )
        }
        val prevInsn = insns[updateIdx - 1]
        val prevRef = (prevInsn as? ReferenceInstruction)?.reference as? MethodReference
            ?: throw PatchException("Missing renderer call before AppWidgetManager.updateAppWidget.")
        if (prevInsn.opcode != Opcode.INVOKE_VIRTUAL || prevInsn !is FiveRegisterInstruction) {
            throw PatchException("Unexpected widget renderer instruction opcode: ${prevInsn.opcode}.")
        }
        if (prevRef.parameterTypes.size != 4 || prevRef.parameterTypes[1].toString() != REMOTE_VIEWS_TYPE) {
            throw PatchException("Unexpected widget renderer signature: $prevRef.")
        }

        val updateInsn = insns[updateIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected AppWidgetManager.updateAppWidget instruction format.")
        val rvReg = updateInsn.registerE
        val rendererReg = prevInsn.registerC
        val rendererClass = mutableClassDefBy(prevRef.definingClass)
        val ctxField = rendererClass.fields.firstOrNull { it.type == CONTEXT_TYPE }
            ?: throw PatchException("Could not locate Context field on widget renderer ${prevRef.definingClass}.")

        if (rvReg > 15 || rendererReg > 15) {
            throw PatchException("Widget registers exceed 4-bit invoke limit (rv=$rvReg, renderer=$rendererReg).")
        }

        // Dynamically choose a verified-dead local register (0..15) using the shared wide-pair +
        // backward-branch-aware liveness analyzer so updateAppWidget and live wide values stay intact.
        val excludedRegs = setOf(
            updateInsn.registerC,
            updateInsn.registerD,
            updateInsn.registerE,
            rendererReg,
        )
        val scratchReg = mutableMethod.findDeadLocalRegister(
            startIndex = updateIdx,
            excludedRegs = excludedRegs,
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "No verified-dead local register < 16 available before updateAppWidget in ${mutableMethod.definingClass}->${mutableMethod.name}.",
        )

        val scratchName = mutableMethod.smaliRegisterName(scratchReg)
        val rvName = mutableMethod.smaliRegisterName(rvReg)
        val rendererName = mutableMethod.smaliRegisterName(rendererReg)
        mutableMethod.addInstructions(
            updateIdx,
            """
                iget-object $scratchName, $rendererName, ${prevRef.definingClass}->${ctxField.name}:$CONTEXT_TYPE
                invoke-static {$scratchName, $rvName}, $LOCKET_CLEAN_WIDGET_CLASS->apply($CONTEXT_TYPE$REMOTE_VIEWS_TYPE)V
            """.trimIndent(),
        )
    }
}

private fun isUpdateAppWidget(insn: Instruction): Boolean {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == APP_WIDGET_MANAGER_TYPE &&
        ref.name == "updateAppWidget" &&
        ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == REMOTE_VIEWS_TYPE
}
