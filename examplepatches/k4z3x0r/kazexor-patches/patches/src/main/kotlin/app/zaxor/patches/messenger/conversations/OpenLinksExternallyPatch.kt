/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/OpenLinksExternallyPatch.kt
// Kotlin / Morphe Patcher 2.7 / Live-toggleable open links externally via GetInAppBrowserSkipReason

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.injectRuntimeGuard
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

internal object GetInAppBrowserSkipReasonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/net/Uri;", FB_USER_SESSION, "L"),
    strings = listOf("no_capability", "user_prefers_external"),
)

@Suppress("unused")
val openLinksExternallyPatch = bytecodePatch(
    name = "Launch chat URLs in external browser",
    description = "Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.OPEN_LINKS_EXTERNALLY)
        val method = GetInAppBrowserSkipReasonFingerprint.methodOrNull
            ?: throw PatchException("Messenger openLinksExternally: Could not match GetInAppBrowserSkipReasonFingerprint")
        method.injectRuntimeGuard(
            "shouldOpenLinksExternally",
            "const-string v0, \"user_prefers_external\"\nreturn-object v0",
        )
    }
}
