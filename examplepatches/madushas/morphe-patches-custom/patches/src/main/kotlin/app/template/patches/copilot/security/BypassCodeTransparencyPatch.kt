package app.template.patches.copilot.security

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.patchLog

internal val copilotCodeTransparencyDigestCheck = Fingerprint(
    definingClass = "Landroidx/camera/camera2/internal/a0;",
    name = "L",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/zip/ZipFile;",
        "Ljava/util/zip/ZipEntry;",
        "Ljava/util/LinkedHashMap;",
        "Lcom/microsoft/intune/bundlevalidation/b;",
        "Ljava/util/EnumSet;",
    ),
)

/**
 * Microsoft Copilot ships Android Code Transparency (`META-INF/code_transparency_signed.jwt`)
 * and verifies it at startup through `com.microsoft.office.android.transparencyverification.c.L`,
 * which calls `a0.K(...)` and then `a0.L(...)` to compare each DEX/`.so` digest with the JWT.
 * Re-signing/patching invalidates those digests and shows the blocking
 * "Can't open app — this app may not be from a trusted source" dialog. Return early from
 * `a0.L` so the JWT trust chain is still parsed and validated but patched entries pass;
 * Copilot's account and M365 licensing checks are untouched.
 */
@Suppress("unused")
val copilotBypassCodeTransparencyPatch = patch(
    name = "Bypass code transparency check",
    description = "Skips only the Code Transparency DEX/.so digest comparison so the patched " +
        "Copilot build can open instead of showing the 'Can't open app' dialog, while still " +
        "parsing the stock JWT trust chain. Account and M365 licensing checks remain native/server-side.",
    default = true,
) {
    category("Security")
    compatibleWith(COPILOT_COMPATIBILITY)

    execute {
        val method = copilotCodeTransparencyDigestCheck.matchOrNull()?.method
            ?: throw PatchException(
                "Missing Copilot Code Transparency digest anchor " +
                    "Landroidx/camera/camera2/internal/a0;->L(Ljava/util/zip/ZipFile;Ljava/util/zip/ZipEntry;" +
                    "Ljava/util/LinkedHashMap;Lcom/microsoft/intune/bundlevalidation/b;Ljava/util/EnumSet;)V",
            )
        method.addInstructions(0, "return-void")
        patchLog("Copilot Code Transparency digest verification bypassed for re-signed APK")
    }
}
