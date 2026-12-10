// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ScreenshotPrivacyPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Screenshot & screen-recording privacy patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.containsCallToMethod
import io.github.ryuuseiakira.locket.patches.shared.guardNullReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.guardReturnFirstObjectArgEarly
import io.github.ryuuseiakira.locket.patches.shared.guardVoidEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val MAIN_ACTIVITY_CLASS = "Lcom/locket/Locket/MainActivity;"
private const val SENTRY_SCREENSHOT_PROCESSOR_CLASS = "Lio/sentry/android/core/ScreenshotEventProcessor;"
private const val EXECUTOR_TYPE = "Ljava/util/concurrent/Executor;"
private const val SCREEN_CAPTURE_CALLBACK_TYPE = "Landroid/app/Activity\$ScreenCaptureCallback;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"
private const val REGISTER_CAPTURE_BRIDGE_NAME = "lp\$registerScreenCaptureCallback"

/**
 * Attachment: Existing `MainActivity.registerScreenCaptureCallback` or any DEX caller of
 * `Activity.registerScreenCaptureCallback(Executor, Activity$ScreenCaptureCallback)` (API 34+),
 * `MainActivity.onResume` (`FLAG_SECURE` cleared in `LocketPatchesEntry.install`),
 * `ScreenshotEventProcessor` in DEX, and `captureScreenshot` in HBC.
 * Mechanism: Guards existing/caller Android 14+ screenshot listener registrations without
 * synthesizing API-34 method descriptors onto `MainActivity` on API 26–33, strips `FLAG_SECURE`
 * window flags live, and short-circuits Sentry UI bitmap capture without deadlocking latches.
 * Constraint: `Activity$ScreenCaptureCallback` is only resolved when already present in the target
 * DEX; live toggleable via `Locket Patches` Settings.
 */
@Suppress("unused")
val screenshotPrivacyPatch = patch(
    name = "Screenshot & recording privacy",
    description = "Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SCREENSHOT_PRIVACY)

        // 1. Live DEX shield: guard an existing MainActivity override (if present) and any existing
        //    DEX caller of Activity.registerScreenCaptureCallback without synthesizing API-34 methods
        //    onto MainActivity when Locket does not use that API (safe on API 26-33).
        val mainActivity = mutableClassDefBy(MAIN_ACTIVITY_CLASS)
        val existingCallbackMethod = mainActivity.methods.firstOrNull { method ->
            method.name == "registerScreenCaptureCallback" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == EXECUTOR_TYPE &&
                method.parameterTypes[1].toString() == SCREEN_CAPTURE_CALLBACK_TYPE
        }
        if (existingCallbackMethod != null) {
            existingCallbackMethod.guardVoidEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
        }
        guardScreenCaptureCallbackCallSites()

        // 2. Live DEX shield: block Sentry UI screenshot processor (`process(Event, Hint)` & Bitmap->byte[] helper).
        val sentryProcessor = mutableClassDefBy(SENTRY_SCREENSHOT_PROCESSOR_CLASS)
        var processHooked = 0
        for (method in sentryProcessor.methods.toList()) {
            if (method.implementation == null) continue
            val params = method.parameterTypes.map { it.toString() }
            when {
                params.size == 2 && method.returnType == params[0] -> {
                    method.guardReturnFirstObjectArgEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
                    processHooked++
                }
                method.returnType == "[B" && params.contains(BITMAP_TYPE) -> {
                    method.guardNullReturnEarly(PatchFeatureId.SCREENSHOT_PRIVACY)
                }
            }
        }
        if (processHooked == 0) {
            throw PatchException(
                "Could not locate process(SentryEvent, Hint) method on $SENTRY_SCREENSHOT_PROCESSOR_CLASS.",
            )
        }

        // 3. Hermes fallback: guard JS Sentry feedback captureScreenshot() -> null on runtime config
        //    (live-synced via CommandChannel so toggling OFF / Master Pause restores stock behavior).
        queueBundleMutations(
            "Screenshot & recording privacy",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "captureScreenshot",
                configKey = "captureScreenshot",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
        )
    }
}

