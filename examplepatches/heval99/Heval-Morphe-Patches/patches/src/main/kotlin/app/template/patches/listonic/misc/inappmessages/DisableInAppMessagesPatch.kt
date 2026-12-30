// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/prompts/HidePromptsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored on 9.27.1, a patch of its own.

package app.template.patches.listonic.misc.inappmessages

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC

// Firebase In-App Messaging's public suppression getter (library API, kept). Its display asks it
// before every campaign message it would show.
internal object AreMessagesSuppressedFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/inappmessaging/FirebaseInAppMessaging;",
    name = "areMessagesSuppressed",
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val disableInAppMessagesPatch = bytecodePatch(
    name = "Disable in-app messages",
    description = "Hides the marketing pop-ups shown inside the app.",
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // Messages always count as suppressed, so no campaign pop-up or banner is drawn. Push
        // notifications are a different service and stay.
        AreMessagesSuppressedFingerprint.method.returnEarly(true)
    }
}
