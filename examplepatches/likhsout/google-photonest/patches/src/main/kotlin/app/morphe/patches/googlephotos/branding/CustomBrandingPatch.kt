package app.morphe.patches.googlephotos.branding

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.gms.HomeActivityOnCreateFingerprint
import app.morphe.patches.googlephotos.misc.invokeStaticSingle
import app.morphe.patches.shared.misc.mapping.ResourceType
import app.morphe.patches.shared.misc.mapping.getResourceId
import app.morphe.patches.shared.misc.mapping.resourceMappingPatch
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources
import org.w3c.dom.Element
import java.util.Locale

private const val BRANDING_DIR = "app/morphe/patches/googlephotos/branding"
private val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val mipmapAssets = arrayOf("adaptiveproduct_photos_2025_foreground_color_108.png", "product_logo_photos_2025_launcher_color_48.png", "product_logo_photos_2025_round_launcher_color_48.png")
private val drawableAssets = arrayOf("product_logo_photos_color_144.png", "product_logo_photos_2025_color_144.png", "product_logo_photos_2025_color_36.png", "product_logo_photos_color_48.png", "product_logo_photos_color_24.png", "product_logo_photos_color_192.png")
// In-app icon switcher: one launcher alias per style. Keys match AppIconPlanner in the extension.
private const val SWITCHER_DIR = "$BRANDING_DIR/switcher"
private const val ICON_SWITCHER = "Lapp/morphe/extension/shared/patches/branding/AppIconSwitcher;"
private const val HEADER_LOGO = "product_logo_photos_2025_color_36"
private const val HEADER_SPIN = "photos_lumos_pinwheel_rotate_to_disappear"
private const val SPLASH_THEME = "Theme.Photos.Splash"
private const val SPLASH_ICON_ATTR = "android:windowSplashScreenAnimatedIcon"
private const val ICON_ALIAS_PREFIX = "app.morphe.extension.icon."
private const val HOME_ACTIVITY = "com.google.android.apps.photos.home.HomeActivity"
private const val LAUNCHER_CATEGORY = "android.intent.category.LAUNCHER"
private val switcherStyles = listOf(
    "daylight", "dusk", "ember", "bloom",
    "outline", "daylight_outline", "dusk_outline", "ember_outline", "bloom_outline",
)
private val switcherTiles = listOf("daylight", "dusk", "ember", "bloom", "forest")

/** "dusk_outline" -> "DuskOutline", the same rule AppIconPlanner.aliasClass uses. */
private fun aliasSuffix(style: String) = style.split('_').joinToString("") { part -> part.replaceFirstChar { it.uppercase() } }

internal const val ICON_STYLE_PHOTONEST = "photonest"
internal const val ICON_STYLE_MORPHE = "morphe"
// Photonest Original: amber / orange / green / cream pinwheel on a dark green tile.
private val photonestLottiePetalColors = mapOf(
    "Red" to doubleArrayOf(233 / 255.0, 112 / 255.0, 58 / 255.0),
    "Yellow" to doubleArrayOf(246 / 255.0, 161 / 255.0, 58 / 255.0),
    "Green" to doubleArrayOf(47 / 255.0, 162 / 255.0, 131 / 255.0),
    "Blue" to doubleArrayOf(242 / 255.0, 200 / 255.0, 121 / 255.0),
)
private val lottiePetalColors = mapOf(
    "Red" to doubleArrayOf(108 / 255.0, 72 / 255.0, 178 / 255.0),
    "Yellow" to doubleArrayOf(27 / 255.0, 121 / 255.0, 99 / 255.0),
    "Green" to doubleArrayOf(116 / 255.0, 117 / 255.0, 178 / 255.0),
    "Blue" to doubleArrayOf(95 / 255.0, 130 / 255.0, 162 / 255.0),
)

/**
 * Photos draws its own pinwheel in the top bar for a moment at start. It is coloured at patch time,
 * so with another launcher icon chosen it would show the wrong one. The hook returns at once while
 * the default icon is in use, and reuses the home-screen fingerprint other patches bind.
 */
