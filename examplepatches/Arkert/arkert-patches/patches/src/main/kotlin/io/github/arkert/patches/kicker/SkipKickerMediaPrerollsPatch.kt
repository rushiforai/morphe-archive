package io.github.arkert.patches.kicker

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// H() builds kicker's Google VAST ad URL for video playback.
private object VideoVastUrlFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/google/ad/KGoogleAdManager;",
    name = "H",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;"
    )
)

// x() builds an audio advertisement VAST URL.
private object AudioVastUrlFingerprint : Fingerprint(
    definingClass = "Lcom/tickaroo/kicker/ads/KAbsAdManager;",
    name = "x",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;")
)

@Suppress("unused")
val skipKickerMediaPrerollsPatch = patch(
    name = "Skip Kicker Media Prerolls",
    description = "Skips video and audio ad tags for kicker 7.15.2.",
    default = true
) {
    compatibleWith(kickerCompatibility)

    execute {
        // Keep the behavior of kicker's built-in KAdManagerNoAds:
        // a null ad-tag means no ads. Returning "" makes some players try
        // to load an invalid ad URI and may abort content playback.
        // Both target methods have local register v0; no extra registers needed.
        val noAdUrl = """
            const/4 v0, 0x0
            return-object v0
        """.trimIndent()
        VideoVastUrlFingerprint.method.addInstructions(0, noAdUrl)
        AudioVastUrlFingerprint.method.addInstructions(0, noAdUrl)
    }
}
