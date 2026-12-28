package dev.vtsal.blinkitlit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val target = Compatibility(
    name = "Blinkit Lit",
    packageName = "com.grofers.customerapp.lit",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xF8CB46,
    targets = listOf(AppTarget(version = "18.49.1",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180491),
        isExperimental = false))
)

private object Haptic : Fingerprint(
    definingClass = "Lcom/blinkit/base/core/utils/haptic/a;",
    name = "a", parameters = listOf("Landroid/content/Context;"), returnType = "V"
)

private const val VIBRATION_GATE = "Ldev/vtsal/blinkitlit/extension/VibrationGate;"
private fun vibrationTarget(ins: com.android.tools.smali.dexlib2.iface.instruction.Instruction): MethodReference? {
    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE && ins.opcode != Opcode.INVOKE_INTERFACE && ins.opcode != Opcode.INVOKE_INTERFACE_RANGE) return null
    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val args = ref.parameterTypes.map { it.toString() }
    return ref.takeIf {
        (ref.definingClass == "Landroid/view/ScrollFeedbackProvider;" && ref.returnType == "V" &&
            ((ref.name == "onScrollProgress" && args == listOf("I","I","I","I")) ||
             (ref.name == "onScrollLimit" && args == listOf("I","I","I","Z")) ||
             (ref.name == "onSnapToItem" && args == listOf("I","I","I")))) ||
        (ref.definingClass == "Landroid/view/View;" && ref.name == "performHapticFeedback" &&
            ref.returnType == "Z" && args in listOf(listOf("I"), listOf("I", "I"))) ||
        (ref.definingClass == "Landroid/os/Vibrator;" && ref.name == "vibrate" && ref.returnType == "V" &&
            args in listOf(listOf("J"), listOf("Landroid/os/VibrationEffect;"), listOf("[J", "I")))
    }
}
private object FrameworkVibrationCalls : Fingerprint(custom = { method, clazz ->
    !clazz.type.startsWith("Ldev/vtsal/") &&
        method.implementation?.instructions?.any { vibrationTarget(it) != null } == true
})

private fun gateFrameworkVibrations() {
    var count = 0
    FrameworkVibrationCalls.matchAll().forEach { match ->
        val method = match.method
        val impl = checkNotNull(method.implementation)
        impl.instructions.toList().forEachIndexed { i, ins ->
            val ref = vibrationTarget(ins) ?: return@forEachIndexed
            val owner = if (ref.definingClass == "Landroid/view/ScrollFeedbackProvider;")
                VIBRATION_GATE.dropLast(1) + "\$Scroll;" else VIBRATION_GATE
            val target = ImmutableMethodReference(owner, ref.name,
                listOf(ref.definingClass) + ref.parameterTypes.map { it.toString() }, ref.returnType)
            val replacement = when (ins) {
                is FiveRegisterInstruction -> BuilderInstruction35c(Opcode.INVOKE_STATIC,
                    ins.registerCount, ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG, target)
                is RegisterRangeInstruction -> BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
                    ins.startRegister, ins.registerCount, target)
                else -> error("Unexpected vibration invoke encoding")
            }
            impl.replaceInstruction(i, replacement)
            count++
        }
    }
    check(count >= 100) { "Unexpected framework vibration call count: $count" }
}

private const val RATING_CLASS = "Lcom/blinkit/commons/ui/ui/popup/BlinkitAppRatingDialogFragment;"
private object DialogDispatcher : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/base/action/h;",
    name = "h",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;",
        "Lcom/blinkit/commons/ui/ui/popup/BlinkitGenericDialogData;",
        "Landroidx/fragment/app/x0;", "Ljava/lang/Integer;"),
    returnType = "V"
)

@Suppress("unused")
val reduceHapticFeedback = patch(
    name = "Disable app vibrations (Lit)",
    description = "Disables in-app vibrations and touch haptic feedback. System notifications and keyboard feedback remain unchanged.",
    default = true
) {
    compatibleWith(target)
    extendWith("extensions/extension.mpe")
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "haptics") }
        installCallback("RuntimePreferences")
        gateFrameworkVibrations()
        val m = Haptic.method
        check(m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;"))
        check(m.accessFlags == 9 && m.implementation?.registerCount == 5)
        m.addInstructions(0, """
            invoke-static {}, Ldev/vtsal/blinkitlit/extension/RuntimePreferences;->haptics()Z
            move-result v0
            if-eqz v0, :stock_haptic
            return-void
            :stock_haptic
            nop
        """.trimIndent())
    }
}

@Suppress("unused")
val hideRatingDialog = patch(
    name = "Hide app-rating dialog (Lit)",
    description = "Hides the app rating prompt.",
    default = true
) {
    compatibleWith(target)
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "rating") }
        val m = DialogDispatcher.method
        check(m.parameterTypes.map { it.toString() } == listOf(
            "Landroid/content/Context;", "Ljava/lang/String;",
            "Lcom/blinkit/commons/ui/ui/popup/BlinkitGenericDialogData;",
            "Landroidx/fragment/app/x0;", "Ljava/lang/Integer;"))
        check(m.accessFlags == 9 && m.implementation?.registerCount == 33)
        val instructions = checkNotNull(m.implementation).instructions
        val matches = instructions.withIndex().filter { (_, ins) ->
            ins.opcode == Opcode.NEW_INSTANCE &&
                ((ins as? ReferenceInstruction)?.reference as? TypeReference)?.type == RATING_CLASS
        }
        check(matches.size == 1) { "Expected one app-rating dialog construction; found ${matches.size}" }
        // Only this branch constructs the rating fragment. Its original path ends in return-void.
        m.addInstructions(matches.single().index, "return-void")
    }
}


