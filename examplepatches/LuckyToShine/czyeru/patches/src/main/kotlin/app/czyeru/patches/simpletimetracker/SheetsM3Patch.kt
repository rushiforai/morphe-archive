package app.czyeru.patches.simpletimetracker

import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private const val SHEET_CORNER = "28dp"

@Suppress("unused")
val sheetsM3Patch = resourcePatch(
    name = "Material 3 bottom sheets",
    description = "Gives bottom sheets 28dp Material 3 top corners and a drag handle in place of the chevron.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    execute {
        // Only the corners change; the fill color stays the @color the AMOLED patch rewrites.
        for (name in listOf("bg_rounded_bottom_sheet", "bg_rounded_bottom_sheet_dark")) {
            document("res/drawable/$name.xml").use { doc ->
                val corners = doc.getElementsByTagName("corners").item(0) as? Element
                    ?: throw PatchException("$name has no corners element.")
                corners.setAttribute("android:topLeftRadius", SHEET_CORNER)
                corners.setAttribute("android:topRightRadius", SHEET_CORNER)
            }
        }

        // Every sheet layout shows dialog_arrow at the top, tinted with appContrastColor. A 32x4dp handle at 40%
        // alpha in the same 24dp tall box keeps the sheet spacing; the tint keeps the alpha.
        val handle = get("res/drawable/dialog_arrow.xml")
        if (!handle.exists()) throw PatchException("res/drawable/dialog_arrow.xml not found.")
        handle.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="32dp"
                android:height="24dp"
                android:viewportWidth="32"
                android:viewportHeight="24">
                <path
                    android:fillColor="#66000000"
                    android:pathData="M2,10h28a2,2 0,0 1,0 4h-28a2,2 0,0 1,0 -4z"/>
            </vector>
            """.trimIndent()
        )
    }
}
