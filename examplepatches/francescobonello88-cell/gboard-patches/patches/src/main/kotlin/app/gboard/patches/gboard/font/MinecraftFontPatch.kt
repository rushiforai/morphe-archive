package app.gboard.patches.gboard.font

import app.gboard.patches.shared.Constants.GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

private const val FONT_ASSET = "minecraftia.ttf"

/** The font family Gboard ships with, which points at the one font file in the APK. */
private const val BUNDLED_FAMILY = "res/IXS.xml"

/** The one font file in the APK, used by [BUNDLED_FAMILY]. */
private const val BUNDLED_FONT = "res/dMC.ttf"

/** Every family that asks the Google Fonts provider for Google Sans Text. */
private val GOOGLE_SANS_TEXT_FAMILIES = listOf(
    "res/5Om.xml",
    "res/Y8f.xml",
    "res/aPB.xml",
    "res/ewK.xml",
    "res/lUL.xml",
    "res/wlf.xml",
)

/** Holds the class loader the font asset is read with. */
private object FontAsset

@Suppress("unused")
val minecraftFontPatch = patch(
    name = "Minecraft font",
    description = "Shows the keyboard and its suggestions in the Minecraftia pixel font instead of " +
        "Google Sans Text.",
) {
    compatibleWith(GBOARD)

    execute {
        val entries = listApkEntries("res/").toSet()

        if (BUNDLED_FAMILY !in entries || BUNDLED_FONT !in entries) {
            throw PatchException(
                "This Gboard version does not keep its bundled font where expected " +
                    "($BUNDLED_FAMILY, $BUNDLED_FONT), so the Minecraft font cannot be applied. " +
                    "It listed ${entries.size} res entries. Please report the Gboard version.",
            )
        }

        val families = GOOGLE_SANS_TEXT_FAMILIES.filter { it in entries }

        if (families.isEmpty()) {
            throw PatchException(
                "This Gboard version does not keep its Google Sans Text families where expected " +
                    "(none of ${GOOGLE_SANS_TEXT_FAMILIES.size} known names), so the Minecraft font " +
                    "cannot be applied. Please report the Gboard version.",
            )
        }

        // Read the bundled family as text, then use it in place of every Google Sans Text family.
        val bundledXml = resourceFile(BUNDLED_FAMILY).readText()

        families.forEach { family ->
            resourceFile(family, false).writeText(bundledXml)
        }

        // The font file those families now point at.
        val minecraftBytes = FontAsset::class.java.classLoader
            .getResourceAsStream(FONT_ASSET)
            ?.use { it.readBytes() }
            ?: throw PatchException("$FONT_ASSET is missing from the patches bundle.")

        resourceFile(BUNDLED_FONT, false).writeBytes(minecraftBytes)
    }
}
