package app.v4n1x.patches.abrp.automotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP

private const val ANDROID_AUTO_SERVICE =
    "Lcom/margelo/nitro/swe/iternio/reactnativeautoplay/AndroidAutoService;"

/**
 * ABRP ships the Android Auto Car App Library. `CarAppBinder.onHandshakeCompleted` resolves
 * the caller through `HostValidator`, and the validator built by
 * `AndroidAutoService.createHostValidator()` only accepts the host certificates from the
 * allow-list (Google's projected host and automotive host). Any other car app host - a
 * third-party head unit or a self-built projection bridge - is rejected before a session
 * is created.
 *
 * `createHostValidator()` is in the app's own (non-obfuscated) service class, while the
 * validator class, its allow-all singleton field and its verdict method are R8-obfuscated
 * and change names between releases. Resolve the validator class from the method's return
 * type and return its ALLOW_ALL singleton, so no obfuscated name is hardcoded. The original
 * allow-list construction stays in place as unreachable code.
 */
@Suppress("unused")
val allowCustomAndroidAutoHostsPatch = bytecodePatch(
    name = "Allow custom Android Auto hosts",
    description = "Lets any car app host complete the Android Auto handshake instead of only Google's " +
        "allow-listed hosts, so ABRP also runs on third-party head units and projection bridges. " +
        "This relaxes a host-certificate check; enable it only when you use such a host.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ABRP)

    execute {
        val service = mutableClassDefBy(ANDROID_AUTO_SERVICE)
        val method = service.methods.singleOrNull { candidate ->
            candidate.name == "createHostValidator" && candidate.parameterTypes.isEmpty()
        } ?: error("ABRP Android Auto createHostValidator method not found")
        check(method.implementation != null) { "ABRP Android Auto createHostValidator has no implementation" }

        val validatorType = method.returnType
        val validator = mutableClassDefBy(validatorType)
        val allowAll = validator.staticFields.singleOrNull { field -> field.type == validatorType }
            ?: error("ABRP Android Auto host validator allow-all instance not found on $validatorType")

        method.addInstructions(
            0,
            """
                sget-object v0, $validatorType->${allowAll.name}:$validatorType
                return-object v0
            """.trimIndent(),
        )
    }
}