private val iconSwitcherHeaderPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, resourceMappingPatch)

    execute {
        HomeActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $ICON_SWITCHER->onHomeCreated(Landroid/app/Activity;)V",
        )

        // Newer home screens draw the pinwheel in Compose, straight from two resource ids: the still
        // logo and its spin-away animation. Pass both ids through the switcher, which hands back an
        // empty stand-in while another icon is chosen and the same id otherwise.
        val logoId = getResourceId(ResourceType.DRAWABLE, HEADER_LOGO)
        val spinId = getResourceId(ResourceType.RAW, HEADER_SPIN)
        if (logoId == null && spinId == null) return@execute
        classDefForEach { cd ->
            if (cd.type.startsWith("Lapp/morphe/")) return@classDefForEach
            cd.methods.forEach methods@{ method ->
                val impl = method.implementation ?: return@methods
                val hits = impl.instructions.withIndex().mapNotNull { (i, insn) ->
                    if (insn.opcode != Opcode.CONST) return@mapNotNull null
                    val target = when ((insn as? WideLiteralInstruction)?.wideLiteral) {
                        null -> null
                        logoId -> "headerLogo"
                        spinId -> "headerSpin"
                        else -> null
                    } ?: return@mapNotNull null
                    Triple(i, (insn as OneRegisterInstruction).registerA, target)
                }
                if (hits.isEmpty()) return@methods
                val mutable = mutableClassDefBy(cd).findMutableMethodOf(method)
                // Last first, so earlier indices stay valid.
                hits.asReversed().forEach { (i, reg, target) ->
                    mutable.addInstructions(i + 1, "${invokeStaticSingle(reg, "$ICON_SWITCHER->$target(I)I")}\nmove-result v$reg")
                }
            }
        }
    }
}

