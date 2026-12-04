package app.ru_apps.yandex.maps

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.privacy.patches.vpn.appInterfaceHash
import app.shared.intConstant
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.util.ReferenceUtil

internal data class MapsAdMethodGuard(
    val descriptor: String,
    val size: Int,
    val sha256: String,
    val lastCodeIndex: Int = size - 1,
    val switchElements: List<Pair<Int, Int>> = emptyList(),
)

internal fun Method.requireMapsAdMethod(spec: MapsAdMethodGuard) {
    require(ReferenceUtil.getMethodDescriptor(this) == spec.descriptor) { "Maps ad method identity changed" }
    val code = implementation?.instructions?.toList() ?: throw PatchException("Maps ad method has no code")
    require(code.size == spec.size) { "Maps ad method size changed" }
    require(appInterfaceHash(0, spec.lastCodeIndex) == spec.sha256) {
        "Maps ad fingerprint changed for ${spec.descriptor}; refusing an unverified build"
    }
    if (spec.switchElements.isNotEmpty()) {
        // The entire executable multiplexer is fingerprinted, not just its ad
        // branch. Its final switch payload is checked separately because the
        // canonical helper deliberately rejects payloads in the code range.
        require(spec.lastCodeIndex == code.lastIndex - 1) { "Unchecked Maps multiplexer instructions" }
        val payload = code.last() as? SwitchPayload
        require(payload != null && payload.opcode == Opcode.PACKED_SWITCH_PAYLOAD &&
            payload.switchElements.map { it.key to it.offset } == spec.switchElements) {
            "Maps multiplexer switch targets changed"
        }
    } else {
        require(spec.lastCodeIndex == code.lastIndex) { "Incomplete Maps method fingerprint" }
    }
}

private val sourceGuards = listOf(
    // Pin the experiment registry as well as the getter code: p2/t2/I7 must
    // still identify ordinary disable flags, not another feature or entitlement.
    MapsAdMethodGuard("Lbp80;-><clinit>()V", 3737,
        "4a483601c463c90642a4ce1f70782dec4237f613a56db7a27883788874404f33"),
    MapsAdMethodGuard("Lbp80;->p2()Lyi80;", 2,
        "b2a76e864951015cc82e8f7808817cd7c809d02fbc12ede360684eb8620ca9a3"),
    MapsAdMethodGuard("Lbp80;->t2()Lyi80;", 2,
        "7ad8c627e44ce83dea379df3ac50a3c6d3d6c1a827f09a91725cd0d42d0841c5"),
    MapsAdMethodGuard("Lbp80;->I7()Lyi80;", 2,
        "da067dabf4cb074e06107d40ce3e3e722a7c06e2874629e3c3a29d7594a927a8"),
)

private val mapsDisableGates = listOf(
    MapsAdMethodGuard("Lu1c;->c()Z", 12,
        "79853528be53dc2ce7526a3aaa51db36d26cd00be27d4bc3de1b6902fe2d7690") to 10,
    MapsAdMethodGuard("Lkz0;->a()Z", 53,
        "7c5fa5715a4f9a68a3c53ad9906d8c76f2a9db2e2c7dc72061c8c2da65d73934") to 47,
    MapsAdMethodGuard("Lh11;->invoke()Ljava/lang/Object;", 588,
        "adf0a90b02df00fba531d36f51f3d81c447f1c6dc908be8ccab8c2f188f80729",
        lastCodeIndex = 586,
        switchElements = listOf(0 to 220, 1 to 196, 2 to 172, 3 to 148, 4 to 79, 5 to 73)) to 126,
)

@Suppress("unused")
val disableYandexMapsAdvertLayersPatch = bytecodePatch(
    name = "Disable Yandex Maps advert layers",
    description = "Enables three verified ordinary disable flags in Maps 31.1.5: advert layer, " +
        "search ad icons and POI ad auction configuration. Preserves native layer setup and unrelated " +
        "multiplexer branches. Does not cover every banner format or change subscription entitlements. Experimental.",
    default = false,
) {
    compatibleWith(Compatibility(
        packageName = "ru.yandex.yandexmaps", name = "Yandex Maps",
        targets = listOf(AppTarget(version = "31.1.5", versionCode = 739740290, minSdk = 26, isExperimental = true)),
    ))
    execute {
        require(packageMetadata.packageName == "ru.yandex.yandexmaps" &&
            packageMetadata.versionName == "31.1.5" && packageMetadata.versionCode == "739740290") {
            "Unsupported Maps version for the verified advert-layer profile"
        }
        fun findMethod(spec: MapsAdMethodGuard): Method {
            val clazz = classDefByOrNull(spec.descriptor.substringBefore("->"))
                ?: throw PatchException("Maps ad configuration class is missing")
            return clazz.methods.singleOrNull { ReferenceUtil.getMethodDescriptor(it) == spec.descriptor }
                ?: throw PatchException("Maps ad configuration method is missing or ambiguous")
        }
        sourceGuards.forEach { guard -> findMethod(guard).requireMapsAdMethod(guard) }
        val prepared = mapsDisableGates.map { (guard, index) ->
            val method = findMethod(guard)
            method.requireMapsAdMethod(guard)
            val code = method.implementation!!.instructions.toList()
            require(code[index].opcode == Opcode.MOVE_RESULT &&
                (code[index - 1] as? ReferenceInstruction)?.reference?.let { ReferenceUtil.getReferenceString(it) } ==
                "Ljava/lang/Boolean;->booleanValue()Z") { "Maps disable-flag result changed" }
            Triple(method, index, (code[index] as OneRegisterInstruction).registerA)
        }
        prepared.forEach { (original, index, register) ->
            val method = mutableClassDefBy(classDefByOrNull(original.definingClass)!!).methods.single {
                ReferenceUtil.getMethodDescriptor(it) == ReferenceUtil.getMethodDescriptor(original)
            }
            method.replaceInstruction(index, intConstant(register, 1))
        }
        println("Disable Yandex Maps advert layers: enabled 3 verified disable decisions")
    }
}
