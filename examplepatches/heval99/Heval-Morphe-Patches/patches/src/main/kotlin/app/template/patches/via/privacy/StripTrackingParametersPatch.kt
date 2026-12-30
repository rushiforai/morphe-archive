package app.template.patches.via.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_VIA
import app.template.patches.shared.misc.links.CLEAN_LINKS_EXTENSION
import app.template.patches.shared.misc.links.cleanCopiedLinks
import app.template.patches.shared.misc.links.cleanSharedLinks

// Every text Via copies ends in this helper: (context, text, sensitive, toast, length).
internal object CopyTextFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "Z", "Ljava/lang/String;", "I"),
    filters = listOf(
        string("android.content.extra.IS_SENSITIVE"),
        methodCall(definingClass = "Landroid/content/ClipboardManager;", name = "setPrimaryClip"),
    ),
)

// "Share": (context, title, text) opens the share sheet.
internal object ShareTextFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("android.intent.action.SEND"),
        string("text/plain"),
        string("android.intent.extra.TEXT"),
        methodCall(definingClass = "Landroid/content/Intent;", name = "putExtra"),
    ),
)

// 2026-12-24, 7.6.1: links handed to an external download manager also travel as ACTION_SEND, but in a method of their
// own. They stay whole: a download link must arrive as the site made it.
@Suppress("unused")
val stripTrackingParametersPatch = bytecodePatch(
    name = "Strip tracking parameters",
    description = "Removes tracking parameters from links you copy or share.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIA)

    extendWith(CLEAN_LINKS_EXTENSION)

    execute {
        CopyTextFingerprint.method.cleanCopiedLinks()
        ShareTextFingerprint.method.cleanSharedLinks()
    }
}
