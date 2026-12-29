package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val STYLES_CLASS = "Lapp/template/extension/waze/MapStyles;"
private val ACTIVITIES = listOf(
    "app.template.extension.waze.MapStylesActivity",
    "app.template.extension.waze.MapStyleEditorActivity",
)

/** Copies Waze's files from the APK to its own folder, if this version has not done so yet. */
private const val RESOURCES_CLASS = "Lcom/waze/resources/g;"

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * The step of Waze's start that copies the files. Waze waits for it before it starts the map.
 */
internal object CopyResourcesFingerprint : Fingerprint(
    definingClass = "Lcom/waze/ln;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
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
            val index = implementation!!.instructions.indexOfFirst {
                val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == RESOURCES_CLASS && reference.name == "a"
            }
            if (index < 0) throw PatchException("Could not find where Waze copies its files")

            addInstruction(index + 1, "invoke-static { }, $STYLES_CLASS->applyAtStart()V")
        }
    }
}
