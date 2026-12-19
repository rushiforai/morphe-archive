package app.template.patches.minimalist.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MINIMALIST
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// 2.0.1v242 has six reads of the Branch tracking-state field (request queue, network task,
// lifecycle callbacks, disableTracking, consumer-protection setter); fewer means the SDK changed.
private const val MIN_TRACKING_READS = 5

private fun Instruction.isRead(field: FieldReference): Boolean {
    if (opcode != Opcode.IGET_BOOLEAN) return false
    val read = (this as ReferenceInstruction).reference as FieldReference
    return read.definingClass == field.definingClass && read.name == field.name && read.type == field.type
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, tracking and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_MINIMALIST)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions read their manifest switches as off (no
        // Performance in the build). LauncherApplication.onCreate also holds the Crashlytics key but
        // has no synchronized ()Z, so the helper resolves the arbiter's getter alone. Messaging and
        // Remote Config are not touched.
        forceFirebaseManifestSwitches(
            app = "Minimalist Launcher",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. Mixpanel: hasOptedOutTracking() answers true. Every track, people and flush entry of the
        // app's Mixpanel instance (14 call sites) checks it first and drops the event, which is the
        // SDK's own opted-out path; nothing is queued, so nothing is uploaded. It is found as the only
        // no-arg boolean caller of the opt-out flag reader, which keeps the library's log text.
        val optOutReader = MixpanelOptOutReaderFingerprint.method
        val optOutChecks = Fingerprint(
            returnType = "Z",
            parameters = listOf(),
            custom = { method, _ ->
                method.implementation?.instructions?.any { insn ->
                    val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    call != null && call.definingClass == optOutReader.definingClass && call.name == optOutReader.name &&
                        call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                } == true
            },
        ).matchAllOrNull().orEmpty()
        if (optOutChecks.size != 1) {
            throw PatchException(
                "Mixpanel hasOptedOutTracking: expected one ()Z caller of ${optOutReader.definingClass}->${optOutReader.name}, " +
                    "found ${optOutChecks.map { "${it.method.definingClass}->${it.method.name}" }}",
            )
        }
        optOutChecks.single().method.returnEarly(true)

        // 3. Branch: tracking reads as disabled, as in Hevy. The SDK, its network task and the
        // lifecycle callbacks read the tracking-state object's boolean field directly (R8 inlined
        // isTrackingDisabled), so the field is resolved from the Branch constructor's load of the
        // "bnc_tracking_state" preference and every read of it is replaced by true. With tracking
        // disabled Branch sends nothing, so the app's purchase and trial events to Branch (ad
        // attribution) stop too; no in-app referral or reward depends on Branch in this build.
        val trackingField = BranchTrackingStateFingerprint.method.let { ctor ->
            val instructions = ctor.implementation!!.instructions.toList()
            val keyIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == "bnc_tracking_state"
            }
            if (keyIndex < 0) throw PatchException("Branch tracking-state key not found")
            val resultIndex = (keyIndex + 1 until instructions.size).firstOrNull {
                instructions[it].opcode == Opcode.MOVE_RESULT
            } ?: throw PatchException("Branch tracking-state preference read has no result")
            val resultRegister = (instructions[resultIndex] as OneRegisterInstruction).registerA
            val put = instructions.drop(resultIndex + 1).firstOrNull {
                it.opcode == Opcode.IPUT_BOOLEAN && (it as TwoRegisterInstruction).registerA == resultRegister &&
                    ((it as ReferenceInstruction).reference as FieldReference).type == "Z"
            } ?: throw PatchException("Branch tracking-state field store not found")
            (put as ReferenceInstruction).reference as FieldReference
        }

        // Collect first, read-only, then rewrite in the mutable classes.
        val readers = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.isRead(trackingField) } == true }) {
                readers += classDef
            }
        }
        var forced = 0
        for (classDef in readers) {
            for (method in mutableClassDefBy(classDef).methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, insn) in instructions.withIndex()) {
                    if (!insn.isRead(trackingField)) continue
                    val register = (insn as TwoRegisterInstruction).registerA
                    method.replaceInstruction(index, "${if (register < 16) "const/4" else "const/16"} v$register, 0x1")
                    forced++
                }
            }
        }
        if (forced < MIN_TRACKING_READS) {
            throw PatchException(
                "Branch tracking-state field ${trackingField.definingClass}->${trackingField.name}: only $forced reads found",
            )
        }
    }
}
