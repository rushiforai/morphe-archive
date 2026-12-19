package io.github.mohamedbm.googlephone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val COUNTRY_DISABLED = "Call recording is disabled in the current country"
private const val FEATURE_ENABLED = "Call recording is enabled by call_recording_audio system feature"
private const val FLAG_DISABLED = "Call recording is disabled by the call recording flag"
private const val AUDIO_FEATURE = "com.google.android.apps.dialer.call_recording_audio"

private val GATE_PROVENANCE = setOf(
    "com/android/dialer/callrecording/impl/canrecord/CanRecord",
    "CanRecord.java",
    "canRecordCall",
)

private const val SHIZU_PACKAGE = "com.kitsumed.shizucallrecorder"
private const val SHIZU_ACTIVITY = "com.kitsumed.shizucallrecorder.MainActivity"

private val logger = Logger.getLogger("io.github.mohamedbm.googlephone.ShizuRecordingGatePatch")

/**
 * D. Optional ShizuCallRecorder gate and redirect.
 *
 * The gate is located only by verified string filters with returnType "Z" and no
 * parameters. No recording method name such as "startRecording" is hardcoded. This is
 * the only Shizu patch in the bundle, so gate and redirect cannot conflict.
 */
@Suppress("unused")
val shizuRecordingGatePatch = patch(
    name = "Optional ShizuCallRecorder gate + redirect (experimental)",
    description = "Enables Google Phone's existing manual recording gate and redirects the manual Record action to ShizuCallRecorder when a unique call site is found.",
    default = false,
) {
    compatibleWith(GOOGLE_PHONE_COMPATIBILITY)

    execute {
        requireGooglePhone("ShizuRecordingGatePatch")

        val strategies = listOf(
            "complete diagnostics" to setOf(COUNTRY_DISABLED, FEATURE_ENABLED, FLAG_DISABLED),
            "feature diagnostic removed" to setOf(COUNTRY_DISABLED, FLAG_DISABLED),
            "country diagnostic removed" to setOf(FEATURE_ENABLED, FLAG_DISABLED),
        ).map { (strategy, diagnostics) ->
            val required = diagnostics + GATE_PROVENANCE + AUDIO_FEATURE
            val fingerprint = Fingerprint(
                returnType = "Z",
                parameters = emptyList(),
                filters = listOf(string(diagnostics.first())),
                custom = { method, _ ->
                    method.returnType == "Z" &&
                        method.parameterTypes.isEmpty() &&
                        method.implementation != null &&
                        method.exactStrings().containsAll(required)
                },
            )
            strategy to fingerprint.matchAllOrNull().orEmpty()
        }

        val selected = try {
            selectUnique(strategies, { it.originalMethod.signature() }, "ShizuRecordingGatePatch")
        } catch (_: PatchException) {
            throw PatchException("ShizuRecordingGatePatch: gate method not found or ambiguous")
        }

        val gate = selected.second
        gate.method.addInstructions(0, "const/4 t0, 0x1\nreturn t0")
        redirectRecordAction(gate)
    }
}

private fun redirectRecordAction(gate: Match) {
    val gateClass = gate.originalMethod.definingClass
    val gateName = gate.originalMethod.name

    val gateCallSiteFingerprint = Fingerprint(
        returnType = "V",
        custom = { method, _ ->
            val body = method.implementation
            if (body == null) {
                false
            } else {
                method.parameterTypes.any { it.toString() == "Landroid/content/Context;" } &&
                    body.instructions.any { instruction ->
                        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                        reference != null &&
                            reference.definingClass == gateClass &&
                            reference.name == gateName &&
                            reference.returnType == "Z" &&
                            reference.parameterTypes.isEmpty()
                    }
            }
        },
    )

    val candidates = gateCallSiteFingerprint.matchAllOrNull().orEmpty()
        .distinctBy { it.originalMethod.signature() }

    val preferred = candidates.filter { match ->
        val type = match.originalMethod.definingClass.lowercase()
        val name = match.originalMethod.name.lowercase()
        type.contains("record") || name.contains("record")
    }

    val target = when {
        preferred.size == 1 -> preferred.single()
        candidates.size == 1 -> candidates.single()
        candidates.isEmpty() -> {
            logger.warning("ShizuRecordingGatePatch: gate patched, but no Record-button redirect target was found; skipping redirect. User can manually open ShizuCallRecorder during a call.")
            return
        }
        else -> {
            logger.warning("ShizuRecordingGatePatch: gate patched, but redirect target is ambiguous: ${candidates.joinToString { it.originalMethod.signature() }}; skipping redirect. User can manually open ShizuCallRecorder during a call.")
            return
        }
    }

    val contextParameterIndex = target.originalMethod.parameterTypes.indexOfFirst {
        it.toString() == "Landroid/content/Context;"
    }
    if (contextParameterIndex < 0) {
        logger.warning("ShizuRecordingGatePatch: redirect target has no Context parameter; skipping redirect. User can manually open ShizuCallRecorder during a call.")
        return
    }

    // In an instance method p0 is `this`, so the first declared parameter is p1.
    val contextRegister = contextParameterIndex + if (target.originalMethod.isStatic()) 0 else 1

    target.method.addInstructions(
        0,
        """
            new-instance t0, Landroid/content/Intent;
            invoke-direct {t0}, Landroid/content/Intent;.<init>:()V
            const-string t1, "$SHIZU_PACKAGE"
            const-string t2, "$SHIZU_ACTIVITY"
            new-instance t3, Landroid/content/ComponentName;
            invoke-direct {t3, t1, t2}, Landroid/content/ComponentName;.<init>:(Ljava/lang/String;Ljava/lang/String;)V
            invoke-virtual {t0, t3}, Landroid/content/Intent;.setComponent:(Landroid/content/ComponentName;)Landroid/content/Intent;
            const/high16 t1, 0x1000
            invoke-virtual {t0, t1}, Landroid/content/Intent;.addFlags:(I)Landroid/content/Intent;
            invoke-virtual {p$contextRegister, t0}, Landroid/content/Context;.startActivity:(Landroid/content/Intent;)V
            return-void
        """.trimIndent(),
    )
}