@Suppress("unused")
val customBrandingPatch = resourcePatch(
    name = "Custom branding",
    description = "Customizes the Google Photos app name, and optionally replaces launcher icon and in-app logos with one of two icon styles: Photonest Original (amber / orange / green / cream pinwheel on dark green) or Morphe classic (violet / teal / indigo / slate pinwheel).",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)
    dependsOn(iconSwitcherHeaderPatch)

    val appNameOption = stringOption(
        key = "app-name",
        default = "Morphe Google Photos",
        title = "Application name",
        description = "The application name displayed on the launcher and system.",
        required = false,
    )
    val changeIconOption = booleanOption(
        key = "change-icon",
        default = true,
        title = "Change launcher icon & branding",
        description = "Replaces the launcher icon, in-app logos, and collapsing pinwheel animation with the icon style chosen below. Turn off to keep the stock Google Photos icons.",
    )
    val iconStyleOption = stringOption(
        key = "icon-style",
        default = ICON_STYLE_PHOTONEST,
        values = mapOf(
            "Photonest Original (amber pinwheel, dark green)" to ICON_STYLE_PHOTONEST,
            "Morphe classic (violet / teal pinwheel)" to ICON_STYLE_MORPHE,
        ),
        title = "Icon style",
        description = "Which icon set to use when \"Change launcher icon & branding\" is on. Photonest Original: amber / orange / green / cream pinwheel on a dark green tile. Morphe classic: violet / teal / indigo / slate pinwheel on the stock background.",
        required = false,
    )

    val iconSwitcherOption = booleanOption(
        key = "icon-switcher",
        default = true,
        title = "In-app icon switcher",
        description = "Adds an \"App icon\" row to Morphe Settings that switches the launcher icon between nine extra styles without re-patching (Android 8+). " +
            "To do this the launcher entry moves from the home activity to a launcher alias, so a home-screen shortcut from an older install may need to be added again. " +
            "Turn off to leave the launcher entry exactly as stock.",
    )

    execute {
        val appName = appNameOption.value?.takeIf { it.isNotBlank() } ?: appNameOption.default
        if (appName != null) {
            decode("res/values/strings*.xml", "res/values-*/strings*.xml")
            val targets = setOf("photos_launchericon_label", "photos_theme_google_photos")
            val resDir = get("res")
            if (resDir.isDirectory) {
                resDir.walkTopDown()
                    .onEnter { d -> d == resDir || d.name.startsWith("values", ignoreCase = true) }
                    .filter { f -> f.isFile && f.name.startsWith("strings", ignoreCase = true) && f.extension.equals("xml", ignoreCase = true) }
                    .forEach { file ->
                        if (targets.none { it in file.readText() }) return@forEach
                        document("res/${file.relativeTo(resDir).invariantSeparatorsPath}").use { doc ->
                            val strings = doc.getElementsByTagName("string")
                            for (i in 0 until strings.length) {
                                val el = strings.item(i) as? Element ?: continue
                                if (el.getAttribute("name") in targets) el.textContent = appName
                            }
                        }
                    }
            }
        }

        if (changeIconOption.value != false) {
            val photonest = iconStyleOption.value != ICON_STYLE_MORPHE
            val iconDir = if (photonest) "$BRANDING_DIR/photonest" else BRANDING_DIR
            val petalColors = if (photonest) photonestLottiePetalColors else lottiePetalColors
            densities.forEach { d ->
                copyResources(iconDir, ResourceGroup("mipmap-$d", *mipmapAssets))
                copyResources(iconDir, ResourceGroup("drawable-$d", *drawableAssets))
            }
            copyResources(BRANDING_DIR, ResourceGroup("drawable", "photos_launchericon_release_monochrome.xml"))

            val lottie = get("res/raw/photos_lumos_pinwheel_rotate_to_disappear.json")
            if (lottie.exists()) {
                var text = lottie.readText()
                val gradient = Regex("\"g\":\\{\"p\":(\\d+),\"k\":\\{\"a\":0,\"k\":\\[([^\\]]*)\\]")
                petalColors.forEach { (petal, rgb) ->
                    val layerIdx = text.indexOf("\"nm\":\"$petal\"")
                    val match = if (layerIdx >= 0) gradient.find(text, layerIdx) else null
                    if (match != null) {
                        val count = match.groupValues[1].toInt()
                        val stops = match.groupValues[2].split(",").map { it.trim() }.toMutableList()
                        for (c in 0 until count) {
                            stops[c * 4 + 1] = "%.4f".format(Locale.US, rgb[0])
                            stops[c * 4 + 2] = "%.4f".format(Locale.US, rgb[1])
                            stops[c * 4 + 3] = "%.4f".format(Locale.US, rgb[2])
                        }
                        text = text.replaceRange(match.range, "\"g\":{\"p\":$count,\"k\":{\"a\":0,\"k\":[${stops.joinToString(",")}]")
                    }
                }
                lottie.writeText(text)
            }
        }

        if (iconSwitcherOption.value != false) {
            copyResources(
                SWITCHER_DIR,
                ResourceGroup("drawable", *switcherTiles.map { "photonest_icon_bg_$it.xml" }.toTypedArray()),
                ResourceGroup("mipmap-xxxhdpi", *switcherStyles.map { "photonest_icon_fg_$it.png" }.toTypedArray()),
                ResourceGroup("mipmap-anydpi-v26", *switcherStyles.map { "photonest_icon_$it.xml" }.toTypedArray()),
            )
            // The launch background has the logo baked in at patch time, so it would show the old icon
            // for a moment on every cold start whatever icon is chosen. Replace it with a plain one.
            copyResources(
                SWITCHER_DIR,
                ResourceGroup("drawable", "quantum_launchscreen_photos.xml"),
                ResourceGroup("drawable-sw600dp", "quantum_launchscreen_photos.xml"),
            )
            // Android 12+ also draws its own launch icon. It comes from the home activity, not from the
            // launcher alias that was tapped, so give the launch theme an empty one. Fail safe: when the
            // launch theme is not found, nothing is changed.
            copyResources(SWITCHER_DIR, ResourceGroup("drawable", "photonest_splash_blank.xml"))
            // Empty stand-ins for the top-bar pinwheel and its spin-away animation (see iconSwitcherHeaderPatch).
            copyResources(SWITCHER_DIR, ResourceGroup("drawable-mdpi", "photonest_header_blank.png"))
            val spin = get("res/raw/$HEADER_SPIN.json")
            if (spin.exists()) {
                // Same size and length as the stock animation, with nothing drawn.
                val head = spin.readText().take(400)
                fun top(key: String, fallback: Int) = Regex("\"$key\":(\\d+)").find(head)?.groupValues?.get(1)?.toIntOrNull() ?: fallback
                get("res/raw/photonest_pinwheel_hidden.json").writeText(
                    "{\"v\":\"5.12.1\",\"fr\":${top("fr", 60)},\"ip\":${top("ip", 60)},\"op\":${top("op", 86)}," +
                        "\"w\":${top("w", 128)},\"h\":${top("h", 128)},\"nm\":\"hidden\",\"ddd\":0,\"assets\":[],\"layers\":[]}",
                )
            }
            decode("res/values/styles*.xml", "res/values-v*/styles*.xml")
            val stylesDir = get("res")
            if (stylesDir.isDirectory) {
                stylesDir.walkTopDown()
                    .onEnter { d -> d == stylesDir || d.name.startsWith("values", ignoreCase = true) }
                    .filter { f -> f.isFile && f.name.startsWith("styles", ignoreCase = true) && f.extension.equals("xml", ignoreCase = true) }
                    .filter { f -> f.readText().contains("name=\"$SPLASH_THEME\"") }
                    .toList()
                    .forEach { f ->
                        document("res/${f.relativeTo(stylesDir).invariantSeparatorsPath}").use { doc ->
                            val styles = doc.getElementsByTagName("style")
                            (0 until styles.length).mapNotNull { styles.item(it) as? Element }
                                .filter { it.getAttribute("name") == SPLASH_THEME }
                                .forEach { style ->
                                    val items = style.getElementsByTagName("item")
                                    val present = (0 until items.length).any { (items.item(it) as? Element)?.getAttribute("name") == SPLASH_ICON_ATTR }
                                    if (!present) {
                                        style.adoptChild("item") {
                                            setAttribute("name", SPLASH_ICON_ATTR)
                                            textContent = "@drawable/photonest_splash_blank"
                                        }
                                    }
                                }
                        }
                    }
            }
            document("AndroidManifest.xml").use { doc ->
                val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
                val aliases = app.getElementsByTagName("activity-alias")
                // Already added (the patch ran twice): leave the manifest as it is.
                if ((0 until aliases.length).any { (aliases.item(it) as? Element)?.getAttribute("android:name")?.startsWith(ICON_ALIAS_PREFIX) == true }) return@use
                val activities = app.getElementsByTagName("activity")
                val home = (0 until activities.length).mapNotNull { activities.item(it) as? Element }
                    .firstOrNull { it.getAttribute("android:name") == HOME_ACTIVITY } ?: return@use
                val categories = home.getElementsByTagName("category")
                // Fail safe: if stock no longer puts its launcher entry on the home activity, change nothing.
                val launcherCategory = (0 until categories.length).mapNotNull { categories.item(it) as? Element }
                    .firstOrNull { it.getAttribute("android:name") == LAUNCHER_CATEGORY }
                launcherCategory ?: return@use

                fun addAlias(suffix: String, enabled: Boolean, icon: String, roundIcon: String) {
                    app.adoptChild("activity-alias") {
                        setAttribute("android:name", ICON_ALIAS_PREFIX + suffix)
                        setAttribute("android:targetActivity", HOME_ACTIVITY)
                        setAttribute("android:enabled", if (enabled) "true" else "false")
                        // A launcher entry has to be exported; it only forwards to the home activity, which stock already exports.
                        setAttribute("android:exported", "true")
                        if (icon.isNotEmpty()) setAttribute("android:icon", icon)
                        if (roundIcon.isNotEmpty()) setAttribute("android:roundIcon", roundIcon)
                        home.getAttribute("android:label").takeIf { it.isNotEmpty() }?.let { setAttribute("android:label", it) }
                        adoptChild("intent-filter") {
                            adoptChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                            adoptChild("category") { setAttribute("android:name", LAUNCHER_CATEGORY) }
                        }
                    }
                }

                // The default alias carries the icon the app is patched with and is the only one enabled.
                addAlias("Default", true, home.getAttribute("android:icon"), home.getAttribute("android:roundIcon"))
                switcherStyles.forEach { style -> addAlias(aliasSuffix(style), false, "@mipmap/photonest_icon_$style", "@mipmap/photonest_icon_$style") }
                // Only now take the launcher entry off the home activity, so there is always exactly one visible entry.
                launcherCategory.parentNode.removeChild(launcherCategory)
            }
        }
    }
}
