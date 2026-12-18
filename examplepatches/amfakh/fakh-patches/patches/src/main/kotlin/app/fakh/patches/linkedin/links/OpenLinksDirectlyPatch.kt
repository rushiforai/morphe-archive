/*
 * Based on Michii Patches by heyymichii, GPLv3:
 * https://github.com/heyymichii/michii-patches
 *
 * Modifications copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.linkedin.links

import app.fakh.patches.linkedin.shared.Constants.COMPATIBILITY_LINKEDIN
import app.fakh.patches.linkedin.shared.Constants.EXTENSION_PACKAGE
import app.fakh.patches.linkedin.shared.Constants.OPEN_LINKS_DIRECTLY
import app.fakh.patches.linkedin.shared.Constants.RESOLVE_SHORT_LINKS
import app.fakh.patches.linkedin.shared.settingsPatch
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/OpenLinksDirectlyPatch;"

/**
 * NavigateToUrlActionViewData(Uri, UrlNavigationType, LegacyFeedUrlTrackingData, boolean, [Presentation.BottomSheet,]
 * IntStack). 4.1.1287 added the BottomSheet parameter and a synthetic default constructor that ends in an int.
 */
private object NavigateToUrlActionFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/sdui/viewdata/action/NavigateToUrlActionViewData;",
    name = "<init>",
    custom = { method, _ ->
        val types = method.parameterTypes.map { it.toString() }
        types.size in 5..6 && types[0] == "Landroid/net/Uri;" && types.last() == "Landroidx/compose/ui/node/IntStack;"
    },
)

/** RichTextUtils.getLinkShimmingLink(String): wraps chat links in linkedin.com/safety/go. */
private object MessagingLinkShimFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/messaging/util/RichTextUtils;",
    name = "getLinkShimmingLink",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

/** Hands every opened link to the extension, which skips the warning page or expands lnkd.in links as switched. */
private val linkHooksPatch = patch {
    dependsOn(settingsPatch)

    execute {
        // Replace the Uri parameter before the constructor stores it. Range form because p1 can be above v15.
        NavigateToUrlActionFingerprint.method.addInstructions(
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

@Suppress("unused")
val openLinksDirectlyPatch = patch(
    name = "Open links directly",
    description = "Opens outside links without LinkedIn's warning page.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    category("Chat & privacy")
    dependsOn(linkHooksPatch)
    execute { register(OPEN_LINKS_DIRECTLY) }
}

@Suppress("unused")
val expandShortLinksPatch = patch(
    name = "Expand lnkd.in links",
    description = "Opens the real address of lnkd.in short links instead of the redirect.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    category("Chat & privacy")
    dependsOn(linkHooksPatch)
    execute { register(RESOLVE_SHORT_LINKS) }
}