private fun guardScreenCaptureCallbackCallSites() {
    val classesWithCallers = LinkedHashSet<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Landroidx/") || classDef.type.startsWith("Landroid/")) {
            return@classDefForEach
        }
        for (method in classDef.methods) {
            val impl = method.implementation ?: continue
            if (method.name == REGISTER_CAPTURE_BRIDGE_NAME) continue
            val hits = impl.instructions.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    isRegisterScreenCaptureCallbackRef((insn as? ReferenceInstruction)?.reference as? MethodReference)
            }
            if (hits) {
                classesWithCallers.add(classDef.type)
                break
            }
        }
    }
    for (classType in classesWithCallers) {
        val ownerClass = mutableClassDefBy(classType)
        for (method in ownerClass.methods.toList()) {
            if (method.implementation == null ||
                method.name == REGISTER_CAPTURE_BRIDGE_NAME ||
                method.containsCallToMethod(ownerClass.type, REGISTER_CAPTURE_BRIDGE_NAME)
            ) {
                continue
            }
            val replacements = ArrayList<Pair<Int, String>>()
            val bridgeSig = "${ownerClass.type}->$REGISTER_CAPTURE_BRIDGE_NAME(" +
                "Landroid/app/Activity;$EXECUTOR_TYPE$SCREEN_CAPTURE_CALLBACK_TYPE)V"
            for ((idx, insn) in method.instructions.withIndex()) {
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (!isRegisterScreenCaptureCallbackRef(ref)) continue
                when {
                    insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction -> {
                        val actName = method.smaliRegisterName(insn.registerC)
                        val execName = method.smaliRegisterName(insn.registerD)
                        val cbName = method.smaliRegisterName(insn.registerE)
                        replacements.add(idx to "invoke-static {$actName, $execName, $cbName}, $bridgeSig")
                    }
                    insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3 -> {
                        val startName = method.smaliRegisterName(insn.startRegister)
                        val endName = method.smaliRegisterName(insn.startRegister + 2)
                        replacements.add(idx to "invoke-static/range {$startName .. $endName}, $bridgeSig")
                    }
                }
            }
            if (replacements.isEmpty()) continue
            ensureRegisterCaptureBridge(ownerClass)
            for ((idx, smali) in replacements.asReversed()) {
                method.replaceInstruction(idx, smali)
            }
        }
    }
}

private fun isRegisterScreenCaptureCallbackRef(ref: MethodReference?): Boolean =
    ref != null &&
        ref.name == "registerScreenCaptureCallback" &&
        ref.returnType == "V" &&
        ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == EXECUTOR_TYPE &&
        ref.parameterTypes[1].toString() == SCREEN_CAPTURE_CALLBACK_TYPE

private fun ensureRegisterCaptureBridge(ownerClass: MutableClass) {
    if (ownerClass.methods.any { it.name == REGISTER_CAPTURE_BRIDGE_NAME }) {
        return
    }
    val bridge = ImmutableMethod(
        ownerClass.type,
        REGISTER_CAPTURE_BRIDGE_NAME,
        listOf(
            ImmutableMethodParameter("Landroid/app/Activity;", null, null),
            ImmutableMethodParameter(EXECUTOR_TYPE, null, null),
            ImmutableMethodParameter(SCREEN_CAPTURE_CALLBACK_TYPE, null, null),
        ),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        null,
        null,
        MutableMethodImplementation(4), // v0, p0 (Activity), p1 (Executor), p2 (ScreenCaptureCallback)
    ).toMutable()
    bridge.addInstructions(
        0,
        """
            const-string v0, "${PatchFeatureId.SCREENSHOT_PRIVACY}"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_allow
            return-void
            :cond_allow
            invoke-virtual {p0, p1, p2}, Landroid/app/Activity;->registerScreenCaptureCallback($EXECUTOR_TYPE$SCREEN_CAPTURE_CALLBACK_TYPE)V
            return-void
        """.trimIndent(),
    )
    ownerClass.methods.add(bridge)
}
