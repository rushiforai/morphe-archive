package app.template.patches.firefox

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val EXTENSION = "Lapp/template/extension/Shortcuts;"

private fun vector(path: String) =
    """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path android:fillColor="#FFFFFFFF" android:pathData="$path" />
</vector>
"""

private val shortcutsRowPatch = resourcePatch {
    execute {
        var packageName = ""
        document("AndroidManifest.xml").use { packageName = it.documentElement.getAttribute("package") }

        // Material icons for the two rows.
        mapOf(
            "shortcuts" to "M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z",
            "header" to "M4 4h16v4H4zM4 11h16v2H4zM4 16h10v2H4z",
        ).forEach { (name, path) ->
            resourceFile("res/drawable/fxmods_row_$name.xml", false).apply {
                parentFile!!.mkdirs()
                writeText(vector(path))
            }
        }

        // Firefox's on/off switch becomes a row that opens the Shortcuts page.
        document("res/xml/home_preferences.xml").use { xml ->
            val all = xml.documentElement.getElementsByTagName("*")
            val built = (0 until all.length).map { all.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key").endsWith("/pref_key_show_top_sites") }
                ?: throw PatchException("Shortcuts switch not found.")
            val row = xml.createElement("androidx.preference.Preference")
            row.setAttribute("android:key", "fxmods_shortcuts")
            row.setAttribute("android:title", "Shortcuts")
            row.setAttribute("android:summary", "Icons, labels, size and shape")
            row.setAttribute("android:icon", "@drawable/fxmods_row_shortcuts")
            val intent = xml.createElement("intent")
            intent.setAttribute("android:action", "shortcuts")
            intent.setAttribute("android:targetPackage", packageName)
            intent.setAttribute("android:targetClass", PICKER)
            row.appendChild(intent)
            // The header's own page sits just above.
            val header = row.cloneNode(true) as Element
            header.setAttribute("android:key", "fxmods_header")
            header.setAttribute("android:title", "Homepage header and search")
            header.setAttribute("android:summary", "Firefox icon, name and search bar position")
            header.setAttribute("android:icon", "@drawable/fxmods_row_header")
            (header.getElementsByTagName("intent").item(0) as Element)
                .setAttribute("android:action", "header")
            built.parentNode.insertBefore(header, built)
            built.parentNode.insertBefore(row, built)
            built.setAttribute("android:layout", "@layout/fxmods_hidden")

            // These have their switches on the Shortcuts page now.
            listOf("enable_contile", "show_top_frecent_sites")
                .forEach { name ->
                    (0 until all.length).map { all.item(it) as Element }
                        .firstOrNull { it.getAttribute("android:key").endsWith("/pref_key_$name") }
                        ?.setAttribute("android:layout", "@layout/fxmods_hidden")
                }
        }
    }
}

@Suppress("unused")
val shortcutsPagePatch = patch(
    name = "Shortcuts page",
    description = "Turn shortcuts, their names and their circles on or off.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)
    // The size and roundness sliders work through the icon patch, so it always comes along.
    dependsOn(shortcutsRowPatch, shortcutIconsPatch, composeViewsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Firefox's wordmark gives way to the person's own icon and name choice.
        val header = mutableClassDefBy("Lorg/mozilla/fenix/home/ui/WordmarkAndLogoKt;").methods
            .firstOrNull { it.name.startsWith("WordmarkAndLogo") }
            ?: throw PatchException("Homepage wordmark not found.")
        header.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1, p2 }, Lapp/template/extension/Header;->draw(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :usual
                return-void
            """,
            ExternalLabel("usual", header.getInstruction(0)),
        )

        // The header keeps 40dp free above the search bar; the position slider changes that.
        val homepage = mutableClassDefBy("Lorg/mozilla/fenix/home/ui/HomepageHeaderKt;").methods
            .firstOrNull { it.name == "HomepageHeader" } ?: throw PatchException("HomepageHeader not found.")
        val gap = homepage.implementation!!.instructions.indexOfFirst {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == 40.0f.toRawBits()
        }
        if (gap < 0) throw PatchException("Header spacing not found.")
        val spacing = homepage.getInstruction<OneRegisterInstruction>(gap).registerA
        homepage.addInstructions(
            gap + 1,
            """
                invoke-static { }, Lapp/template/extension/Header;->bottom()F
                move-result v$spacing
            """,
        )

        // The 8dp above the header moves it, along with everything under it.
        val above = homepage.implementation!!.instructions.indexOfFirst {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == 8.0f.toRawBits()
        }
        if (above < 0) throw PatchException("Header top spacing not found.")
        val start = homepage.getInstruction<OneRegisterInstruction>(above).registerA
        homepage.addInstructions(
            above + 1,
            """
                invoke-static { }, Lapp/template/extension/Header;->top()F
                move-result v$start
            """,
        )

        val methods = mutableClassDefBy("Lorg/mozilla/fenix/home/topsites/TopSitesKt;").methods
        fun method(name: String) = methods.firstOrNull { it.name.startsWith(name) }
            ?: throw PatchException("$name not found.")

        method("TopSiteItemText-").addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION->label(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
            """,
        )
        // The card's 6dp shadow: ask before it is made.
        val card = method("TopSiteFaviconCard-")
        val six = card.implementation!!.instructions.indexOfFirst {
            (it as? NarrowLiteralInstruction)?.narrowLiteral == 6.0f.toRawBits()
        }
        if (six < 0) throw PatchException("Shortcut shadow not found.")
        val register = card.getInstruction<OneRegisterInstruction>(six).registerA
        card.addInstructions(
            six + 1,
            """
                invoke-static { v$register }, $EXTENSION->elevation(F)F
                move-result v$register
            """,
        )

        // First two arguments: the circle's size and the icon's clipping box.
        method("TopSiteFaviconCard-").addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $EXTENSION->frame(F)F
                move-result p0
                invoke-static/range { p1 .. p1 }, $EXTENSION->favicon(F)F
                move-result p1
            """,
        )

        // Arguments: two sizes, a number, then the circle's color (two registers).
        method("TopSiteFaviconCard-").addInstructions(
            0,
            """
                invoke-static/range { p3 .. p4 }, $EXTENSION->card(J)J
                move-result-wide p3
            """,
        )
    }
}
