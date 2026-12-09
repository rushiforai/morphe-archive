package app.jofslash.patches.googledrive.theme

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/jofslash/extension/googledrive/BlackTheme;"

/** A Material 3 color scheme has more than 30 colors; a constructor with fewer isn't its main one. */
private const val MIN_COLORS = 30

/** The dark theme's background colors, with and without the wallpaper's colors (dynamic). */
private val BACKGROUND_COLOR =
    Regex("g?m3_sys_color_(dynamic_)?dark_(background|surface|surface_dim|surface_container(_low|_lowest)?)")

// Compose Material 3's ColorScheme, obfuscated. Its toString keeps the names of the colors.
internal object ColorSchemeToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("ColorScheme(primary="),
)

/** The screens made of Android views take the colors from the resources. */
private val blackThemeResourcePatch = resourcePatch {
    execute {
        var changed = 0
        // The dynamic colors have other values from Android 12 and from Android 14 on.
        listOf("values", "values-v31", "values-v34").forEach { folder ->
            document("res/$folder/colors.xml").use { document ->
                val colors = document.getElementsByTagName("color")
                for (i in 0 until colors.length) {
                    val color = colors.item(i) as Element
                    if (BACKGROUND_COLOR.matches(color.getAttribute("name"))) {
                        color.textContent = "#ff000000"
                        changed++
                    }
                }
            }
        }
        if (changed == 0) throw PatchException("Couldn't find the dark theme's colors")
    }
}

@Suppress("unused")
val blackThemePatch = bytecodePatch(
    name = "Black theme",
    description = "Makes the background and the file list pure black instead of dark gray in the dark theme, " +
            "which saves battery on OLED screens. Buttons and menus keep their colors.",
    default = false
) {
    category("App")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    extendWith("extensions/googledrive.mpe")
    dependsOn(blackThemeResourcePatch)

    execute {
        // The screens made with Compose, such as the file list, take them from the color scheme.
        val constructors = ColorSchemeToStringFingerprint.classDef.methods.filter { method ->
            AccessFlags.CONSTRUCTOR.isSet(method.accessFlags) &&
                    method.parameterTypes.count { it.toString() == "J" } >= MIN_COLORS
        }
        if (constructors.isEmpty()) throw PatchException("Couldn't find the color scheme's constructor")

        constructors.forEach { constructor ->
            // Parameters come last in the registers, after p0 (this). A long takes two registers.
            var register = 1
            val smali = buildString {
                constructor.parameterTypes.forEach { type ->
                    val wide = type.toString() == "J" || type.toString() == "D"
                    if (type.toString() == "J") {
                        appendLine("invoke-static/range { p$register .. p${register + 1} }, $EXTENSION_CLASS->black(J)J")
                        appendLine("move-result-wide p$register")
                    }
                    register += if (wide) 2 else 1
                }
            }
            constructor.addInstructions(0, smali)
        }
    }
}
