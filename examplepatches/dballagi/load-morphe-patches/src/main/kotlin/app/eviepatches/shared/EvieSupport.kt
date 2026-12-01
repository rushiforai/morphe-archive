package app.eviepatches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element

internal const val ANDROID = "http://schemas.android.com/apk/res/android"
internal const val EVIE_EXTENSION = "Lapp/eviepatches/extension/EvieUi;"
internal const val BACKUP_ACTIVITY = "app.eviepatches.extension.EvieBackupActivity"

private fun compatibility(minSdk: Int) = Compatibility(
    name = "Evie Launcher",
    packageName = "is.shortcut",
    apkFileType = ApkFileType.APK,
    signatures = setOf("667505c6015088340bebb40817fc8154b61dd80fac8dda7262d76fdb54641189"),
    targets = listOf(AppTarget(version = "2.14.8", versionCode = 21408000, minSdk = minSdk)),
)

internal val evieCompatibility = compatibility(26)
internal val evieBackupCompatibility = compatibility(30)

private fun ResourcePatchContext.requireMinimumSdk(minimum: Int) {
    document("AndroidManifest.xml").use { manifest ->
        val root = manifest.documentElement
        val sdk = manifest.getElementsByTagName("uses-sdk").item(0) as? Element
            ?: manifest.createElement("uses-sdk").also { root.insertBefore(it, root.firstChild) }
        val declared = sdk.getAttributeNS(ANDROID, "minSdkVersion")
        val current = if (declared.isEmpty()) 1 else declared.toIntOrNull()
            ?: throw PatchException("Unknown Evie minimum SDK: $declared")
        if (current < minimum) sdk.setAttributeNS(ANDROID, "android:minSdkVersion", minimum.toString())
    }
}

internal val evieMinimumSdkPatch = resourcePatch {
    execute { requireMinimumSdk(26) }
}

internal object EvieResources {
    fun read(path: String): ByteArray = javaClass.getResourceAsStream("/$path")?.use { it.readBytes() }
        ?: throw PatchException("Evie support resource missing: $path")
}

internal val evieExtensionPatch = bytecodePatch {
    dependsOn(evieMinimumSdkPatch)
    extendWith("evie-extension.dex")
}

internal val evieSettingsPatch = bytecodePatch {
    dependsOn(evieExtensionPatch)
    execute {
        val bind = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/settings/SettingsFragment\$SettingsSection;",
        ).methods.single { it.name == "onBindItemViewHolder" }
        bind.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2}, Lapp/eviepatches/extension/EvieSettings;->bind(Ljava/lang/Object;Ljava/lang/Object;I)Z
            move-result v0
            if-eqz v0, :original_settings_item
            return-void
        """, ExternalLabel("original_settings_item", bind.implementation!!.instructions.first()))
    }
}

internal val evieFolderRenderingPatch = bytecodePatch {
    dependsOn(evieExtensionPatch)
    execute {
        val folder = mutableClassDefBy("Lcom/voxel/launcher3/FolderIcon;")
        val preview = folder.methods.single { it.name == "drawPreviewItem" }
        preview.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }.reversed().forEach {
                preview.addInstructions(it, "invoke-static {}, Lapp/eviepatches/extension/FolderRendering;->end()V")
            }
        preview.addInstructions(0,
            "invoke-static {p0, p1}, Lapp/eviepatches/extension/FolderRendering;->begin(Landroid/view/View;Landroid/graphics/Canvas;)V")
    }
}

internal val evieBackupManifestPatch = resourcePatch {
    execute {
        requireMinimumSdk(30)
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val activity = manifest.createElement("activity").apply {
                setAttributeNS(ANDROID, "android:name", BACKUP_ACTIVITY)
                setAttributeNS(ANDROID, "android:exported", "false")
                setAttributeNS(ANDROID, "android:configChanges", "orientation|screenSize|keyboardHidden|uiMode")
                setAttributeNS(ANDROID, "android:theme", "@android:style/Theme.Material.Light.Dialog.Alert")
                setAttributeNS(ANDROID, "android:label", "Evie backup")
            }
            application.appendChild(activity)
        }
    }
}
