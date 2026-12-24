package app.x70ny0.patches.tvi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val WEB_PATCHER = "Lapp/x70ny0/extension/tvi/WebPatcher;"
private const val PRELOAD_RESOURCE = "tvi/preload.js"

// The app shows TVI's own page, which pulls the web app bundle from TVI's server. The WebPatcher
// extension answers the WebView's requests for both itself: The page is downloaded and gets the
// preload script added, the bundle is downloaded, edited and passed on. See WebPatcher and
// WebAppPatches.
//
// preload.js lives in this repo's resources and is copied into the extension here, as the string
// its preloadScript() method returns.
@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Opens straight to the home screen with no consent prompt and no account: A local profile on the device, no region or rights blocks, no ads or pre-rolls, and favorites and continue watching kept on the device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TVI_TV)

    // Ads and tracking are installed first so the web app interceptor stays first in the
    // WebView request chain, as it was before the patches were renamed.
    dependsOn(removeAdsAndTrackingPatch)

    extendWith(EXTENSION)

    execute {
        val preload = object {}.javaClass.classLoader.getResourceAsStream(PRELOAD_RESOURCE)
            ?.use { it.readBytes().toString(Charsets.UTF_8) }
            ?: throw PatchException("Missing patch resource $PRELOAD_RESOURCE")

        // preloadScript() returns the script. Built as an instruction, not as smali text, so the
        // script needs no escaping.
        Fingerprint(
            definingClass = WEB_PATCHER,
            name = "preloadScript",
            returnType = "Ljava/lang/String;",
            parameters = listOf(),
        ).method.apply {
            addInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(preload)))
            addInstruction(1, "return-object v0")
        }

        // Every WebView request is offered to the extension first. The method has no locals, so
        // p1 (the WebView, not used by the original code) takes the result.
        Fingerprint(
            definingClass = WEB_VIEW_CLIENT,
            name = "shouldInterceptRequest",
            returnType = WEB_RESPONSE,
            parameters = listOf(WEB_VIEW, WEB_REQUEST),
        ).method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1, p2}, $WEB_PATCHER->intercept($WEB_VIEW$WEB_REQUEST)$WEB_RESPONSE
                    move-result-object p1
                    if-eqz p1, :original
                    return-object p1
                """.trimIndent(),
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}
