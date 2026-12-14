package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val MICROPHONE = "Lme/toidicakhia/extension/locket/camera/LocketMicrophone;"
private const val RECORD_VIDEO = "Lme/toidicakhia/extension/locket/camera/LocketRecordVideo;"

private val RECORDING_DURATION_REFERENCE = ImmutableMethodReference(
    SETTINGS,
    "effectiveRecordingDurationMs",
    listOf("J"),
    "J"
)

/**
 * Replaces the wide duration in [register] with the maximum recording time
 * chosen in Locket Extra, right after the super-constructor call so `this`
 * is initialized and the constructor body still reads the new value from
 * the same parameter register. Builder instructions are used because the
 * wide register pair can sit above v15, which the inline smali text forms
 * reject. Fails closed when no super-constructor call is found.
 */
private fun MutableMethod.applyExtraRecordingDuration(register: Int) {
    val mutableImplementation = implementation
        ?: throw PatchException("Recording duration site has no mutable implementation.")
    val body = instructions.toList()
    val superCallIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("-><init>(") == true
    } ?: throw PatchException("Could not locate the super constructor call.")
    // Insert the result first so the invoke ends up immediately before it.
    mutableImplementation.addInstruction(
        superCallIndex + 1,
        BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register)
    )
    mutableImplementation.addInstruction(
        superCallIndex + 1,
        BuilderInstruction3rc(
            Opcode.INVOKE_STATIC_RANGE, register, 2,
            RECORDING_DURATION_REFERENCE
        )
    )
}

/**
 * Adds a "Record video" switch to Locket Extra. While it is on, Locket shows
 * the video camera mode (`video`/`longer_video` gates enabled), records up to
 * the maximum recording time chosen in Locket Extra (1-60 seconds, default
 * 60) and applies the bitrate chosen in Locket Extra (600-1,200 kbps,
 * default 1,000 kbps). The switch is read when the feature configuration
 * and camera settings are resolved, so toggling it applies after an app
 * restart; the microphone permission is requested up front.
 */
