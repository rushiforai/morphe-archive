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
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import com.android.tools.smali.dexlib2.util.ReferenceUtil
import java.security.MessageDigest

internal data class AppInterfaceFingerprint(
    val descriptor: String,
    val first: Int,
    val last: Int,
    val sha256: String,
    val comparison: String = "",
    val callIndices: List<Int> = emptyList(),
    val trueResultIndices: List<Int> = emptyList(),
)

/**
 * Versioned canonical format: full method identity/register/instruction counts,
 * every selected instruction operand and branch target, and all try/handler
 * boundaries. Branches use instruction indices, independent of DEX pool ordering.
 * The large T-Bank multiplexer pins its complete VPN branch; unrelated branches
 * may receive the separately validated NetworkCapabilities wrapper edits.
 */
internal fun Method.appInterfaceCanonical(first: Int, last: Int): String {
    val impl = implementation ?: throw PatchException("VPN interface method has no code")
    val code = impl.instructions.toList()
    require(first >= 0 && last >= first && last < code.size) { "VPN fingerprint scope changed" }
    val addresses = IntArray(code.size + 1)
    code.indices.forEach { addresses[it + 1] = addresses[it] + code[it].codeUnits }
    fun position(address: Int): Int = addresses.binarySearch(address).also {
        require(it >= 0) { "VPN fingerprint has a non-instruction branch boundary" }
    }
    return buildString {
        append(ReferenceUtil.getMethodDescriptor(this@appInterfaceCanonical)).append('\n')
        append("$accessFlags:${impl.registerCount}:${code.size}\n")
        for (index in first..last) {
            val ins = code[index]
            require(ins !is SwitchPayload && ins !is ArrayPayload && ins !is DualReferenceInstruction) {
                "Unsupported operand in VPN fingerprint scope"
            }
            val registers = when (ins) {
                is FiveRegisterInstruction, is RegisterRangeInstruction -> ins.invokeRegisters()
                is ThreeRegisterInstruction -> listOf(ins.registerA, ins.registerB, ins.registerC)
                is TwoRegisterInstruction -> listOf(ins.registerA, ins.registerB)
                is OneRegisterInstruction -> listOf(ins.registerA)
                else -> emptyList()
            }.joinToString(",")
            val literal = (ins as? WideLiteralInstruction)?.wideLiteral?.toString() ?: ""
            val reference = (ins as? ReferenceInstruction)?.let { ReferenceUtil.getReferenceString(it.reference) } ?: ""
            val destination = (ins as? OffsetInstruction)?.let { position(addresses[index] + it.codeOffset).toString() } ?: ""
            append("$index|${ins.opcode}|$registers|$literal|$reference|$destination\n")
        }
        impl.tryBlocks.forEach { block ->
            append("try|${position(block.startCodeAddress)}|${position(block.startCodeAddress + block.codeUnitCount)}|")
            block.exceptionHandlers.forEach { handler ->
                append("${handler.exceptionType}:${position(handler.handlerCodeAddress)},")
            }
            append('\n')
        }
    }
}

internal fun Method.appInterfaceHash(first: Int, last: Int): String =
    MessageDigest.getInstance("SHA-256").digest(appInterfaceCanonical(first, last).toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }

/** Validate every operand before returning an edit plan; this function never mutates code. */
internal fun Method.prepareAppInterfaceEdits(spec: AppInterfaceFingerprint): List<Pair<Int, Int>> {
    require(ReferenceUtil.getMethodDescriptor(this) == spec.descriptor) { "VPN interface method identity changed" }
    require(appInterfaceHash(spec.first, spec.last) == spec.sha256) {
        "VPN interface fingerprint changed for ${spec.descriptor}; refusing an unverified build"
    }
    val code = instructionsOrNull!!.toList()
    val actualCalls = (spec.first..spec.last).filter { index ->
        (code[index] as? ReferenceInstruction)?.reference?.let { ReferenceUtil.getReferenceString(it) } == spec.comparison
    }
    require(actualCalls == spec.callIndices) { "VPN comparison call count or signature changed" }
    val comparisonEdits = spec.callIndices.map { index ->
        require(code[index].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) {
            "Expected a static VPN name comparison"
        }
        val result = code.getOrNull(index + 1) as? OneRegisterInstruction
        require(result?.opcode == Opcode.MOVE_RESULT) { "VPN comparison lost its boolean result" }
        (index + 1) to result!!.registerA
    }
    val constantEdits = spec.trueResultIndices.map { index ->
        require(returnType == "Z" && index in spec.first..spec.last) {
            "Expected a boolean VPN detector result inside the fingerprint scope"
        }
        val instruction = code[index]
        require(instruction.opcode == Opcode.CONST_4 &&
            (instruction as? WideLiteralInstruction)?.wideLiteral == 1L) {
            "VPN detector true-result instruction changed"
        }
        index to (instruction as OneRegisterInstruction).registerA
    }
    return (comparisonEdits + constantEdits).also { edits ->
        require(edits.map { it.first }.distinct().size == edits.size) { "Overlapping VPN interface edits" }
    }
}

