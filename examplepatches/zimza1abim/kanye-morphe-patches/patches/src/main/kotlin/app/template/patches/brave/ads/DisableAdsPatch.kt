package app.template.patches.brave.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.brave.braveCompatibility
import com.android.tools.smali.dexlib2.AccessFlags

private const val BRAVE_ADS_SIGNUP_DIALOG =
    "Lorg/chromium/chrome/browser/dialogs/BraveAdsSignupDialog;"

/**
 * shouldShowOnboardingDialogViewCount(): returns true when the Rewards ads signup dialog may
 * be shown for the current view count (0, 20, 40). The three public shouldShow*Dialog methods
 * all require this check, so returning false suppresses every ads signup popup.
 */
internal object BraveAdsSignupDialogViewCountFingerprint : Fingerprint(
    definingClass = BRAVE_ADS_SIGNUP_DIALOG,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("should_show_onboarding_dialog_view_counter"),
)

@Suppress("unused")
val braveDisableAdsPatch = bytecodePatch(
    name = "Brave disable ads",
    description = "Hides the Brave Rewards ads signup popup.",
    default = true,
) {
    compatibleWith(braveCompatibility())

    execute {
        // The Rewards ads signup dialog ("Brave Ads are here!") is shown from the toolbar
        // layout when this view-count gate allows it. Returning false stops all three paths.
        val viewCountGate = BraveAdsSignupDialogViewCountFingerprint.matchAll(1..1).single().method
        if (!AccessFlags.STATIC.isSet(viewCountGate.accessFlags)) {
            throw PatchException("Brave Ads signup view-count gate is not static")
        }
        val viewCountImpl = viewCountGate.implementation
            ?: throw PatchException("Brave Ads signup view-count gate has no register")
        if (viewCountImpl.registerCount < 1) {
            throw PatchException("Brave Ads signup view-count gate has no register")
        }
        viewCountGate.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
