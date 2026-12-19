package app.template.patches.mailcom.misc.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.mailcom.shared.dataClassField
import app.template.patches.mailcom.shared.forceGettersFalse
import app.template.patches.shared.Constants.COMPATIBILITY_MAILCOM
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Disable telemetry"

// The TrackingPermissions fields forced off: Brain and Trop (the app's own tracking pixels; Brain
// also gates mail-body link-click tracking, the link still opens) and Reach (INFOnline audience
// measurement). Toast (ToastDisplayingEndpoint, a debug display of events) and the advertisement
// flag are left as consent set them.
// They are the first three properties, in this order (TrackingPermissions(isBrainTrackingAllowed=,
// isReachTrackingAllowed=, isTropTrackingAllowed=, isToastTrackingAllowed=, isAdvertisementAllowed=)).
internal val DENIED_TRACKERS = listOf("isBrainTrackingAllowed", "isReachTrackingAllowed", "isTropTrackingAllowed")
private val KEPT_TRACKERS = listOf("isToastTrackingAllowed", "isAdvertisementAllowed")

private const val CRASH_ALLOWED = "isCrashTrackingAllowedByUser"

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.storesBooleanField(
    definingClass: String,
    name: String,
) = opcode == Opcode.IPUT_BOOLEAN &&
    ((this as ReferenceInstruction).reference as FieldReference).let { it.definingClass == definingClass && it.name == name }

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = PATCH,
    description = "Disables the app's usage tracking (Tracking2, Brain), INFOnline audience " +
        "measurement, app monitoring and Sentry crash reporting. Push notifications keep working.",
) {
    compatibleWith(COMPATIBILITY_MAILCOM)

    execute {
        // 1. Tracking2: EventCollector drops every event when the remote switch is off.
        Tracking2ConfigToStringFingerprint.classDef.forceGettersFalse(PATCH, listOf("isTracking2Enabled"))

        // 2. TrackingPermissions(ZZZZZ): the Brain, Reach and Trop arguments are set to false at
        // entry, whatever consent and remote config decided. The constructor is the only way in
        // (copy() calls it too). Each parameter register is read from the iput-boolean that
        // stores it, so a reordered constructor still forces the right flags. Since 9.23.4 the
        // fields are renamed: each is then taken by its declaration position (toString read
        // order), after checking that the toString labels still put Brain first (the matched
        // prefix) and Reach and Trop ahead of Toast and advertisement.
        val permissions = TrackingPermissionsToStringFingerprint.classDef
        val deniedFields = if (DENIED_TRACKERS.all { name -> permissions.fields.any { it.name == name } }) {
            DENIED_TRACKERS
        } else {
            val labels = permissions.methods.single { it.name == "toString" && it.parameterTypes.isEmpty() }
                .implementation!!.instructions.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string
                }
            fun labelAt(property: String) = labels.indexOf(", $property=")
            val denied = DENIED_TRACKERS.drop(1).map(::labelAt)
            val kept = KEPT_TRACKERS.map(::labelAt)
            if ((denied + kept).any { it < 0 } || denied.max() > kept.min()) {
                throw PatchException("$PATCH: ${permissions.type} toString labels changed order: $labels")
            }
            DENIED_TRACKERS.mapIndexed { position, name -> permissions.dataClassField(PATCH, name, position) }
        }
        val constructor = permissions.methods.singleOrNull { method ->
            method.name == "<init>" && method.implementation != null &&
                method.parameterTypes.map(CharSequence::toString) == List(5) { "Z" }
        } ?: throw PatchException("$PATCH: ${permissions.type} has no single <init>(ZZZZZ)V")
        val implementation = constructor.implementation!!
        val p0 = implementation.registerCount - (constructor.parameterTypes.size + 1)
        val forced = deniedFields.joinToString("\n") { field ->
            val stores = implementation.instructions.filter { insn ->
                insn.opcode == Opcode.IPUT_BOOLEAN &&
                    ((insn as ReferenceInstruction).reference as FieldReference)
                        .let { it.definingClass == permissions.type && it.name == field }
            }
            val register = (stores.singleOrNull() as? TwoRegisterInstruction)?.registerA
                ?: throw PatchException("$PATCH: expected one iput-boolean of $field, found ${stores.size}")
            // p1..p5 are the five booleans; p0 is `this`.
            val parameter = register - p0
            if (parameter !in 1..5) {
                throw PatchException("$PATCH: $field is stored from v$register, not a parameter (p0 = v$p0)")
            }
            // const/4 takes a 4-bit register (rule 11); const/16 takes eight bits.
            "${if (register < 16) "const/4" else "const/16"} p$parameter, 0x0"
        }
        constructor.addInstructionsChecked(0, forced)

        // 3. App monitoring stays off.
        AppMonConfigToStringFingerprint.classDef.forceGettersFalse(PATCH, listOf("isAppMonEnabled"))

        // 4. Sentry is never started (auto-init is already off in the manifest): the crash config
        // is built with isCrashTrackingAllowedByUser = false, so MailApplication.onCreate takes its
        // own "Sentry is disabled by config" branch. Reports and breadcrumbs then go to Sentry's
        // no-op hub. The register is read from the iput-boolean that stores the field (renamed
        // since 9.23.4; it is the first property, the one the matched toString prefix names).
        val crashConfig = CrashTrackingConfigToStringFingerprint.classDef
        val crashField = crashConfig.dataClassField(PATCH, CRASH_ALLOWED, 0)
        val crashConstructors = crashConfig.methods.filter { method ->
            method.name == "<init>" && method.implementation != null &&
                method.implementation!!.instructions.any { it.storesBooleanField(crashConfig.type, crashField) }
        }
        val crashConstructor = crashConstructors.singleOrNull()
            ?: throw PatchException("$PATCH: expected one ${crashConfig.type} <init> storing $CRASH_ALLOWED, found ${crashConstructors.size}")
        val crashImplementation = crashConstructor.implementation!!
        val crashP0 = crashImplementation.registerCount - (crashConstructor.parameterTypes.size + 1)
        val allowedRegister = crashImplementation.instructions
            .single { it.storesBooleanField(crashConfig.type, crashField) }
            .let { (it as TwoRegisterInstruction).registerA }
        if (allowedRegister - crashP0 !in 1..crashConstructor.parameterTypes.size) {
            throw PatchException("$PATCH: $CRASH_ALLOWED is stored from v$allowedRegister, not a parameter (p0 = v$crashP0)")
        }
        crashConstructor.addInstructionsChecked(
            0,
            "${if (allowedRegister < 16) "const/4" else "const/16"} p${allowedRegister - crashP0}, 0x0",
        )
    }
}
