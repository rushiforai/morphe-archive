/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.reddit.AppCompatibility
import app.morphe.patches.reddit.misc.extension.redditExtensionPatch
import org.w3c.dom.Element

internal const val SETTINGS_HELPER = "Lapp/morphe/extension/reddit/RedditPatchSettings;"
internal const val SETTINGS_ACTIVITY_NAME = "app.morphe.extension.reddit.MorpheSettingsActivity"

@Suppress("unused")
val morpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a redditpatch page with its switches and a crash log viewer: inside Morphe's settings when " +
        "MorpheApp/morphe-patches is applied, otherwise as its own screen. With MorpheApp/morphe-patches it also " +
        "turns on Morphe's Home feed tabs on first launch and adds an Apply recommended Morphe settings button.",
    default = true,
) {
    category("App")
    compatibleWith(AppCompatibility.Reddit)
    dependsOn(redditExtensionPatch, crashLogPatch)

    execute {
        val appClass = mutableClassDefBy(FRONTPAGE_APPLICATION)
        val onCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Could not find onCreate()V in $FRONTPAGE_APPLICATION")

        onCreate.addInstructions(
            0,
            """
                invoke-static { p0 }, $SETTINGS_HELPER->init(Landroid/content/Context;)V
            """.trimIndent(),
        )

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")

            val activities = manifest.getElementsByTagName("activity")
            var alreadyRegistered = false
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME) {
                    alreadyRegistered = true
                    break
                }
            }
            if (!alreadyRegistered) {
                val activity = manifest.createElement("activity")
                activity.setAttribute("android:name", SETTINGS_ACTIVITY_NAME)
                activity.setAttribute("android:label", "redditpatch Settings")
                activity.setAttribute("android:exported", "true")
                application.appendChild(activity)
            }
        }
    }
}
