package app.morphe.patches.omnivox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.matchSingle
import app.morphe.patches.omnivox.OmnivoxConstants.ASSET_DIR
import app.morphe.patches.omnivox.OmnivoxConstants.COMPATIBILITY_OMNIVOX
import app.morphe.patches.omnivox.OmnivoxConstants.EXTENSION_CLASS

// Derived from the compatibility declaration so the two cannot drift apart.
private val STOCK_ID = requireNotNull(COMPATIBILITY_OMNIVOX.packageName)
private val STOCK_NAME = COMPATIBILITY_OMNIVOX.name ?: "Omnivox"

// The vendor id with a suffix, the scheme Morphe's clone patch uses (.morphe). A suffix
// keeps the id recognisable as "this app, patched" and avoids a vendor-branded namespace.
private val DEFAULT_ID = "$STOCK_ID.z0xca"

/** A blank option falls back to the default; a value equal to the stock id is refused. */
private val APP_ID_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val LABEL_FILES = listOf(
    "res/values/strings.xml",
    "res/values-fr/strings.xml",
    "res/values-es/strings.xml",
)

/** Files bundled with this patch, read from the classpath and written into the APK assets. */
private object Payload {
    private val loader = Payload::class.java.classLoader

    fun read(name: String): ByteArray =
        (loader.getResourceAsStream("omnivox/$name")
            ?: throw PatchException("omnivox/$name is missing from the patch bundle"))
            .use { it.readBytes() }
}

// The Avis tab is the fifth entry the SPA builds from the account's service list.
private const val AVIS_RULE =
    "#divFooter #zoneIcones div[data-module^=\"Commentaire\"]{display:none !important}"

// The vendor sets top:53px and bottom:0 on the same fixed element, so top wins.
private val BOTTOM_RULES = """
html body #divFooter{top:auto !important;bottom:0 !important;border-top:1px solid #23252a !important;border-bottom:0 !important}
html body.Look_Android_Natif:not(.Look_Tablet){padding-top:53px !important;padding-bottom:60px !important}
html body.Look_Android_Natif:not(.Look_Tablet).FooterHidden{padding-bottom:0 !important}
""".trimIndent()

@Suppress("unused")
val omnivoxDarkTheme = patch(
    name = "Dark theme",
    description = "Always-dark colours for every page the Omnivox app renders. The colours are " +
        "decided at runtime by a small script, so the SPA modules and the legacy pages both go " +
        "dark without any layout, spacing or type change. The two tab options below do move the " +
        "vendor's own tab row; the theme itself moves nothing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OMNIVOX)

    val hideAvisTab by booleanOption(
        key = "hideAvisTab",
        default = true,
        title = "Hide the Avis tab",
        description = "Removes the fifth tab from the bottom row. The Commentaire module itself " +
            "stays reachable from Services.",
    )

    val bottomTabRow by booleanOption(
        key = "bottomTabRow",
        default = true,
        title = "Tab row at the bottom",
        description = "The vendor CSS asks for a bottom row and then loses the rule to top:53px. " +
            "Turn this off to keep the row under the header.",
    )

    val installBeside by booleanOption(
        key = "installBeside",
        default = true,
        title = "Install beside the stock app",
        description = "Renames the package id and its provider authorities so the patched app " +
            "installs next to the Play Store app, with its own session. Turn this off to replace " +
            "the stock app instead.",
    )

    val packageId by stringOption(
        key = "packageId",
        default = DEFAULT_ID,
        title = "Package name",
        description = "The id the patched copy installs under. The stock id is refused, the " +
            "vendor id with a suffix is the convention.",
        required = true,
    ) { it != null && it.matches(APP_ID_REGEX) && it != STOCK_ID }

    val appLabel by stringOption(
        key = "appLabel",
        default = STOCK_NAME,
        title = "App name",
        description = "Name shown on the launcher. The vendor name by default; the copy is " +
            "told apart by its package name, not by this.",
    ) {
        // XML or the resource encoder would reinterpret a backslash, a quote or a control
        // character. Keep the label plain text.
        it.isNullOrBlank() || it.none { c -> c == '\\' || c == '"' || c == '<' || c == '&' || c < ' ' }
    }

    // The extension module of this repository holds app.z0xca.extension.Dark; it is
    // merged into the app dex. R8 keeps everything, see extensions/proguard-rules.pro.
    extendWith("extensions/omnivox.mpe")

    execute {
        resourceFile("$ASSET_DIR/dark.css", false).writeBytes(Payload.read("dark.css"))
        resourceFile("$ASSET_DIR/dark.js", false).writeBytes(Payload.read("dark.js"))

        // Empty when both trims are off; the extension treats an empty string as "no trims".
        val tweaks = buildList {
            if (hideAvisTab == true) add(AVIS_RULE)
            if (bottomTabRow == true) add(BOTTOM_RULES)
        }.joinToString("\n")
        resourceFile("$ASSET_DIR/tweaks.css", false).writeText(tweaks)

        if (installBeside == true) {
            renamePackage(effectiveId(packageId), effectiveLabel(appLabel))
        }

        // Every page load of all three WebView activities goes through this method. p1 is the
        // WebView. matchSingle() throws unless exactly one method matches, so a release with a
        // second onPageFinished override fails the patch instead of getting half of the theme.
        val target = OnPageFinishedFingerprint.matchSingle()
        target.method.addInstructions(
            0,
            "invoke-static {p1}, $EXTENSION_CLASS->inject(Landroid/webkit/WebView;)V",
        )
    }
}

