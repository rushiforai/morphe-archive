package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.addActivity
import me.toidicakhia.patches.util.requireLocalRegisters

private const val EXTRA_ACTIVITY_CLASS = "me.toidicakhia.extension.wifikey.WiFiKeyExtraActivity"
private const val EXTRA_ENTRY_CLASS = "Lme/toidicakhia/extension/wifikey/WiFiKeyExtraEntry;"
private const val MORE_DATA_BEAN_CLASS = "Lcom/lantern/settings/mine/MineBean\$DataBean;"

private fun addExtraStrings(path: String) {
    resourceXml(path, copy = false).use { xml ->
        if (xml.resourceOrNull("wifikey_extra_title") == null) {
            xml.root.appendChild("string") {
                setAttribute("name", "wifikey_extra_title")
                text = "WiFi Master Extra"
            }
        }
    }
}

private fun addMoreMenuItem() {
    val moreData = WiFiKeyMoreFragmentDataFingerprint.matchSingle().method
    moreData.requireLocalRegisters(1, "WiFi Master Extra")
    val instructions = moreData.implementation?.instructions
        ?: throw PatchException("NewAboutFragment.z has no implementation")
    val listStoreIndex = instructions.indexOfFirst { instruction ->
        val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
        field?.definingClass == MORE_DATA_BEAN_CLASS && field.name == "b"
    }
    if (listStoreIndex == -1) {
        throw PatchException("Could not find the Common Tools list store in NewAboutFragment.z")
    }
    moreData.addInstructions(
        listStoreIndex,
        """
            iget-object v3, p0, Lcom/halo/wifikey/wkui/fragment/Fragment;->a:Landroid/content/Context;
            invoke-static {v3, v2}, $EXTRA_ENTRY_CLASS->appendMoreItem(Landroid/content/Context;Ljava/util/ArrayList;)V
        """.trimIndent(),
    )
}

/**
 * Hidden always-on patch: unnamed so Morphe does not list it, and pulled in as a
 * dependency by wifiKeySignatureCheckPatch (which every WiFi Master patch
 * depends on). It adds the WiFi Master Extra tile (with the App Settings gear
 * icon) to the More tab's Common Tools grid and registers the Extra screen.
 */
@Suppress("unused")
val wifiKeyExtraPatch = patch(
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Register the full-screen Extra settings activity.
        document("AndroidManifest.xml").use {
            it.addActivity(
                name = EXTRA_ACTIVITY_CLASS,
                theme = "@android:style/Theme.Material.Light.NoActionBar",
            )
        }

        // Bind the Extra preferences as early as possible in the main process.
        WiFiKeyAppOnCreateFingerprint.matchSingle().method.addInstructions(
            0,
            "invoke-static {p0}, Lme/toidicakhia/extension/wifikey/WiFiKeyExtraEntry;->install(Landroid/content/Context;)V",
        )

        // Add the tile title string and append the Extra tile to the More tab
        // grid right after App Settings.
        addExtraStrings("res/values/strings.xml")
        addMoreMenuItem()
    }
}