private object AutomaticReviewObserver : Fingerprint(
    definingClass = "Lcom/blinkit/quickdelivery/quickDeliveryCrystalPage/view/d;",
    name = "invoke", parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;"
)

private object ReviewHomeBar : Fingerprint(
    definingClass = "Lcom/blinkit/consumerapp/ui/bottomnavbar/BottomNavBar;",
    name = "f", returnType = "V", parameters = listOf("Landroidx/fragment/app/FragmentActivity;",
        "Lcom/blinkit/quickdelivery/config/models/PrimaryConfigData\$BottomNavBarData;",
        "Lcom/blinkit/consumerapp/ui/bottomnavbar/j;"))
private object DelayedAutomaticReview : Fingerprint(
    definingClass = "Lcom/blinkit/consumerapp/ui/screens/profile/views/k;",
    name = "W", parameters = listOf("Ljava/lang/Object;"), returnType = "Ljava/lang/Object;"
)

private const val REVIEW_RESPONSE_CLASS = "Lcom/blinkit/quickdelivery/ui/screens/trackOrder/models/c;"

@Suppress("unused")
val hidePostDeliveryReview = patch(
    name = "Hide post-delivery review prompt (Lit)",
    description = "Hides automatic in-app review prompts after delivery. Manual order ratings remain available.",
    default = true
) {
    compatibleWith(target)
    extendWith("extensions/extension.mpe")
    execute {
        // Entry only, so the other patches can still verify the native return path.
        ReviewHomeBar.method.addInstructions(0,
            "invoke-static {p0, p1}, Ldev/vtsal/blinkitlit/extension/ReviewBanner;->bind(Landroid/view/View;Landroid/app/Activity;)V")
        val observer = AutomaticReviewObserver.method
        check(observer.implementation?.registerCount == 23)
        val code = checkNotNull(observer.implementation).instructions
        val matches = code.indices.filter { i ->
            val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
            code[i].opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == REVIEW_RESPONSE_CLASS && ref.name == "b" &&
                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        }
        check(matches.size == 1) { "Expected one automatic review eligibility read" }
        val i = matches.single()
        check(i + 2 < code.size)
        check(code[i + 1].opcode == Opcode.MOVE_RESULT &&
            (code[i + 1] as? OneRegisterInstruction)?.registerA == 3)
        check(code[i + 2].opcode == Opcode.IF_EQZ &&
            (code[i + 2] as? OneRegisterInstruction)?.registerA == 3)

        // The coroutine is shared with unrelated functionality. Target only the
        // verified automatic-review launch branch and preserve its finishing check.
        val delayed = DelayedAutomaticReview.method
        check(delayed.implementation?.registerCount == 14)
        val delayedCode = checkNotNull(delayed.implementation).instructions
        val launches = delayedCode.indices.filter { j ->
            if (j < 3) false else {
                val launch = (delayedCode[j] as? ReferenceInstruction)?.reference as? MethodReference
                val finishing = (delayedCode[j - 3] as? ReferenceInstruction)?.reference as? MethodReference
                delayedCode[j].opcode == Opcode.INVOKE_VIRTUAL &&
                    launch?.definingClass == "Lcom/google/android/material/shape/f;" &&
                    launch.name == "t" &&
                    launch.parameterTypes.map { it.toString() } == listOf("Landroid/app/Activity;") &&
                    launch.returnType == "V" &&
                    delayedCode[j - 3].opcode == Opcode.INVOKE_VIRTUAL &&
                    finishing?.definingClass == "Landroid/app/Activity;" &&
                    finishing.name == "isFinishing" && finishing.parameterTypes.isEmpty() &&
                    finishing.returnType == "Z" &&
                    delayedCode[j - 2].opcode == Opcode.MOVE_RESULT &&
                    (delayedCode[j - 2] as? OneRegisterInstruction)?.registerA == 0 &&
                    delayedCode[j - 1].opcode == Opcode.IF_NEZ &&
                    (delayedCode[j - 1] as? OneRegisterInstruction)?.registerA == 0
            }
        }
        check(launches.size == 1) { "Expected one delayed automatic review launch" }

        document("AndroidManifest.xml").use { markInstalled(it, "post_delivery_review") }
        installCallback("RuntimePreferences")
        // Preserve the API's original false value; never force eligibility on.
        observer.addInstructions(i + 2, """
            invoke-static {v3}, Ldev/vtsal/blinkitlit/extension/RuntimePreferences;->allowPostDeliveryReview(Z)Z
            move-result v3
        """.trimIndent())
        // Re-read preferences after the native delay so switching ON cancels
        // even an already scheduled review, without cancelling other work.
        delayed.addInstructions(launches.single() - 1, """
            invoke-static {v0}, Ldev/vtsal/blinkitlit/extension/RuntimePreferences;->skipPostDeliveryReview(Z)Z
            move-result v0
        """.trimIndent())
    }
}