private val tbankMux = AppInterfaceFingerprint(
    "Lav/a;->a(Lsw/c;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;",
    1598, 1646, "120536d7d5435e391769563d0f16f6aa95dd8b8e3d0676ba841cc45124215304",
    "Lgh1/d0;->contains\$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z",
    listOf(1619, 1623, 1627),
)
private val tbankList = AppInterfaceFingerprint(
    "Lf1k/b;-><clinit>()V", 0, 10,
    "765aeb27a287a723e14d0f0873d8c2a5cf567f4bd3a164f59937890255891476",
)
private val tbankDetector = AppInterfaceFingerprint(
    "Lf1k/b;->a()Z", 0, 54,
    "3edce5d488616ff663e8578e64db323c5ba2de96e6b17b8fb08f928ecea7461c",
    "Lgh1/d0;->contains(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z", listOf(43),
)
private const val BEELINE_INTERFACE_CLASS = "Lru/beeline/common/connectreceiver/ConnectivityReceiver\$Companion;"
private val beelineDetector = AppInterfaceFingerprint(
    "$BEELINE_INTERFACE_CLASS->a()Z", 0, 58,
    "1feb0cdcad50978d2fbede43a1ddfc26b9afc8dea0e057a4ee97ade69baf22be",
    "Lkotlin/text/StringsKt;->a0(Ljava/lang/String;Ljava/lang/String;Z)Z", listOf(26, 33, 40, 47, 54),
)
private val zvooqDetector = AppInterfaceFingerprint(
    "Lcom/appsflyer/internal/AFi1sSDK;->getCurrencyIso4217Code()Z", 0, 33,
    "5d4431ce8972dbab66643e806c0a32248446e7f9d1052a471f0761dc263035d2",
    "Lkotlin/jvm/internal/Intrinsics;->d(Ljava/lang/Object;Ljava/lang/Object;)Z", listOf(26),
)
private val dgisAppsFlyerDetector = AppInterfaceFingerprint(
    "Lcom/appsflyer/internal/AFi1sSDK;->getCurrencyIso4217Code()Z", 0, 35,
    "f32cf260b918b514df185e8b6161cf84572f8ad2531795e47c840b7ad8b50fb5",
    "Lkotlin/jvm/internal/Intrinsics;->b(Ljava/lang/Object;Ljava/lang/Object;)Z", listOf(28),
)
private val dgisInterfaceCaller = AppInterfaceFingerprint(
    "Lru/dublgis/dgismobile/DeviceState;->hasVpnNetworkInterface()Z", 0, 35,
    "3856abb60a63ac99f9d197339dc96e5d865aae97e129ad5720425b9f76774de3",
)
private val dgisInterfaceName = AppInterfaceFingerprint(
    "Lru/dublgis/dgismobile/DeviceState;->isVpnInterfaceName(Ljava/lang/String;)Z", 0, 32,
    "8bd989cb43568dc5188b6cd897c66240abeac2aa7cdf714879b7433bec85533d",
    // All five proven tunnel-prefix matches return this one true constant.
    // Keep the original null/empty checks, string calls and branch labels.
    trueResultIndices = listOf(9),
)
private val ozonAppsFlyerDetector = AppInterfaceFingerprint(
    "Lcom/appsflyer/internal/AFi1wSDK;->valueOf()Z", 0, 37,
    "32b8f0251256ab515e60bbbe06a92a92cb0ce580f387beb614fd216c51c782b0",
    "Lkotlin/jvm/internal/Intrinsics;->d(Ljava/lang/Object;Ljava/lang/Object;)Z", listOf(29),
)
private val sberInterfaceDetector = AppInterfaceFingerprint(
    "Lnwl/a;->x()Z", 0, 9,
    "5e241182591ecc923ab68605341d54678dfd593246137fdd8dc3555cf4ebe144",
    // getByName("tun0"), isUp(), the null branch and the catch path all run
    // unchanged. Only the successful detector result becomes false.
    trueResultIndices = listOf(8),
)

