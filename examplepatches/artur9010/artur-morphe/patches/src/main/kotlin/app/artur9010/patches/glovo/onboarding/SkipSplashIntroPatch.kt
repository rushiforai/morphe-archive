package app.artur9010.patches.glovo.onboarding

import app.artur9010.patches.shared.Constants.COMPATIBILITY_GLOVO
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import org.w3c.dom.Node

/**
 * Glovo's launcher is `SplashActivity`: it waits for a remote-config campaign (up to 3.5 s), plays
 * the Lottie logo animation, then opens `EntryPointActivity`.
 *
 * This patch moves the `MAIN`/`LAUNCHER` intent filter from the splash activity to the entry point,
 * so the animated intro is skipped and the app opens its main screen directly. `SplashActivity` is
 * left in the manifest for any non-launcher entry points.
 */
private const val SPLASH_ACTIVITY = "com.glovoapp.onboarding.splash.SplashActivity"
private const val ENTRY_POINT_ACTIVITY = "com.glovoapp.entrypoint.ui.EntryPointActivity"

@Suppress("unused")
val skipSplashIntroPatch = patch(
    name = "Skip splash intro",
    description = "Skips Glovo's animated launch screen and opens the main screen directly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GLOVO)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            fun activity(name: String): Element = (0 until activities.length)
                .map { activities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == name }
                ?: throw PatchException("$name not found in AndroidManifest.xml")

            val splash = activity(SPLASH_ACTIVITY)
            val entryPoint = activity(ENTRY_POINT_ACTIVITY)

            // Remove the launcher filter from the splash activity, leaving any other filters alone.
            (0 until splash.childNodes.length)
                .map { splash.childNodes.item(it) }
                .filterIsInstance<Element>()
                .filter { it.tagName == "intent-filter" && it.hasMainAction() }
                .forEach { splash.removeChild(it) }

            // EntryPointActivity is a normal (non-exported) activity; the launcher needs it exported.
            entryPoint.setAttribute("android:exported", "true")

            if ((0 until entryPoint.childNodes.length)
                    .map { entryPoint.childNodes.item(it) }
                    .filterIsInstance<Element>()
                    .none { it.tagName == "intent-filter" && it.hasMainAction() }
            ) {
                val filter = manifest.createElement("intent-filter")
                filter.appendChild(manifest.createElement("action").apply {
                    setAttribute("android:name", "android.intent.action.MAIN")
                })
                filter.appendChild(manifest.createElement("category").apply {
                    setAttribute("android:name", "android.intent.category.LAUNCHER")
                })
                entryPoint.appendChild(filter)
            }
        }
    }
}

private fun Element.hasMainAction() =
    (0 until childNodes.length)
        .map { childNodes.item(it) }
        .filterIsInstance<Element>()
        .any { it.tagName == "action" && it.getAttribute("android:name") == "android.intent.action.MAIN" }
