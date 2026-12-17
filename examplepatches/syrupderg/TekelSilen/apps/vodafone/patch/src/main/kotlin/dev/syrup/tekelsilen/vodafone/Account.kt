package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.Filters
import dev.syrup.tekelsilen.extension.bindings.Settings
import dev.syrup.tekelsilen.extension.bindings.SettingsActivity
import dev.syrup.tekelsilen.extension.bindings.SettingsSection

/** Fills the account menu. */
private const val ACCOUNT_MENU = "vw.s3"
private const val MENU_ITEM = "com.vodafone.selfservis.core.model.squad.growth.profile.Item"

/** The settings, the permissions and the security section. */
private const val SECTIONS = 3

val fixAccountMenu = patch(PatchStrings.fixAccountMenu) {
    description(PatchStrings.fixAccountMenuDescription)
    compatibleWith(VODAFONE)

    execute {
        // The app finds the entries of a section by comparing the name that the server sent with its own title.
        // Those differ if the app has to fall back to English titles.
        val comparisons =
            methodOf(ACCOUNT_MENU, "c")
                .points("sectionName") { invokeVirtual { owner(MENU_ITEM); name("getAccountType") } }.all
                .map { it.next { invokeStatic { name("areEqual") } } }
        check(comparisons.map { it.index }.distinct().size == SECTIONS && comparisons.size == SECTIONS) {
            "Unexpected sections in the account menu"
        }
        comparisons.forEach { it.redirectTo(Filters.isMenuSection) }
    }
}

private const val SECTION_ID = "tekelSilenSection"
private const val ICON_NAME = "tekel_silen"
private const val BELOW = "app:layout_constraintTop_toBottomOf"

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

/** The name of an extension class as XML files write it. */
private fun ExtClass.xmlName() = descriptor.removeSurrounding("L", ";").replace('/', '.')

val settingsMenu = patch(PatchStrings.settingsMenu) {
    description(PatchStrings.settingsMenuDescription)
    compatibleWith(VODAFONE)

    execute {
        Settings.hasPage.implement { returnTrue() }
        manifest.addActivity(SettingsActivity.xmlName()) { this["android:theme"] = "@style/AppTheme" }
        // Not a "drawable": the next free id of those is already used by pictures that are only in the split APKs.
        resources.addFile("xml", ICON_NAME, "res/xml/$ICON_NAME.xml", ICON.toByteArray())

        // Our section goes between "Ayarlar" and "İzin ve Gizlilik".
        resources.addId(SECTION_ID)
        val settingsId = resources.id("id", "mySettingsMenuList") ?: error("No settings in the account menu")
        val permissionsId = resources.id("id", "permissionTV") ?: error("No permissions in the account menu")
        val sectionId = resources.id("id", SECTION_ID)!!
        resources.editXml("layout", "fragment_my_account_mva") {
            val next = findByAttribute("android:id", "@0x%08x".format(permissionsId.toInt())).single()
            val section = createElement(SettingsSection.xmlName())
            section.setResourceRef("android:id", sectionId)
            section["android:layout_width"] = "match_parent"
            section["android:layout_height"] = "wrap_content"
            section["android:layout_marginTop"] = "8dp"
            section.setResourceRef(BELOW, settingsId)
            next.parent!!.insertBefore(section, next)
            findByAttribute("android:id", "@0x%08x".format(permissionsId.toInt())).single()
                .setResourceRef(BELOW, sectionId)
        }
    }
}