@Suppress("unused")
val maskAppVpnInterfaceChecksPatch = bytecodePatch(
    name = "Mask app VPN interface checks",
    description = "Masks fingerprinted tunnel-name results in T-Bank 8.7.1, Beeline 5.52.5, Zvuk 4.121.0rs, " +
        "2GIS 7.32.0.641.22, Ozon 19.45.0 and Sberbank 17.15.0. " +
        "Preserves interface enumeration, getters, exceptions and unrelated multiplexer branches. " +
        "Fails on changed bytecode; experimental until device testing.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "com.idamob.tinkoff.android", name = "T-Bank",
            targets = listOf(AppTarget(version = "8.7.1", versionCode = 13463, minSdk = 29, isExperimental = true))),
        Compatibility(packageName = "ru.beeline.services", name = "Beeline",
            targets = listOf(AppTarget(version = "5.52.5", versionCode = 4419, minSdk = 26, isExperimental = true))),
        Compatibility(packageName = "com.zvooq.openplay", name = "Zvuk",
            targets = listOf(AppTarget(version = "4.121.0rs", versionCode = 512100181, minSdk = 28, isExperimental = true))),
        Compatibility(packageName = "ru.dublgis.dgismobile", name = "2GIS",
            targets = listOf(AppTarget(version = "7.32.0.641.22", versionCode = 282010641, minSdk = 28, isExperimental = true))),
        Compatibility(packageName = "ru.ozon.app.android", name = "Ozon",
            targets = listOf(AppTarget(version = "19.45.0", versionCode = 2733, minSdk = 26, isExperimental = true))),
        Compatibility(packageName = "ru.sberbankmobile", name = "Sberbank",
            targets = listOf(AppTarget(version = "17.15.0", versionCode = 2026062517, minSdk = 26, isExperimental = true))),
    )
    execute {
        // SDK class names can occur in several apps. Select by verified APK
        // identity, then require both the exact version and method fingerprints.
        val (version, code, specs) = when (packageMetadata.packageName) {
            "com.idamob.tinkoff.android" -> Triple("8.7.1", "13463", listOf(tbankList, tbankMux, tbankDetector))
            "ru.beeline.services" -> Triple("5.52.5", "4419", listOf(beelineDetector))
            "com.zvooq.openplay" -> Triple("4.121.0rs", "512100181", listOf(zvooqDetector))
            "ru.dublgis.dgismobile" -> Triple("7.32.0.641.22", "282010641",
                listOf(dgisInterfaceCaller, dgisInterfaceName, dgisAppsFlyerDetector))
            "ru.ozon.app.android" -> Triple("19.45.0", "2733", listOf(ozonAppsFlyerDetector))
            "ru.sberbankmobile" -> Triple("17.15.0", "2026062517", listOf(sberInterfaceDetector))
            else -> throw PatchException("Unsupported app VPN interface profile")
        }
        require(packageMetadata.versionName == version && packageMetadata.versionCode == code) {
            "Unsupported version for app VPN interface profile"
        }
        // Validate every method, including the static tunnel list, before any mutation.
        val prepared = specs.map { spec ->
            val classDef = classDefByOrNull(spec.descriptor.substringBefore("->"))
                ?: throw PatchException("VPN interface class is missing")
            val method = classDef.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == spec.descriptor }
                ?: throw PatchException("VPN interface method is missing or ambiguous")
            Triple(classDef, method, method.prepareAppInterfaceEdits(spec))
        }
        var count = 0
        prepared.forEach { (classDef, original, edits) ->
            if (edits.isEmpty()) return@forEach
            val method = mutableClassDefBy(classDef).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == ReferenceUtil.getMethodDescriptor(original)
            }
            edits.forEach { (index, register) -> method.replaceInstruction(index, intConstant(register)) }
            count += edits.size
        }
        println("Mask app VPN interface checks: patched $count fingerprinted detector results")
    }
}