/**
 * Mirror of what the standalone APK build does by hand.
 *
 * The package id lives in four places in this app: the manifest's `package` attribute and three
 * provider authorities (file provider, Firebase init, Firebase perf). Two installed apps cannot
 * share an authority, so all four move together or the install fails with
 * INSTALL_FAILED_CONFLICTING_PROVIDER.
 *
 * The resource table follows on its own: the patcher reads the manifest's package attribute when
 * it rebuilds and renames the resource package and its references to match.
 *
 * Component `android:name` values are deliberately untouched, they point at classes in the
 * vendor DEX and must not change.
 */
private fun renamePackage(newId: String, newLabel: String) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val root = manifest.root
        val original = root.attribute("package")
            ?: throw PatchException("AndroidManifest.xml has no package attribute")
        if (original == newId) return@use

        root.setAttribute("package", newId)

        root.elements("provider").forEach { provider ->
            val authorities = provider.attribute("android:authorities")
            if (authorities != null && authorities.startsWith("$original.")) {
                provider.setAttribute("android:authorities", newId + authorities.removePrefix(original))
            }
        }
    }

    // The label is a resource with translated copies: the store bundle repeats app_name in its
    // French and Spanish splits, so renaming only the default leaves a French device on
    // "Omnivox".
    LABEL_FILES.forEach { path -> setLabel(path, newLabel) }
}

/**
 * Sets app_name in one values file of the APK, without replacing the rest of that file.
 *
 * Only a locale the APK actually ships is touched. A locale it does not have needs no override:
 * Android falls back to the default app_name, which this patch already sets. Trying to create the
 * missing file is what broke the first real run: resourceFile() hands back a File whose directory
 * does not exist, and writeText throws FileNotFoundException.
 */
private fun setLabel(path: String, label: String) {
    val xml = try {
        resourceXml(path)
    } catch (e: PatchException) {
        return
    }

    xml.use { document ->
        document.elements("string")
            .firstOrNull { it.attribute("name") == "app_name" }
            ?.text = label
    }
}

private fun effectiveId(raw: String?): String {
    val id = raw?.trim().orEmpty().ifEmpty { DEFAULT_ID }
    if (id == STOCK_ID) {
        throw PatchException(
            "Package id must differ from $STOCK_ID, otherwise the renamed app cannot install " +
                "next to the stock one. Turn off 'Install beside the stock app' instead.",
        )
    }
    if (!APP_ID_REGEX.matches(id)) {
        throw PatchException("Not a valid Android application id: $id")
    }
    return id
}

private fun effectiveLabel(raw: String?): String =
    raw?.trim().orEmpty().ifEmpty { STOCK_NAME }
