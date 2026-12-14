package app.template.patches.shared.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Bugsnag (com.bugsnag.android) sends every payload - crash and error events, sessions and the
// startup crash check - through one method of its DefaultDelivery: deliver(url, payloadId?,
// headers, body), which tags the thread with TrafficStats, opens the HttpURLConnection and maps
// the response code to the DeliveryStatus enum (DELIVERED / UNDELIVERED / FAILURE). R8 renames
// the class (com.bugsnag.android.a in TV 2 Nyheder) and the enum, so the method is found by its
// package, its (String, String, Map, byte[]) shape, the TrafficStats tag and the enum it returns.
// The enum constants keep their names.

private const val BUGSNAG_PACKAGE = "Lcom/bugsnag/android/"

/**
 * Makes Bugsnag's HTTP delivery return DeliveryStatus.DELIVERED at once. The SDK still starts and
 * every Bugsnag call the app makes keeps working (the app reads the client after startup, so the
 * client must exist), but nothing is sent and queued reports are dropped instead of retried.
 * Fails loudly when the method is missing or not unique.
 */
fun BytecodePatchContext.disableBugsnagDelivery() {
    val candidates = mutableListOf<Pair<String, String>>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(BUGSNAG_PACKAGE)) return@classDefForEach
        classDef.methods.forEach { method ->
            val params = method.parameterTypes.map(CharSequence::toString)
            val tagsTraffic = method.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                insn.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == "Landroid/net/TrafficStats;" &&
                    ref.name == "setThreadStatsTag"
            } == true
            if (params == listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;", "[B") &&
                method.returnType.startsWith("L") && AccessFlags.STATIC.isSet(method.accessFlags).not() && tagsTraffic
            ) {
                candidates += classDef.type to method.returnType
            }
        }
    }
    val (deliveryType, statusType) = candidates.singleOrNull()
        ?: throw PatchException("Bugsnag delivery: expected one deliver(String, String, Map, byte[]), found $candidates")
    val delivered = classDefBy(statusType).fields.singleOrNull {
        it.name == "DELIVERED" && it.type == statusType && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("Bugsnag delivery: $statusType has no DELIVERED constant")
    val deliver = mutableClassDefBy(deliveryType).methods.singleOrNull { method ->
        method.returnType == statusType &&
            method.parameterTypes.map(CharSequence::toString) ==
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;", "[B")
    } ?: throw PatchException("Bugsnag delivery: $deliveryType lost its deliver method")
    if (deliver.implementation!!.registerCount < 1) throw PatchException("Bugsnag delivery: empty frame")
    deliver.addInstructionsChecked(
        0,
        """
            sget-object v0, $statusType->${delivered.name}:$statusType
            return-object v0
        """,
    )
}
