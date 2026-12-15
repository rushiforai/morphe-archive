package app.morphe.patches.ltlk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.ltlk.gms.MICROG_PACKAGE_NAMES
import org.w3c.dom.Element

/**
 * The manifest <queries> block (auto clicker / macro apps, launcher and browser intents, ...)
 * gives the app package visibility on Android 11+. Without it getPackageInfo() for those
 * packages throws NameNotFoundException, so they can no longer be detected.
 * The modified apk shipped without this block as well.
 * MicroG stays visible, because "GmsCore support" needs it and may run before this patch.
 */
private val removeQueriesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val queries = doc.documentElement.getElementsByTagName("queries")
            (0 until queries.length).map { queries.item(it) as Element }.forEach { block ->
                (0 until block.childNodes.length)
                    .map { block.childNodes.item(it) }
                    .filterNot {
                        it is Element && it.tagName == "package" &&
                            it.getAttribute("android:name") in MICROG_PACKAGE_NAMES
                    }
                    .forEach { block.removeChild(it) }
            }
        }
    }
}

@Suppress("unused")
val removePackageDetectionPatch = bytecodePatch(
    name = "Remove package detection",
    description = "Stops the app from detecting installed auto clicker / macro apps.",
    default = true,
) {
    compatibleWith(ltlkCompatibility)
    dependsOn(removeQueriesPatch)

    execute {
        AutoClickerInstalledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
