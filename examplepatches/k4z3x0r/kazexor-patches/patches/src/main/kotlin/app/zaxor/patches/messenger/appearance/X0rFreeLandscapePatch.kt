/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/X0rFreeLandscapePatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room landscape rotation unlock for Messenger activities

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val x0rFreeLandscapePatch = patch(
    name = "Full-sensor landscape rotation",
    description = "Unlocks full-sensor landscape rotation on Messenger activities via manifest orientation unlock and safe ActivityLifecycleCallbacks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val orient = el.getAttribute("android:screenOrientation")
                if (orient == "portrait" || orient == "sensorPortrait" || orient == "userPortrait" || orient == "behind") {
                    el.setAttribute("android:screenOrientation", "unspecified")
                }
            }
        }
        markMessengerFeatureApplied(MessengerFeatureId.X0R_FREE_LANDSCAPE)
    }
}
