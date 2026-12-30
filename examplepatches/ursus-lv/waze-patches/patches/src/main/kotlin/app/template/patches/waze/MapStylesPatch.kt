package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val STYLES_CLASS = "Lapp/template/extension/waze/MapStyles;"
private val ACTIVITIES = listOf(
    "app.template.extension.waze.MapStylesActivity",
    "app.template.extension.waze.MapStyleEditorActivity",
)

/**
 * Copies Waze's files from the APK to its own folder, if this version has not done so yet.
 */
internal object PrepareResourcesFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
    strings = listOf("Resources extraction unnecessary"),
)

/**
 * The step of Waze's start that copies the files. Waze waits for it before it starts the map.
 */
internal object CopyResourcesFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(reference = { PrepareResourcesFingerprint.originalMethod }),
    ),
)

/**
 * Adds the pages that show and edit the styles. They set their own theme.
 */
private val mapStylesManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            ACTIVITIES.forEach { activity ->
                application.appendChild(
                    manifest.createElement("activity").apply {
                        setAttribute("android:name", activity)
                        setAttribute("android:exported", "false")
                    }
                )
            }
        }
    }
}

@Suppress("unused")
val mapStylesPatch = patch(
    name = "Map styles",
    description = "Needs \"Patch settings\", which is added automatically if it is not selected.\n\n" +
        "Adds a \"Map Styles Editor\" page to \"Ursus patch settings\", which edits the main colors " +
        "and widths of the light, dark and map editors styles, and exports and imports all values as a JSON file.",
    default = true
) {
    category("Themes & map styles")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch, mapStylesManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        CopyResourcesFingerprint.method.apply {
            val index = CopyResourcesFingerprint.instructionMatches.single().index
            addInstruction(index + 1, "invoke-static { }, $STYLES_CLASS->applyAtStart()V")
        }
    }
}
