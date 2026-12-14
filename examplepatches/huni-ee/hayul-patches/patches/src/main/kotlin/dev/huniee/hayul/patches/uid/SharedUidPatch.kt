package dev.huniee.hayul.patches.uid

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.huniee.hayul.patches.runtime.installRuntimePatch
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_KAKAOTALK
import dev.huniee.hayul.patches.shared.Constants.COMPATIBILITY_TERMUX
import dev.huniee.hayul.patches.shared.Constants.SHARED_USER_ID

@Suppress("unused")
val sharedUidPatch = patch(
    name = "Add shared user ID",
    description = "Sets the same shared user ID for KakaoTalk and Termux so they can access each other's data. Both apps must be signed with the same key.",
    default = true
) {
    compatibleWith(COMPATIBILITY_KAKAOTALK, COMPATIBILITY_TERMUX)
    availability { _, _ -> PatchAvailability.REQUIRED }

    dependsOn(installRuntimePatch)

    execute {
        resourceXml("AndroidManifest.xml").use { xml ->
            xml.root.setAttribute("android:sharedUserId", SHARED_USER_ID)
            xml.root.removeAttribute("android:sharedUserMaxSdkVersion")
        }
    }
}
