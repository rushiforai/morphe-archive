package app.morphe.patches.googlephotos.branding

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.PackageNameConfig
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import org.w3c.dom.Element

private const val BRANDING_DIR = "app/morphe/patches/googlephotos/branding"

private val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")

// ── Launcher mipmap assets ─────────────────────────────────────────────────────

private val mipmapSquareAssets = listOf(
    "adaptiveproduct_photos_2025_foreground_color_108.png",
    "product_logo_photos_2025_launcher_color_48.png",
)

private val mipmapRoundAssets = listOf(
    "product_logo_photos_2025_round_launcher_color_48.png",
)

// ── In-app drawable assets ─────────────────────────────────────────────────────

private val drawableAssets = listOf(
    "product_logo_photos_color_144.png",
    "product_logo_photos_2025_color_144.png",
    "product_logo_photos_2025_color_36.png",
    "product_logo_photos_color_48.png",
    "product_logo_photos_color_24.png",
    "product_logo_photos_color_192.png",
)

// ── Monochrome themed icon (Android 13+) ──────────────────────────────────────

private val monochromeAsset = listOf(
    "photos_launchericon_release_monochrome.xml",
)

@Suppress("unused")
val customBrandingPatch = resourcePatch(
    name = "Custom branding",
    description = "Customizes the Google Photos app name, and optionally replaces launcher icon and in-app logos with custom branding " +
            "(violet / teal / indigo / slate pinwheel, hand-drawn style).",
    default = false, // opt-in only
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)

    val appNameOption = stringOption(
        key = "app-name",
        default = "Morphe Google Photos",
        title = "Application name",
        description = "The application name displayed on the launcher and system.",
        required = false,
    )

    val packageNameOption = stringOption(
        key = "package-name",
        default = "app.morphe.android.apps.photos",
        values = mapOf(
            "Morphe default" to "app.morphe.android.apps.photos",
            "Official package" to "com.google.android.apps.photos",
            "Clone variant" to "app.morphe.android.apps.photos.clone",
        ),
        title = "Package name",
        description = "Select a preset or tap the field to type a custom package name. " +
            "Presets: Morphe default (app.morphe.android.apps.photos), " +
            "Official (com.google.android.apps.photos), Clone (app.morphe.android.apps.photos.clone).",
        required = false,
    )

    val changeIconOption = booleanOption(
        key = "change-icon",
        default = true,
        title = "Change launcher icon & branding",
        description = "Replaces the launcher icon, in-app logos, and collapsing pinwheel animation with custom Morphe branding. " +
                "Turn off to keep the stock Google Photos icons.",
    )

    execute {
        val resolvedPackageName = packageNameOption.value
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "app.morphe.android.apps.photos"

        require(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$").matches(resolvedPackageName)) {
            "Invalid package name: \"$resolvedPackageName\". " +
                "It must contain at least two dot-separated segments, each starting with a letter."
        }

        if (resolvedPackageName == "com.google.android.apps.photos") {
            PackageNameConfig.useOfficialPackageName = true
            PackageNameConfig.customPackageName = ""
        } else {
            PackageNameConfig.useOfficialPackageName = false
            PackageNameConfig.customPackageName =
                if (resolvedPackageName == "app.morphe.android.apps.photos") "" else resolvedPackageName
        }

        // Replace application name across all base and localized strings
        val appName = appNameOption.value?.takeIf { it.isNotBlank() } ?: appNameOption.default
        if (appName != null) {
            decode(
                "res/values/strings*.xml",
                "res/values-*/strings*.xml",
            )

            val targetStringNames = setOf(
                "photos_launchericon_label",
                "photos_theme_google_photos",
            )

            val resDirectory = get("res")
            if (resDirectory.isDirectory) {
                resDirectory.walkTopDown()
                    .onEnter { dir -> dir == resDirectory || dir.name.startsWith("values", ignoreCase = true) }
                    .filter { file ->
                        file.isFile &&
                        file.name.startsWith("strings", ignoreCase = true) &&
                        file.name.endsWith(".xml", ignoreCase = true)
                    }
                    .forEach { file ->
                        val source = file.readText()
                        if (targetStringNames.none { it in source }) return@forEach

                        val resourcePath = "res/${file.relativeTo(resDirectory).invariantSeparatorsPath}"
                        document(resourcePath).use { document ->
                            val strings = document.getElementsByTagName("string")
                            for (i in 0 until strings.length) {
                                val element = strings.item(i) as? Element ?: continue
                                val name = element.getAttribute("name")
                                if (name in targetStringNames) {
                                    element.textContent = appName
                                }
                            }
                        }
                    }
            }
        }

        if (changeIconOption.value != false) {
            // Replace mipmap launcher icons (square + adaptive foreground)
            densities.forEach { density ->
                copyResources(
                    BRANDING_DIR,
                    ResourceGroup(
                        "mipmap-$density",
                        *(mipmapSquareAssets + mipmapRoundAssets).toTypedArray(),
                    ),
                )
            }

            // Replace drawable in-app logos
            densities.forEach { density ->
                copyResources(
                    BRANDING_DIR,
                    ResourceGroup(
                        "drawable-$density",
                        *drawableAssets.toTypedArray(),
                    ),
                )
            }

            // Replace monochrome vector (Android 13+ themed icon)
            copyResources(
                BRANDING_DIR,
                ResourceGroup(
                    "drawable",
                    *monochromeAsset.toTypedArray(),
                ),
            )

            // Recolor the header pinwheel Lottie ("rotate to disappear") that plays when the
            // home header collapses. It draws the official 4-colour pinwheel from vector paths,
            // so no PNG replacement covers it.
            val lottie = get("res/raw/photos_lumos_pinwheel_rotate_to_disappear.json")
            if (lottie.exists()) {
                var text = lottie.readText()
                val gradient = Regex("\"g\":\\{\"p\":(\\d+),\"k\":\\{\"a\":0,\"k\":\\[([^\\]]*)\\]")
                lottiePetalColors.forEach { (petal, rgb) ->
                    val layerIdx = text.indexOf("\"nm\":\"$petal\"")
                    if (layerIdx < 0) return@forEach
                    val match = gradient.find(text, layerIdx) ?: return@forEach
                    val count = match.groupValues[1].toInt()
                    val stops = match.groupValues[2].split(",").map { it.trim() }.toMutableList()
                    // Each colour stop = offset, r, g, b; keep offsets, replace colour.
                    for (c in 0 until count) {
                        stops[c * 4 + 1] = "%.4f".format(java.util.Locale.US, rgb[0])
                        stops[c * 4 + 2] = "%.4f".format(java.util.Locale.US, rgb[1])
                        stops[c * 4 + 3] = "%.4f".format(java.util.Locale.US, rgb[2])
                    }
                    val replacement = "\"g\":{\"p\":$count,\"k\":{\"a\":0,\"k\":[${stops.joinToString(",")}]"
                    text = text.replaceRange(match.range, replacement)
                }
                lottie.writeText(text)
            }
        }
    }
}

// Morphe palette mapped onto the Lottie's petal layer names (0..1 floats).
private val lottiePetalColors = mapOf(
    "Red" to doubleArrayOf(108 / 255.0, 72 / 255.0, 178 / 255.0),    // violet
    "Yellow" to doubleArrayOf(27 / 255.0, 121 / 255.0, 99 / 255.0),  // teal
    "Green" to doubleArrayOf(116 / 255.0, 117 / 255.0, 178 / 255.0), // indigo
    "Blue" to doubleArrayOf(95 / 255.0, 130 / 255.0, 162 / 255.0),   // slate
)
