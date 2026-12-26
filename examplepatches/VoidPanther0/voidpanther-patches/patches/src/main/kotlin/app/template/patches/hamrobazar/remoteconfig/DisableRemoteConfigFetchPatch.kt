package app.template.patches.hamrobazar.remoteconfig

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val disableRemoteConfigFetchPatch = patch(
    name = "Disable Hamrobazar Firebase Remote Config fetch",
    description = "Short-circuits Firebase Remote Config network fetch so remote flags fall back to cached or default values.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        ConfigFetchHttpClientFetchFingerprint.method.addInstructions(
            0,
            """
                new-instance t0, Ljava/io/IOException;
                const-string t1, "Remote config fetch disabled"
                invoke-direct { t0, t1 }, Ljava/io/IOException;-><init>(Ljava/lang/String;)V
                throw t0
            """.trimIndent(),
        )
    }
}
