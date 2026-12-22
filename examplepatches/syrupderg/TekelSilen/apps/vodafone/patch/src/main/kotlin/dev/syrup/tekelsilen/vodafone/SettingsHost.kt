package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.settings.Brand
import app.reseam.patch.settings.Logo
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.settingsHost
import dev.syrup.tekelsilen.extension.bindings.SettingsSection

private object Files

private fun resource(path: String) = Files::class.java.getResource(path)!!.readText()

/** "Eraser" from the Solar icons, https://streamlinehq.com */
private val eraser = Vector.svg(resource("/brand/eraser.svg"))

private val tekelSilenBrand =
    Brand(name = "Tekel Silen", light = Brand.DEFAULT.light, dark = Brand.DEFAULT.dark, logo = Logo(eraser))

private const val SECTION_ID = "tekelSilenSection"
private const val ICON_NAME = "tekel_silen"
private const val BELOW = "app:layout_constraintTop_toBottomOf"

/** The eraser as an Android picture, for the row in the account menu. */
private val ICON =
    """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
${Regex("""d="([^"]+)"""").findAll(resource("/brand/eraser.svg")).joinToString("\n") {
        """    <path android:fillColor="#000000" android:pathData="${it.groupValues[1]}" />"""
    }}
</vector>
"""

val vodafoneSettings = settingsHost("vodafone") {
    compatibleWith(VODAFONE)
    brand(tekelSilenBrand)

    install {
        // Not a "drawable": the next free id of those is already used by pictures that are only in the split APKs.
        resources.addFile("xml", ICON_NAME, "res/xml/$ICON_NAME.xml", ICON.toByteArray())

        // Our section goes between "Ayarlar" and "İzin ve Gizlilik" in the account menu.
        resources.addId(SECTION_ID)
        val settingsId = resources.id("id", "mySettingsMenuList") ?: error("No settings in the account menu")
        val permissionsId = resources.id("id", "permissionTV") ?: error("No permissions in the account menu")
        val sectionId = resources.id("id", SECTION_ID)!!
        resources.editXml("layout", "fragment_my_account_mva") {
            val permissions = findByAttribute("android:id", "@0x%08x".format(permissionsId.toInt())).single()
            val section = createElement(SettingsSection.xmlName())
            section.setResourceRef("android:id", sectionId)
            section["android:layout_width"] = "match_parent"
            section["android:layout_height"] = "wrap_content"
            section["android:layout_marginTop"] = "8dp"
            section.setResourceRef(BELOW, settingsId)
            permissions.parent!!.insertBefore(section, permissions)
            permissions.setResourceRef(BELOW, sectionId)
        }
        log.info("Settings: fragment_my_account_mva opens the Tekel Silen settings below mySettingsMenuList.")
    }
}
