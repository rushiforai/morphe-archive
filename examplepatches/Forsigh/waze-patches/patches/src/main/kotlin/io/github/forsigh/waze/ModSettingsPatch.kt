package io.github.forsigh.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

/** The runtime half of Alert distances, shipped as an extension dex. */
internal const val ALERT_DISTANCES_EXT = "Lio/github/forsigh/waze/extension/alertdistances/AlertDistances;"
internal const val ALERT_DISTANCES_MPE = "extensions/waze/alert-distances.mpe"
private const val SHEET_ACTIVITY = "io.github.forsigh.waze.extension.alertdistances.AlertDistancesActivity"

/** The sheet is an activity; extensions ship no manifest, so it is declared here. */
private val modSettingsSheetPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", SHEET_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            })
        }
    }
}

/**
 * The runtime side of the Alert distances sheet on 5.29: the settings-tree stubs of the extension
 * (`newRow`, `newPage`, `nodeId`) and the row view hook (`decorate()`). The sheet itself is opened
 * from the Forsigh Patches panel; this patch adds no entry of its own to Waze's settings page.
 *
 * 5.29 only: on 5.28 (told apart by [hasPartnerModel529], the check the audio-partner rows use) it
 * changes nothing, and Alert distances keeps its fixed, patch-time values there.
 */
internal val modSettingsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_WAZE)
    dependsOn(modSettingsSheetPatch)
    extendWith(ALERT_DISTANCES_MPE)

    execute {
        if (!hasPartnerModel529()) {
            patchLog("modSettingsPatch: not Waze 5.29 - no Mod settings entry")
            return@execute
        }
        val extension = mutableClassDefBy(ALERT_DISTANCES_EXT)
        writeRowStub(extension)
        writePageStub(extension, "FORSIGH_MOD_SETTINGS")
        writeNodeIdStub(extension)
        // No group-constructor hook: the sheet is opened from the Forsigh Patches panel, whose own
        // entry (forsighSettingsPatch) is the one row this bundle adds to Waze's settings page.
        hookNodeView(ALERT_DISTANCES_EXT)
        patchLog("modSettingsPatch: alert-distances sheet wired (no separate settings entry)")
    }
}

/**
 * Swaps the body of an extension stub for [smali], with [locals] registers before the parameters.
 * The stubs are compiled with no room for the calls Waze needs, hence a new method, not an insert.
 */
internal fun MutableClass.replaceStub(name: String, locals: Int, smali: String) {
    val old = methods.singleOrNull { it.name == name }
        ?: throw PatchException("extension stub $name not found in $type")
    val parameterRegisters = old.parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
    val method = MutableMethod(
        ImmutableMethod(
            type, name, old.parameters, old.returnType, old.accessFlags,
            emptySet(), emptySet(),
            ImmutableMethodImplementation(locals + parameterRegisters, emptyList(), emptyList(), emptyList()),
        ),
    )
    method.addInstructions(0, smali.trimIndent())
    methods.remove(old)
    methods.add(method)
}
