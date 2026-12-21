package cv.nguoiquanli.nqlpatches.patches.tuya

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.featuresPatch
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART

private const val NETWORK = "Lcom/thingclips/smart/personal/setting/plug/cell/NetworkCell;"
private const val PAGE = "cv.nguoiquanli.nqlpatches.extension.tuya.OptionsActivity"
private const val ROW = "nql_options"

private object NetworkBind : Fingerprint(
    definingClass = NETWORK,
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.singleOrNull()?.toString() ==
        "Landroidx/recyclerview/widget/RecyclerView" + '$' + "ViewHolder;" },
)

internal val settingsSwitchesPatch = patch {
    dependsOn(featuresPatch)
    execute {
        val bindMethod = NetworkBind.method
        val cells = resourceFile("assets/thingarchercell_config.json")
        val cellText = cells.readText()
        val network = Regex("""\{\s*"name"\s*:\s*"personal_setting_network"\s*,\s*"type"\s*:\s*1\s*,\s*"clazz"\s*:\s*"com\.thingclips\.smart\.personal\.setting\.plug\.cell\.NetworkCell"\s*}""").find(cellText)
            ?: throw PatchException("Device Inspector: NetworkCell config changed")
        if (ROW in cellText) throw PatchException("Tuya Patch: already applied")
        val clone = network.value.replace("personal_setting_network", ROW)
        cells.writeText(cellText.replaceRange(network.range, network.value + "," + clone))

        val settings = resourceFile("assets/personal_setting_config_list.json")
        val settingText = settings.readText()
        val userGroup = Regex("""\{\s*"name"\s*:\s*"personal_setting_user_group"[\s\S]*?"items"\s*:\s*\[[^]]*]""").find(settingText)
            ?: throw PatchException("Device Inspector: first settings group changed")
        if (ROW in settingText) throw PatchException("Tuya Patch: already applied")
        val content = userGroup.value.dropLast(1)
        settings.writeText(settingText.replaceRange(userGroup.range,
            """$content, {"cellType":"$ROW"}]"""))

        document("AndroidManifest.xml").use { manifest ->
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", PAGE)
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/Default_Public_Theme")
            manifest.getElementsByTagName("application").item(0).appendChild(activity)
        }

        bindMethod.apply {
            val exits = implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (exits.isEmpty()) throw PatchException("Device Inspector: NetworkCell bind has no return")
            exits.asReversed().forEach {
                addInstructions(it.index,
                    "invoke-static { p0, p1 }, Lcv/nguoiquanli/nqlpatches/extension/tuya/SettingsEntry;->bound(Ljava/lang/Object;Ljava/lang/Object;)V")
            }
        }
    }
}

val deviceInspectorPatch = patch(
    name = "Device Inspector",
    description = "Browse devices by home and room, search and export selected device details as JSON.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Feature")
    dependsOn(settingsSwitchesPatch)
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val activity = manifest.createElement("activity")
            activity.setAttribute("android:name", "cv.nguoiquanli.nqlpatches.extension.tuya.DeviceInfoActivity")
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:theme", "@style/Default_Public_Theme")
            manifest.getElementsByTagName("application").item(0).appendChild(activity)
        }
    }
}

/** Uses the existing PackageInfo creator, cache and IPackageManager proxy runtime for Tuya Smart only. */
@Suppress("unused")
val spoofTuyaSignaturePatch = patch(
    name = "Spoof signature",
    description = "Makes Tuya Smart see its original signing certificate after the patched APK is resigned.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Feature")
    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcv/nguoiquanli/nqlpatches/extension/")) return@classDefForEach
            val candidates = classDef.methods.filter {
                it.name == "attachBaseContext" && it.returnType == "V" &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/content/Context;")
            }
            if (candidates.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(classDef)
            candidates.forEach { original ->
                val method = mutable.methods.firstOrNull {
                    it.name == original.name && it.parameterTypes == original.parameterTypes
                } ?: return@forEach
                // The spoof must run before the app's own attachBaseContext body can touch PackageManager.
                method.addInstructions(
                    0,
                    "invoke-static { p1 }, Lcv/nguoiquanli/nqlpatches/extension/universal/SignatureSpoof;->install(Landroid/content/Context;)V",
                )
                hooked++
            }
        }
        if (hooked == 0) {
            throw PatchException("Spoof signature: no Application.attachBaseContext(Context) method was found")
        }
    }
}
