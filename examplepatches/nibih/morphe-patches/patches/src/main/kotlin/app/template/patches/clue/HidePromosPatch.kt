package app.template.patches.clue

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags

private val BrazeAddInAppMessageFingerprint = Fingerprint(
    definingClass = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;",
    name = "addInAppMessage",
    returnType = "V",
    parameters = listOf("Lcom/braze/models/inappmessage/IInAppMessage;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val BrazeRegisterInAppMessageManagerFingerprint = Fingerprint(
    definingClass = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;",
    name = "registerInAppMessageManager",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val BrazeRequestDisplayInAppMessageFingerprint = Fingerprint(
    definingClass = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;",
    name = "requestDisplayInAppMessage",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private val PaywallResponseConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/helloclue/subscriptions/data/remote/model/response/PaywallResponse;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Lcom/helloclue/userappmode/ProductTier;",
        "Ljava/util/List;",
        "Lcom/helloclue/subscriptions/data/remote/model/response/Sale;",
        "Lcom/helloclue/subscriptions/data/remote/model/response/PaywallProducts;",
        "Lcom/helloclue/subscriptions/data/remote/model/response/PaywallEntitlements;",
        "Ljava/lang/String;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

/**
 * Blocks Braze in-app promotional popups/banners and clears Sale offers on PaywallResponse.
 * Verified against Clue 275.0 (3195), 281.0 (3201), 282.0 (3202), and 283.0 (3203).
 */
@Suppress("unused")
val clueHidePromosPatch = bytecodePatch(
    name = "Hide promotional popups and sales",
    description = "Blocks Braze in-app promotional modals and clears sale/promo banners.",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)

    execute {
        BrazeAddInAppMessageFingerprint.methodOrNull?.addInstruction(0, "return-void")
        BrazeRegisterInAppMessageManagerFingerprint.methodOrNull?.addInstruction(0, "return-void")

        // Prepend early return without removing instructions so try/catch blocks remain valid.
        BrazeRequestDisplayInAppMessageFingerprint.methodOrNull?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Clear PaywallResponse.sale (p3) so time-limited sale banners don't show
        PaywallResponseConstructorFingerprint.methodOrNull?.addInstruction(0, "const/4 p3, 0x0")
    }
}
