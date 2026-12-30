package app.template.patches.lemurbrowser.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_LEMUR_BROWSER
import app.template.patches.shared.misc.links.CLEAN_LINKS_EXTENSION
import app.template.patches.shared.misc.links.cleanCopiedLinks
import app.template.patches.shared.misc.links.cleanSharedLinks

// The same three Chromium methods as Brave's patch. Chromium's Clipboard wrapper: "Copy link", the address bar and text
// copied on a page all end in this one (ClipData)V.
internal object ClipboardFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/ClipData;"),
    filters = listOf(methodCall(definingClass = "Landroid/content/ClipboardManager;", name = "setPrimaryClip")),
)

// ShareHelper's intent builder for the share sheet; the origin extra is a kept name.
internal object ShareIntentFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Landroid/content/Intent;",
    filters = listOf(string("org.chromium.chrome.browser.share_origin")),
)

// "Share" on selected text: a static (context, text) helper.
internal object ShareSelectionFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        string("android.intent.action.SEND"),
        string("text/plain"),
        string("android.intent.extra.TEXT"),
    ),
)

@Suppress("unused")
val stripTrackingParametersPatch = bytecodePatch(
    name = "Strip tracking parameters",
    description = "Removes tracking parameters from links you copy or share.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LEMUR_BROWSER)

    extendWith(CLEAN_LINKS_EXTENSION)

    execute {
        ClipboardFingerprint.method.cleanCopiedLinks()
        ShareIntentFingerprint.method.cleanSharedLinks()
        ShareSelectionFingerprint.method.cleanSharedLinks()
    }
}
