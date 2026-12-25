package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val CONFIG = "Lapp/template/extension/EinkConfig;"
private const val MENU = "Lapp/template/extension/EinkMenu;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private object RegisterFingerprint : Fingerprint(
    definingClass = CONFIG, name = "register", returnType = "V", parameters = listOf("Ljava/lang/String;"),
)

/** Meldet einen Patch beim Menü „E-Ink" an. Jeder Patch hängt davon ab, das Menü zeigt so nur eingebaute. */
internal fun menuEntry(id: String) = patch {
    compatibleWith(COMPATIBILITY_BRAVE)

    extendWith("extensions/extension.mpe")

    execute {
        RegisterFingerprint.method.addInstructions(
            0,
            """
                const-string p0, "$id"
                invoke-static {p0}, $CONFIG->add(Ljava/lang/String;)V
            """
        )
    }
}

// Baut die Liste des Drei-Punkte-Menüs (Webseite und Tab-Übersicht). Erkennbar am Schlüssel für „Menü anpassen".
private object MenuListFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf(),
    strings = listOf("customizable_brave_menu_item_id_"),
)

// ChromeActivity: bekommt jeden angetippten Menüpunkt (ID, Bundle, Berührung).
private object MenuClickFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I", "Landroid/os/Bundle;", "L"),
    custom = { _, classDef -> classDef.methods.any { it.name == "onOptionsItemSelected" } },
)

private val settingsActivityPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_BRAVE)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("<application> not found")
            val activity = doc.createElement("activity")
            mapOf(
                "name" to "app.template.extension.EinkSettingsActivity",
                "exported" to "false",
                "theme" to "@android:style/Theme.DeviceDefault.Light.NoActionBar",
            ).forEach { (key, value) -> activity.setAttributeNS(ANDROID_NS, "android:$key", value) }
            application.appendChild(activity)
        }
    }
}

@Suppress("unused")
val menuPatch = patch(
    name = "E-Ink: Settings in the menu",
    description = "An E-Ink entry in the three-dot menu: switch built-in patches on and off and adjust them. English or German.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(settingsActivityPatch)

    extendWith("extensions/extension.mpe")

    execute {
        MenuListFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
            if (returns.isEmpty()) throw PatchException("Menu list has no return")
            returns.reversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                // Sprungziele zeigen auf die alte Stelle: dort den Aufruf hinsetzen, die Rückgabe dahinter.
                addInstructions(index + 1, "return-object v$register")
                replaceInstruction(index, "invoke-static/range {v$register .. v$register}, $MENU->extend(Ljava/lang/Object;)V")
            }
        }
        MenuClickFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, $MENU->selected(Ljava/lang/Object;I)Z
                move-result v0
                if-eqz v0, :original
                return v0
                :original
                nop
            """
        )
    }
}
