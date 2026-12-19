package app.larptok.patches.hub

import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val HUB = "Lapp/larptok/extension/hub/LarptokHub;"

private object LarptokHubStrings
private const val HUB_ACTIVITY = "app.larptok.extension.hub.LarptokHubActivity"
private const val HUB_TITLE = "Larptok Hub"
private const val RESTART_ACTIVITY = "app.larptok.extension.hub.RestartActivity"

/**
 * The Larptok note for the settings row, 24 dp: TikTok's row icons are vectors it tints itself.
 * The path is Larptok's own note (also in IconResources), moved so its middle sits in the middle.
 */
private const val NOTE_VECTOR = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="48"
    android:viewportHeight="48">
    <group android:translateX="-30" android:translateY="-30">
        <path
            android:fillColor="#FF161823"
            android:pathData="M55.7,32.1L55.7,62.4A7.6,7.6 0 1 1 48.1,54.8L48.1,49.4A13,13 0 1 0 61.1,62.4L61.1,45.3C64.3,47.62 68.1,48.93 72.2,48.9L72.2,42.9C66.5,42.4 61.9,37.8 61.4,32.1Z"/>
    </group>
</vector>
"""

/** Declares the Hub page, so it is our own activity instead of a borrowed TikTok one. */
private val larptokHubManifestPatch = resourcePatch {
    execute {
        decode("res/**")
        val res = get("res")
        // The logo for the Hub's header and the note for the settings row.
        val logo = LarptokHubStrings::class.java.classLoader.getResourceAsStream("larptok/larptok_logo.webp")
            ?: throw PatchException("Larptok Hub: larptok_logo.webp is missing from the patches.")
        java.io.File(res, "drawable-nodpi").mkdirs()
        logo.use { input -> java.io.File(res, "drawable-nodpi/larptok_logo.webp").outputStream().use { input.copyTo(it) } }
        java.io.File(res, "drawable/larptok_note.xml").apply { parentFile.mkdirs() }.writeText(NOTE_VECTOR)

        document("AndroidManifest.xml").use { xml ->
            val application = xml.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Larptok Hub: the manifest has no <application>.")
            val activity = xml.createElement("activity")
            activity.setAttribute("android:name", HUB_ACTIVITY)
            activity.setAttribute("android:exported", "false")
            application.appendChild(activity)
            // Restarts TikTok from a process of its own (Hub: "Neu starten").
            val restart = xml.createElement("activity")
            restart.setAttribute("android:name", RESTART_ACTIVITY)
            restart.setAttribute("android:exported", "false")
            restart.setAttribute("android:process", ":larptok_restart")
            restart.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            restart.setAttribute("android:excludeFromRecents", "true")
            application.appendChild(restart)
        }
    }
}

@Suppress("unused")
val larptokHubPatch = bytecodePatch(
    name = "Larptok Hub",
    description = "Adds a Larptok Hub entry at the bottom of Settings and privacy. This app uses code from Morphe.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Title: the hidden row's state hard-codes "What's New".
        WhatsNewStateConstructorFingerprint.method.apply {
            val index = implementation!!.instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING && it.getReference<StringReference>()?.string == WHATS_NEW_TITLE
            }
            if (index < 0) throw PatchException("Larptok Hub: \"$WHATS_NEW_TITLE\" not found in the row state.")
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$HUB_TITLE\"")
            // Icon: the row's vector icon becomes the Larptok note.
            implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .asReversed()
                .forEach { addInstructions(it, "invoke-static/range { p0 .. p0 }, $HUB->brandRow(Ljava/lang/Object;)V") }
        }

        // Click: open the Hub instead of TikTok's internal What's New page.
        WhatsNewCellClickFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HUB->open(Landroid/content/Context;)V
                return-void
            """,
        )

        // Visibility: after every sort of the settings rows, move the row to the very bottom.
        // The reference Settings patch inserts at the same spot to put its row first; both
        // only rewrite the list register, so either order works.
        SettingsRowsFingerprint.method.apply {
            val sites = rowsSortIndices()
            sites.sortedDescending().forEach { sort ->
                val moveResult = getInstruction(sort + 1)
                if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
                    throw PatchException("Larptok Hub: the settings rows sort at $sort has no move-result-object.")
                }
                val list = (moveResult as OneRegisterInstruction).registerA
                addInstructions(
                    sort + 2,
                    """
                        invoke-static/range { v$list .. v$list }, $HUB->appendHubRow(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$list
                    """,
                )
            }
        }
    }
}
