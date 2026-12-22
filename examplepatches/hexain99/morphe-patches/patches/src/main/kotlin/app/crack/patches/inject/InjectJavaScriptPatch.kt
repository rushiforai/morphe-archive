package app.crack.patches.inject

import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import java.io.File

/** Where the extension looks for the fallback bundle, under `assets/`. */
private const val ASSET_BUNDLE = "assets/crack-inject/bundle.js"

@Suppress("unused")
val injectJavaScriptPatch = patch(
    name = "Inject JavaScript",
    description = "Runs a custom JS or Hermes bundle from a URL or file before Crack's bundle.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Developer")

    // Palace's extension runs the scripts this patch embeds or downloads.
    dependsOn(palacePatch)

    val bundleUrl by stringOption(
        key = "bundleUrl",
        title = "Bundle URL",
        description = "Bundle URL to fetch and run on launch, overriding the embedded file.",
        validator = { it.isNullOrEmpty() || it.startsWith("https://") || it.startsWith("http://") },
    )

    val bundleFile by stringOption(
        key = "bundleFile",
        title = "Embedded bundle file",
        description = "Local JS or Hermes bundle file to embed as a fallback.",
    )

    execute {
        val path = bundleFile
        if (path.isNullOrEmpty() && bundleUrl.isNullOrEmpty()) {
            throw PatchException("Inject JavaScript needs an embedded bundle file or a bundle URL")
        }
        if (!path.isNullOrEmpty()) {
            val source = File(path)
            if (!source.isFile) throw PatchException("Embedded bundle file not found: $path")
            source.copyTo(resourceFile(ASSET_BUNDLE, false), overwrite = true)
        }

        BundleUrlFingerprint.method.returnEarly(bundleUrl.orEmpty())
    }
}