@Suppress("unused")
val locketRecordVideoPatch = bytecodePatch(
    name = "Record video",
    description = "Shows Locket's video camera mode and records clips with audio without " +
        "Locket Gold, up to the maximum recording time chosen in Locket Extra (1-60 seconds, " +
        "default 60). A Locket Extra switch can turn it off and a slider sets the video bitrate.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markRecordVideoPatchApplied()V")
        }

        // Flip the video gates to enabled in the resolved gate map.
        LocketFeatureGatesFingerprint.matchSingle().method.apply {
            val returnIndex = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (returnIndex < 0) {
                throw PatchException("Feature-gates builder has no object return.")
            }
            val register = (implementation!!.instructions[returnIndex] as OneRegisterInstruction).registerA
            addInstruction(
                returnIndex,
                """
                    invoke-static/range {v$register .. v$register}, $RECORD_VIDEO->enableVideoGates(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """.trimIndent()
            )
        }

        // Set the capture state's video duration limit (its long parameter
        // third from the end of the parameter registers: ..., J, Z) to the
        // maximum recording time chosen in Locket Extra. Every stock
        // construction path defaults it to 2500ms. The register is derived
        // from the actual parameter widths (`this` plus the parameters
        // before the duration long) so parameter-list changes cannot
        // silently shift it.
        val captureStateInit = LocketCaptureStateInitFingerprint.matchSingle().method
        val captureRegisters = captureStateInit.implementation?.registerCount
            ?: throw PatchException("CaptureState constructor has no body.")
        val captureWidths = captureStateInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val durationRegister = captureRegisters - captureWidths.sum() - 1 +
            captureWidths.subList(0, captureWidths.lastIndex - 1).sum() + 1
        captureStateInit.applyExtraRecordingDuration(durationRegister)

        // Raise the recording-start validation bound (10001 -> 60001) in the
        // method that hands the duration to the recorder output options. This
        // stays a fixed ceiling: the Extra maximum is clamped to 60 seconds,
        // so any chosen recording time passes it.
        var patchedBounds = 0
        for (match in LocketRecordingDurationCheckFingerprint.matchAll()) {
            val method = match.method
            val body = method.instructions.toList()
            val setsDuration = body.any { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ldd5;->c1(J)V") == true
            }
            if (!setsDuration) {
                continue
            }
            for (index in body.indices.reversed()) {
                val instruction = body[index]
                val literalValue = when (instruction) {
                    is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong()
                    is WideLiteralInstruction -> instruction.wideLiteral
                    else -> null
                }
                if (literalValue == 10001L) {
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide v$register, 0xea61")
                    patchedBounds++
                }
            }
        }
        if (patchedBounds == 0) {
            throw PatchException("Could not locate the recording duration validation.")
        }

        // Raise the capture trigger's matching duration validation bound.
        val triggerMethod = LocketCaptureTriggerDurationCheckFingerprint.matchSingle().method
        val triggerBody = triggerMethod.instructions.toList()
        var patchedTrigger = false
        for (index in triggerBody.indices.reversed()) {
            val instruction = triggerBody[index]
            val literalValue = when (instruction) {
                is NarrowLiteralInstruction -> instruction.narrowLiteral.toLong()
                is WideLiteralInstruction -> instruction.wideLiteral
                else -> null
            }
            if (literalValue == 10001L) {
                val register = (instruction as OneRegisterInstruction).registerA
                triggerMethod.replaceInstruction(index, "const-wide v$register, 0xea61")
                patchedTrigger = true
            }
        }
        if (!patchedTrigger) {
            throw PatchException("Could not locate the capture trigger duration validation.")
        }

        // Set both video duration limits at GoldAccess construction to the
        // maximum recording time chosen in Locket Extra so every instance
        // (including the stock 2500ms default used as the initial state)
        // carries the chosen limit. The duration parameters are the fifth
        // and sixth constructor parameters (indexes 4 and 5); their
        // registers are derived from the actual parameter widths (`this`
        // plus the preceding parameters) so trailing parameter changes —
        // 2.4.1 adds a boolean after the Long — cannot silently shift them
        // onto neighbouring registers.
        val goldAccessInit = LocketGoldAccessInitFingerprint.matchSingle().method
        val paramRegisters = goldAccessInit.implementation?.registerCount
            ?: throw PatchException("GoldAccess constructor has no body.")
        val goldWidths = goldAccessInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val standardRegister = paramRegisters - goldWidths.sum() - 1 +
            goldWidths.subList(0, 4).sum() + 1
        val goldRegister = standardRegister + goldWidths[4]
        goldAccessInit.applyExtraRecordingDuration(standardRegister)
        goldAccessInit.applyExtraRecordingDuration(goldRegister)

        // Raise both video duration limits in the resolved GoldAccess value
        // to the Extra maximum recording time.
        LocketGoldAccessFingerprint.matchSingle().method.apply {
            val returnIndex = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (returnIndex < 0) {
                throw PatchException("GoldAccess builder has no object return.")
            }
            val register = (implementation!!.instructions[returnIndex] as OneRegisterInstruction).registerA
            addInstruction(
                returnIndex,
                """
                    invoke-static/range {v$register .. v$register}, $RECORD_VIDEO->extendDurations(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                """.trimIndent()
            )
        }

        // Ask for the microphone permission that stock Locket never requests
        // because its stock video recorder is silent.
        // Insert before the final return-void: 2.4.1 appends a cold
        // null-check branch after it that overwrites p0 with a String, so
        // the old "before the last instruction" index would land there.
        val onCreate = LocketMainActivityOnCreateFingerprint.matchSingle().method
        val returnIndex = onCreate.implementation!!.instructions
            .indexOfLast { it.opcode == Opcode.RETURN_VOID }
        onCreate.addInstruction(
            returnIndex,
            "invoke-static {p0}, $MICROPHONE->requestIfNeeded(Landroid/app/Activity;)V"
        )
    }
}
