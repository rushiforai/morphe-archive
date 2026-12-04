package app.privacy.patches.vpn

import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.ReferenceUtil

internal data class OzonScopedTelemetryFingerprint(
    val descriptor: String,
    val instructionCount: Int,
    val hashes: Set<String>,
    val serializer: AppInterfaceFingerprint,
    val scopedCallIndex: Int,
)

private const val PAIR_CONSTRUCTOR = "Lkotlin/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V"

/** Planning is read-only. The full body pins the interface source and header sink. */
internal fun Method.prepareOzonScopedTelemetryEdit(spec: OzonScopedTelemetryFingerprint): Pair<Int, Int> {
    require(ReferenceUtil.getMethodDescriptor(this) == spec.descriptor) { "Ozon header method identity changed" }
    require(appInterfaceHash(0, spec.instructionCount - 1) in spec.hashes) {
        "Ozon x-ad-params fingerprint changed; refusing an unverified build"
    }
    val code = instructionsOrNull!!.toList()
    val callIndex = spec.scopedCallIndex
    val key = code[callIndex - 1]
    require(key.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
        ((key as? ReferenceInstruction)?.reference as? StringReference)?.string == "scoped") {
        "Ozon interface telemetry key changed"
    }
    val call = code[callIndex]
    require(call.opcode == Opcode.INVOKE_STATIC &&
        (call as? ReferenceInstruction)?.reference?.let { ReferenceUtil.getReferenceString(it) } == spec.serializer.descriptor &&
        call.invokeRegisters().size == 1) {
        "Ozon interface serializer call changed"
    }
    val result = code[callIndex + 1] as? OneRegisterInstruction
    require(result?.opcode == Opcode.MOVE_RESULT_OBJECT) { "Ozon interface serializer lost its object result" }
    val pair = code[callIndex + 2]
    require(pair.opcode == Opcode.NEW_INSTANCE &&
        (pair as? ReferenceInstruction)?.reference?.let { ReferenceUtil.getReferenceString(it) } == "Lkotlin/Pair;") {
        "Ozon interface telemetry pair allocation changed"
    }
    val constructor = code[callIndex + 3]
    require(constructor.opcode == Opcode.INVOKE_DIRECT &&
        (constructor as? ReferenceInstruction)?.reference?.let { ReferenceUtil.getReferenceString(it) } == PAIR_CONSTRUCTOR &&
        constructor.invokeRegisters() == listOf(
            (pair as OneRegisterInstruction).registerA,
            (key as OneRegisterInstruction).registerA,
            result!!.registerA,
        )) { "Ozon interface result no longer flows directly to the scoped pair" }
    return (callIndex + 1) to result!!.registerA
}

private val ozonScoped1945 = OzonScopedTelemetryFingerprint(
    "Lpg3/d;->a()Lkotlin/Pair;", 184,
    setOf(
        "40b0489030e0c740be289a8c6ad48e1cdb195ec6e38b61b7cd0fdfeaf29cb425",
        // Exactly the same complete body after Spoof VPN status wraps its two
        // NetworkCapabilities calls. No other body variation is accepted.
        "cb08899b49063596a6dccf1f1bc1c364b6e04224aa78d76c3ccac2875b6f9945",
    ),
    AppInterfaceFingerprint(
        "Lpg3/d;->b(Ljava/util/List;)Ljava/lang/String;", 0, 18,
        "1ebeee4687c2b71d7b0dde365457c8db0459832cd98f42379a058b0b97fad6fc",
    ),
    scopedCallIndex = 117,
)

private val ozonBankScoped1945 = OzonScopedTelemetryFingerprint(
    "Lru/cbdc/u6;->a()Lkotlin/Pair;", 186,
    setOf(
        "b77f67ff59423e2fd58cdaa12e97ecf9ca7c1409faa22eba61e73d91ed685b1d",
        "4338bad361a1fdee93f080e6c5ae909702f5c76e1234a009dc67d60e85ee5879",
    ),
    AppInterfaceFingerprint(
        "Lru/cbdc/u6;->b(Ljava/util/List;)Ljava/lang/String;", 0, 18,
        "86873d299e8eeef492e603911fd662cdfb36a3ae624466d6da0a6c871a1930d7",
    ),
    scopedCallIndex = 118,
)

/**
 * Both original serializers return null for an empty interface-name list. Keep
 * their execution and exceptions, then use precisely that original representation
 * only for Pair("scoped", value) in the fingerprinted x-ad-params header builder.
 * The same serializer's DNS call, proxy fields and every network API stay intact.
 * No runtime helper, new register or branch is needed.
 */
@Suppress("unused")
val maskOzonScopedInterfaceTelemetryPatch = bytecodePatch(
    name = "Mask Ozon scoped interface telemetry",
    description = "Uses the original empty-list value for the scoped interface-name field of x-ad-params in " +
        "Ozon and Ozon Bank 19.45.0. Preserves enumeration, getters, exceptions, DNS and proxy values. " +
        "Requires exact method fingerprints; experimental until device and server testing.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "ru.ozon.app.android", name = "Ozon", targets = listOf(
            AppTarget(version = "19.45.0", versionCode = 2733, minSdk = 26, isExperimental = true),
        )),
        Compatibility(packageName = "ru.ozon.fintech.finance", name = "Ozon Bank", targets = listOf(
            AppTarget(version = "19.45.0", versionCode = 16030356, minSdk = 26, isExperimental = true),
        )),
    )
    execute {
        val (versionCode, spec) = when (packageMetadata.packageName) {
            "ru.ozon.app.android" -> "2733" to ozonScoped1945
            "ru.ozon.fintech.finance" -> "16030356" to ozonBankScoped1945
            else -> throw PatchException("Unsupported Ozon scoped telemetry package")
        }
        require(packageMetadata.versionName == "19.45.0" && packageMetadata.versionCode == versionCode) {
            "Unsupported Ozon scoped telemetry version"
        }
        val classDef = classDefByOrNull(spec.descriptor.substringBefore("->"))
            ?: throw PatchException("Ozon header class is missing")
        fun original(descriptor: String) = classDef.methods.singleOrNull {
            ReferenceUtil.getMethodDescriptor(it) == descriptor
        } ?: throw PatchException("Ozon telemetry method is missing or ambiguous: $descriptor")

        // Verify both complete methods before requesting any mutable class.
        original(spec.serializer.descriptor).prepareAppInterfaceEdits(spec.serializer)
        val (index, register) = original(spec.descriptor).prepareOzonScopedTelemetryEdit(spec)
        val method = mutableClassDefBy(classDef).methods.single {
            ReferenceUtil.getMethodDescriptor(it) == spec.descriptor
        }
        method.replaceInstruction(index, intConstant(register))
        println("Mask Ozon scoped interface telemetry: masked one fingerprinted scoped value")
    }
}
