package dev.syrup.tekelsilen.patches.vodafone.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.SETTINGS
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import org.w3c.dom.Element

private const val SETTINGS_PAGE = "dev.syrup.tekelsilen.extension.SettingsActivity"
private const val SETTINGS_SECTION = "dev.syrup.tekelsilen.extension.SettingsSection"
private const val SECTION_ID = "tekelSilenSection"
private const val BELOW = "app:layout_constraintTop_toBottomOf"

private const val ICON_NAME = "tekel_silen"

/** tekelsilen.svg as an Android picture. "Eraser" from the Solar icons, https://streamlinehq.com */
private const val ICON =
    """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#000000"
        android:pathData="M11.4096 5.50506C13.0796 3.83502 13.9146 3 14.9522 3c1.0377 0 1.8727 0.83502 3.5427 2.50506C20.165 7.1751 21 8.01013 21 9.04776c0 1.03764 -0.835 1.87264 -2.5051 3.54264l-4.1932 4.1933 -7.08536 -7.08542 4.19326 -4.19322Z" />
    <path android:fillColor="#000000"
        android:pathData="m6.1557 10.759 7.0854 7.0853 -0.6507 0.6506c-0.3777 0.3778 -0.7127 0.7128 -1.017 1.0051H21c0.4142 0 0.75 0.3358 0.75 0.75s-0.3358 0.75 -0.75 0.75H9c-1.01577 -0.0253 -1.8506 -0.8607 -3.49494 -2.5051C3.83502 16.8249 3 15.9899 3 14.9522c0 -1.0376 0.83502 -1.8726 2.50506 -3.5426l0.65064 -0.6506Z" />
</vector>
"""

@Suppress("unused")
val settingsPatch =
    patch(
        name = "Settings menu",
        description = "Adds \"Tekel Silen\" to the account menu, where the other patches can be switched " +
            "on and off.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            methodOf(SETTINGS, "hasPage").addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )

            document("AndroidManifest.xml").use { manifest ->
                val application = manifest.getElementsByTagName("application").item(0) as Element
                application.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", SETTINGS_PAGE)
                        setAttribute("android:exported", "false")
                        setAttribute("android:theme", "@style/AppTheme")
                    },
                )
            }

            resourceFile("res/drawable/$ICON_NAME.xml").writeText(ICON)

            // Our section goes between "Ayarlar" and "İzin ve Gizlilik".
            document("res/layout/fragment_my_account_mva.xml").use { menu ->
                val elements = menu.getElementsByTagName("*")
                val views = (0 until elements.length).map { elements.item(it) as Element }
                fun find(name: String) =
                    views.firstOrNull { it.getAttribute("android:id").endsWith("id/$name") }
                        ?: throw PatchException("$name not found in the account menu")

                val next = find("permissionTV")
                next.parentNode.insertBefore(
                    menu.createElement(SETTINGS_SECTION).apply {
                        setAttribute("android:id", "@+id/$SECTION_ID")
                        setAttribute("android:layout_width", "match_parent")
                        setAttribute("android:layout_height", "wrap_content")
                        setAttribute("android:layout_marginTop", "8dp")
                        setAttribute(BELOW, find("mySettingsMenuList").getAttribute("android:id"))
                    },
                    next,
                )
                next.setAttribute(BELOW, "@+id/$SECTION_ID")
            }
        }
    }
