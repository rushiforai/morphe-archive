package app.czyeru.patches.tasks.misc.font

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import org.w3c.dom.Element
import java.io.File

/** TrueType (00 01 00 00, "true") and OpenType CFF ("OTTO") signatures. */
private val FONT_MAGICS = listOf(
    byteArrayOf(0, 1, 0, 0),
    "true".toByteArray(),
    "OTTO".toByteArray(),
)

private const val FONT_NAME = "czyeru_custom_font"
private const val FONT_RESOURCE = "@font/$FONT_NAME"

/** Where Compose's copy of the font sits in assets. The typeface loader reads the data, not the extension. */
private const val FONT_ASSET = "czyeru/$FONT_NAME"

private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val FONT_FIELD = "$PLATFORM_TYPEFACES->czyeruFont:$TYPEFACE"

/**
 * Tasks' app and dialog themes. ThemeBlack and Wallpaper inherit from Tasks, but each is set so
 * a theme that sets its own font later still gets this one.
 */
private val THEMES = listOf(
    "Tasks", "TasksBase", "ThemeBlack", "Wallpaper",
    "TasksDialog", "TasksDialogAlert", "TranslucentDialog", "EdgeToEdgeFloatingDialogTheme",
)

/**
 * Compose ignores theme fonts: its default and sans-serif text comes from PlatformTypefacesApi28.
 * The font is loaded once from assets when the app starts, and that factory then answers with it
 * in the weight and slant asked for. Serif, monospace and cursive text keep the system fonts.
 */
private val composeFontHookPatch = bytecodePatch {
    execute {
        mutableClassDefBy(PLATFORM_TYPEFACES).staticFields.add(
            ImmutableField(
                PLATFORM_TYPEFACES,
                "czyeruFont",
                TYPEFACE,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        // Typeface.Builder returns null or a fallback instead of throwing on a bad font, so a font
        // that fails to load leaves the system font in place rather than crashing at start.
        TasksApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;
                move-result-object v0
                new-instance v1, Landroid/graphics/Typeface${'$'}Builder;
                const-string v2, "$FONT_ASSET"
                invoke-direct { v1, v0, v2 }, Landroid/graphics/Typeface${'$'}Builder;-><init>(Landroid/content/res/AssetManager;Ljava/lang/String;)V
                invoke-virtual { v1 }, Landroid/graphics/Typeface${'$'}Builder;->build()$TYPEFACE
                move-result-object v0
                sput-object v0, $FONT_FIELD
            """,
        )

        // p0 is the family name (null for FontFamily.Default), p1 the FontWeight, p2 the style
        // (1 is italic). The custom path returns, so it may reuse p0 for the weight.
        CreateAndroidTypefaceFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    sget-object v0, $FONT_FIELD
                    if-eqz v0, :original
                    if-eqz p0, :custom
                    const-string v1, "sans-serif"
                    invoke-virtual { v1, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v1
                    if-eqz v1, :original
                    :custom
                    iget p0, p1, Landroidx/compose/ui/text/font/FontWeight;->weight:I
                    const/4 v1, 0x1
                    if-eq p2, v1, :italic
                    const/4 v1, 0x0
                    :italic
                    invoke-static { v0, p0, v1 }, $TYPEFACE->create(${TYPEFACE}IZ)$TYPEFACE
                    move-result-object v0
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }
    }
}

@Suppress("unused")
val customFontPatch = resourcePatch(
    name = "Custom font",
    description = "Replaces the app font with your own .ttf or .otf file, in both the Compose " +
        "screens and the older views. Compose text uses it on Android 9 and up.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TASKS)
    dependsOn(composeFontHookPatch)

    val fontPath by filePathOption(
        key = "fontPath",
        default = null,
        title = "Font file",
        description = "A .ttf or .otf font. It is stored inside the app.",
        required = true,
        allowedExtensions = listOf("ttf", "otf"),
    )

    execute {
        val source = File(fontPath ?: throw PatchException("Choose a font file."))
        if (!source.isFile) throw PatchException("Font file not found: $source")
        val magic = source.inputStream().use { it.readNBytes(4) }
        if (FONT_MAGICS.none { it.contentEquals(magic) }) {
            throw PatchException("$source is not a TrueType or OpenType font.")
        }

        // shortcut: the font is stored twice (res/font for XML themes, assets for Compose), fine for
        // a few hundred KB; load Compose's from the resource id if fonts get large.
        get("res/font/$FONT_NAME.${source.extension.lowercase()}").also { it.parentFile.mkdirs() }
            .let { source.copyTo(it, overwrite = true) }
        get("assets/$FONT_ASSET").also { it.parentFile.mkdirs() }
            .let { source.copyTo(it, overwrite = true) }

        // Tasks has no font resources, and the resource encoder cannot invent an id for a new type,
        // so register res/font under the next free type id.
        document("res/values/public.xml").use { document ->
            val resources = document.documentElement
            val publics = resources.getElementsByTagName("public")
            val ids = (0 until publics.length).map { (publics.item(it) as Element).getAttribute("id") }
            val maxType = ids.mapNotNull { it.removePrefix("0x").toLongOrNull(16) }
                .filter { it > 0xFFFF }
                .maxOfOrNull { (it shr 16) and 0xFF }
                ?: throw PatchException("No resource ids found in res/values/public.xml.")
            if (maxType >= 0xFF) throw PatchException("No free resource type id for fonts.")
            resources.appendChild(document.createElement("public").apply {
                setAttribute("id", "0x7f%02x0000".format(maxType + 1))
                setAttribute("type", "font")
                setAttribute("name", FONT_NAME)
            })
        }

        // A theme-level fontFamily is the default for every TextView and Button that does not set its own.
        // Both the framework and AppCompat attributes are set because AppCompat widgets read app:fontFamily.
        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            val found = (0 until styles.length).map { styles.item(it) as Element }
                .filter { it.getAttribute("name") in THEMES }
            val missing = THEMES - found.map { it.getAttribute("name") }.toSet()
            if (missing.isNotEmpty()) throw PatchException("Tasks themes not found in styles.xml: $missing")
            for (style in found) {
                val items = style.getElementsByTagName("item")
                val existing = (0 until items.length).map { items.item(it) as Element }
                for (name in listOf("android:fontFamily", "fontFamily")) {
                    val item = existing.firstOrNull { it.getAttribute("name") == name }
                        ?: document.createElement("item").also {
                            it.setAttribute("name", name)
                            style.appendChild(it)
                        }
                    item.textContent = FONT_RESOURCE
                }
            }
        }
    }
}
