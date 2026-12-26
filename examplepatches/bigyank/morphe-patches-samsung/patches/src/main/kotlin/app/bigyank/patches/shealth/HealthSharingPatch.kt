package app.bigyank.patches.shealth

import app.bigyank.patches.shared.Constants.COMPATIBILITY_SHEALTH
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Logged by each copy of `HsCommonUtils.isHealthSharingAvailable` when the
 * maker is not Samsung. R8 copies the check into the sharing screens, so the
 * log line anchors every copy while the names stay obfuscated.
 */
private const val NOT_SAMSUNG_DEVICE = "isHealthSharingAvailable: Not Samsung Device"

/**
 * The deep-link check (`HsFrameworkHService.onCheck`) takes one: it decides
 * whether sharing and invitation links open. Its presence pins the gate set.
 */
private const val DEEP_LINK_INTENT = "Lcom/samsung/android/app/shealth/deeplink/DeepLinkIntent;"

/**
 * Open Health data sharing on non-Samsung phones.
 *
 * Each sharing screen asks the app-wide device-maker check and only shows the
 * sharing tile / deep link when it answers Samsung. The patch rewrites just
 * those results (the call stays — it only reads `Build.MANUFACTURER`): the
 * app-wide check is untouched, so nothing else changes and nothing tells
 * Samsung's servers the phone is a Samsung. The Samsung-account country check
 * stays, so server-side rules still apply.
 *
 * Ported from bearinmindcat/morphe-patches (`HealthSharingPatch.kt`, GPLv3),
 * measured there as 3 sharing checks / 5 maker calls on 7.1.3.001 and
 * 7.00.6.011 (same counts on 7.1.4.003). On Samsung phones this is a no-op
 * (the check already passes); a build without the log-line anchor no-ops the
 * whole patch.
 *
 * Fails soft, unlike the login and Knox stubs: this is a convenience feature
 * bundled default-on with patches people cannot do without, so a gate whose
 * shape drifted on a new build is skipped and logged rather than failing the
 * run. `scripts/verify_patched.py` reports such a skip as a failed check.
 */
@Suppress("unused")
val enableHealthDataSharingPatch = patch(
    name = "Health data sharing on non-Samsung phones",
    description = "Lets Health data sharing open on non-Samsung phones: the sharing screens' " +
        "device-maker checks read as Samsung while every other maker check is untouched, and " +
        "Samsung's country check stays. No-op on Samsung phones and on builds where the sharing " +
        "checks are absent or shaped differently.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHEALTH)

    execute {
        forceHealthSharingMakerChecks()
    }
}

private val LOG = java.util.logging.Logger.getLogger("SamsungHealth")

internal fun forceHealthSharingMakerChecks() {
    // The sharing checks, found by their log line. R8 copied the check into
    // three places (deep-link check, My Page tile, sharing set-up); their
    // names are obfuscated, the log line is not.
    val gates = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.filter { it.stringConstants().contains(NOT_SAMSUNG_DEVICE) }.forEach {
            gates += classDef.type to it
        }
    }
    if (gates.isEmpty()) {
        LOG.info("Health sharing: no sharing checks found — patch no-ops on this build")
        return
    }
    if (gates.none { (_, method) -> DEEP_LINK_INTENT in method.parameterTypes }) {
        LOG.warning("Health sharing: no sharing check takes the DeepLinkIntent — the gate set changed on this build")
    }

    var forced = 0
    val skipped = mutableListOf<String>()
    for ((type, gate) in gates) {
        // Plan on the immutable body first; mutate only once every call site checks out.
        val instructions = gate.implementation?.instructions?.toList()
        if (instructions == null) {
            skipped += "$type->${gate.name}: no body"
            continue
        }
        val callSites = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_STATIC &&
                isMakerCheck((instruction as ReferenceInstruction).reference as MethodReference)
        }.map { it.index }
        if (callSites.isEmpty()) {
            skipped += "$type->${gate.name}: no device-maker check"
            continue
        }
        // The call's `move-result` is what gets replaced. `const/16` addresses v0–v255 only.
        val replacements = callSites.mapNotNull { index ->
            val result = instructions.getOrNull(index + 1)
            val register = (result as? OneRegisterInstruction)?.registerA
            if (result?.opcode != Opcode.MOVE_RESULT || register == null || register > 0xFF) {
                null
            } else {
                index + 1 to register
            }
        }
        if (replacements.size != callSites.size) {
            skipped += "$type->${gate.name}: a maker check is not followed by a usable result"
            continue
        }
        val mutableMethod = mutableClassDefBy(type).methods.firstOrNull {
            it.name == gate.name && it.returnType == gate.returnType &&
                it.parameterTypes.map(CharSequence::toString) == gate.parameterTypes.map(CharSequence::toString)
        }
        if (mutableMethod == null) {
            skipped += "$type->${gate.name}: not found in the mutable class"
            continue
        }
        // The call stays (it only reads Build.MANUFACTURER); its result reads as "Samsung" here only.
        replacements.forEach { (index, register) ->
            mutableMethod.replaceInstruction(index, "const/16 v$register, 0x1")
        }
        forced += replacements.size
    }
    val skippedNote = if (skipped.isEmpty()) "" else "; skipped: ${skipped.joinToString()}"
    LOG.info("Health sharing: $forced maker checks forced in ${gates.size - skipped.size} sharing checks$skippedNote")
}

/** The app-wide maker check, by its shape: a static `()Z` reading `Build.MANUFACTURER` and the string "samsung". */
private fun isMakerCheck(reference: MethodReference): Boolean {
    val classDef: ClassDef = classDefByOrNull(reference.definingClass) ?: return false
    val method = classDef.methods.firstOrNull {
        it.name == reference.name && it.returnType == "Z" && it.parameterTypes.isEmpty() &&
            AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return false
    return readsSamsungManufacturer(method)
}

private fun readsSamsungManufacturer(method: Method): Boolean {
    val impl = method.implementation ?: return false
    val readsManufacturer = impl.instructions.any { instruction ->
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        instruction.opcode == Opcode.SGET_OBJECT && field != null &&
            field.definingClass == "Landroid/os/Build;" && field.name == "MANUFACTURER"
    }
    return readsManufacturer && "samsung" in method.stringConstants()
}
