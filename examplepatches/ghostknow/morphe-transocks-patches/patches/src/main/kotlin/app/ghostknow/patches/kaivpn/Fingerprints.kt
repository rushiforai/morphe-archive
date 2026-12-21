package app.ghostknow.patches.kaivpn

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Kai VPN (com.virtupn.kai) is obfuscated with R8: most of the app's own classes
 * have short names (rd3, j20, l03, eh6, n4, k3, g10, ...) and even the method
 * names of bundled libraries are renamed. The fingerprints below therefore locate
 * methods by stable string constants and instruction shapes instead of class
 * names, so they survive re-obfuscation between app releases.
 */

/**
 * The per-session time-limit check (the `b()` method of the app's utility class,
 * `rd3` in 26.10.3): a static void no-arg method that reads the system clock,
 * reads the last successful-connection timestamp and the earned-time setting
 * through MMKV, compares them, and stops the VPN service with the "sys" reason
 * when the session time is up ("Your time is up" notification).
 *
 * Matched by: static + void + no parameters + the "sys" string constant +
 * a `System.currentTimeMillis` call + a `stopVService` call. Only this method
 * combines all of those.
 */
internal object UnlimitedTimeFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("sys"),
    custom = { method, _ ->
        val instructions = method.instructionsOrNull?.toList()
        if (instructions == null) {
            false
        } else {
            val hasCurrentTimeMillis = instructions.any { instruction ->
                instruction is ReferenceInstruction &&
                    instruction.reference is MethodReference &&
                    (instruction.reference as MethodReference).let { reference ->
                        reference.definingClass == "Ljava/lang/System;" &&
                            reference.name == "currentTimeMillis"
                    }
            }
            val hasStopVService = instructions.any { instruction ->
                instruction is ReferenceInstruction &&
                    instruction.reference is MethodReference &&
                    (instruction.reference as MethodReference).name == "stopVService"
            }
            hasCurrentTimeMillis && hasStopVService
        }
    },
)

/**
 * The PairIP license-check entry point — the same library and method as in
 * VPN Cat Master. `checkLicense(Landroid/content/Context;)V` runs the local
 * installer check (the installing package must be com.android.vending) and then
 * verifies the license against the Google Play licensing service; any re-signed
 * build (including Morphe-patched ones) trips both checks and ends with a
 * paywall or `System.exit(0)`.
 */
internal object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
