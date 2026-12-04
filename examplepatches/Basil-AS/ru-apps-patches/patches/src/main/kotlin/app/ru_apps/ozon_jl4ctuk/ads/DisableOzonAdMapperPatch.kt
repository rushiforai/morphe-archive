package app.ru_apps.ozon_jl4ctuk.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.privacy.patches.vpn.appInterfaceHash
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.util.ReferenceUtil

private data class AdMapperFingerprint(val descriptor: String, val instructionCount: Int, val sha256: String, val returns: Int)

private val adMappers1945 = listOf(
    AdMapperFingerprint(
        "Lru/ozon/app/android/ads/widgets/advBanner/v4/presentation/plain/AdvBannerV4PlainViewMapper;->canMap(Ljava/lang/Object;)Z",
        20, "fbebe839607dd4db8874e6525cfb98bedf7bf1b33a5df66d38d3c8addbcf4c14", 2,
    ),
    AdMapperFingerprint(
        "Lru/ozon/app/android/ads/widgets/advBanner/v4/presentation/plain/single/AdvBannerV4PlainSingleViewMapper;->canMap(Ljava/lang/Object;)Z",
        20, "57e388bfccfa8f7b81c8a71872b9e56a2ba1d45efee18c04eca697c3da4e20d4", 2,
    ),
    AdMapperFingerprint(
        "Lru/ozon/app/android/ads/widgets/advPageStay/presentation/AdvPageStayViewMapper;->canMap(Ljava/lang/Object;)Z",
        2, "b7e01812f14b5c4212cd77c64ec90b280595f3311ed7fbc4864f54abee347028", 1,
    ),
    AdMapperFingerprint(
        "Lru/ozon/app/android/ads/widgets/advVideoBannerV2/data/AdvVideoBannerV2NewViewMapper;->canMap(Ljava/lang/Object;)Z",
        11, "f3d142252c96e52e3106cea2a2e40951fad5dc27f38fc3ffaec7692510a5f224", 2,
    ),
)

/**
 * Source evidence: research/2026-12-02/ozon-ad-mappers.json.
 * Keep each DTO getter/type check and its exceptions, then decline only these
 * four advertising mappers. Replacing RETURN in-place keeps incoming branch
 * labels on the forced value. No register allocation, callback, checkout/payment
 * builder, shared layout mapper or Application initialization is changed.
 */
@Suppress("unused")
val disableOzon1945AdMappersPatch = bytecodePatch(
    name = "Disable Ozon 19.45 ad mappers",
    description = "Declines four fingerprinted banner, page-stay and video advertising mappers in Ozon 19.45.0 (2733). " +
        "Preserves their original evaluation and fails if the bytecode changes. Experimental; device validation required.",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "ru.ozon.app.android", name = "Ozon", targets = listOf(
            AppTarget(version = "19.45.0", versionCode = 2733, minSdk = 26, isExperimental = true),
        )),
    )
    execute {
        require(packageMetadata.packageName == "ru.ozon.app.android" &&
            packageMetadata.versionName == "19.45.0" && packageMetadata.versionCode == "2733") {
            "Unsupported Ozon build for fingerprinted ad mappers"
        }
        // Validate the entire profile before mutating any method.
        val prepared = adMappers1945.map { spec ->
            val classDef = classDefByOrNull(spec.descriptor.substringBefore("->"))
                ?: throw PatchException("Ozon ad mapper class is missing")
            val method = classDef.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == spec.descriptor }
                ?: throw PatchException("Ozon ad mapper method is missing or ambiguous")
            require(method.appInterfaceHash(0, spec.instructionCount - 1) == spec.sha256) {
                "Ozon ad mapper fingerprint changed: ${spec.descriptor}"
            }
            val returns = method.instructionsOrNull!!.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.RETURN) index to (instruction as OneRegisterInstruction).registerA else null
            }.toList()
            require(returns.size == spec.returns) { "Ozon ad mapper return count changed" }
            Triple(classDef, method, returns)
        }
        prepared.forEach { (classDef, original, returns) ->
            val method = mutableClassDefBy(classDef).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == ReferenceUtil.getMethodDescriptor(original)
            }
            returns.sortedByDescending { it.first }.forEach { (index, register) ->
                method.replaceInstruction(index, intConstant(register))
                method.addInstructions(index + 1, "return v$register")
            }
        }
        println("Disable Ozon 19.45 ad mappers: declined 4 exact predicates (7 return sites)")
    }
}
