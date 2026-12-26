package app.badfella.patches.linkedin.links

import app.badfella.patches.linkedin.shared.Constants.COMPATIBILITY_LINKEDIN
import app.badfella.patches.linkedin.shared.Constants.EXTENSION_PACKAGE
import app.badfella.patches.linkedin.shared.markIncluded
import app.badfella.patches.linkedin.shared.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/OpenLinksDirectlyPatch;"

/** NavigateToUrlActionViewData(Uri, UrlNavigationType, LegacyFeedUrlTrackingData, boolean, Presentation.BottomSheet, IntStack) on 4.1.1287+. */
private object NavigateToUrlActionFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/sdui/viewdata/action/NavigateToUrlActionViewData;",
    name = "<init>",
    parameters = listOf("Landroid/net/Uri;", "L", "L", "Z", "L", "L"),
)

/** NavigateToUrlActionViewData(Uri, UrlNavigationType, LegacyFeedUrlTrackingData, boolean, IntStack) on 4.1.1282.1-4.1.1284. */
private object NavigateToUrlActionLegacyFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/sdui/viewdata/action/NavigateToUrlActionViewData;",
    name = "<init>",
    parameters = listOf("Landroid/net/Uri;", "L", "L", "Z", "L"),
)

/** RichTextUtils.getLinkShimmingLink(String): wraps chat links in linkedin.com/safety/go. */
private object MessagingLinkShimFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/messaging/util/RichTextUtils;",
    name = "getLinkShimmingLink",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val openLinksDirectlyPatch = bytecodePatch(
    name = "Open links directly",
    description = "Opens external links without LinkedIn's safety/go warning page.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    dependsOn(settingsPatch)

    execute {
        markIncluded("isOpenLinksDirectlyIncluded")

        // Replace the Uri parameter before the constructor stores it. Range form because p1 can be above v15.
        val navigateMethod = NavigateToUrlActionFingerprint.methodOrNull
            ?: NavigateToUrlActionLegacyFingerprint.method
        navigateMethod.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->unwrap(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """
        )

        MessagingLinkShimFingerprint.method.apply {
            // Static method: p0 is the link. At method entry every local register is free.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->skipMessagingShim()Z
                    move-result v0
                    if-eqz v0, :shim
                    return-object p0
                """,
                ExternalLabel("shim", getInstruction(0))
            )
        }
    }
}
