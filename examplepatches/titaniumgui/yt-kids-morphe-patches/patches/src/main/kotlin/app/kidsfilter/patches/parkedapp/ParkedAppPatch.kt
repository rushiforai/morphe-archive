/*
 * Adapted from Morphe's "Android Auto parked app mode" patch for YouTube (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/pull/4930
 * (patches/youtube/misc/parkedapp/ParkedAppPatch.kt), itself adapted from
 * https://codeberg.org/JohnInNL/nl-morphe-patches
 */

package app.kidsfilter.patches.parkedapp

import app.kidsfilter.patches.allowlist.MainActivityOnCreateFingerprint
import app.kidsfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_KIDS
import app.kidsfilter.patches.shared.Constants.EXTENSION_PACKAGE
import app.kidsfilter.patches.shared.extensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val MAIN_ACTION = "android.intent.action.MAIN"
private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"
private const val CAR_LAUNCHER_CATEGORY = "android.intent.category.CAR_LAUNCHER"

private fun XmlElement.declares(tag: String, name: String) =
    children(tag).any { it.attribute("android:name") == name }

@Suppress("unused")
val parkedAppPatch = patch(
    name = "Android Auto parked app mode",
    description = "Lists the app on the car screen in Android Auto. It only opens while the car is parked. " +
        "Adds a Close button on the car screen to get back to Android Auto. " +
        "Android Auto also needs \"Unknown sources\" turned on in its developer settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)

    val declareAsGame by booleanOption(
        key = "declareAsGame",
        default = false,
        title = "Declare as a game",
        description = "Declares the app a game instead of a video app. Turn this on if Android Auto does not " +
            "list the app in your car, because more cars list parked games than parked video apps. " +
            "The app still opens only while parked. The phone may also treat the app as a game, " +
            "such as in its game booster.",
    )

    dependsOn(extensionPatch)

    execute {
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_PACKAGE/ExitButton;->init(Landroid/app/Activity;)V",
        )
    }

    // In finalize, so launcher entries other patches add in execute get the category too.
    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:appCategory", if (declareAsGame == true) "game" else "video")

            val launcherFilters = manifest.elements("intent-filter").filter { filter ->
                filter.declares("action", MAIN_ACTION) && filter.declares("category", LAUNCHER_CATEGORY)
            }.toList()
            if (launcherFilters.isEmpty()) throw PatchException("No launcher entry found")

            launcherFilters
                .filterNot { it.declares("category", CAR_LAUNCHER_CATEGORY) }
                .forEach { filter ->
                    filter.appendChild("category") {
                        setAttribute("android:name", CAR_LAUNCHER_CATEGORY)
                    }
                }
        }
    }
}
