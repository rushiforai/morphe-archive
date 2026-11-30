package app.eviepatches.patches.privacy

import app.eviepatches.shared.ANDROID
import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.eviepatches.shared.evieSettingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private const val PERMISSIONS = "Lapp/eviepatches/extension/EviePermissions;"
private const val LOCATION = "Lcom/voxel/simplesearchlauncher/api/LocationHandler;"

private val optionalPermissionResourcesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { xml ->
            val permissions = xml.getElementsByTagName("uses-permission")
            for (i in permissions.length - 1 downTo 0) {
                val permission = permissions.item(i) as Element
                if (permission.getAttributeNS(ANDROID, "name") in setOf(
                        "android.permission.RECORD_AUDIO", "android.permission.READ_PHONE_STATE")) {
                    permission.parentNode.removeChild(permission)
                }
            }
            xml.documentElement.appendChild(xml.createElement("uses-permission").apply {
                setAttributeNS(ANDROID, "android:name", "android.permission.ACCESS_COARSE_LOCATION")
            })
        }
    }
}

@Suppress("unused")
val optionalPermissionsPatch = bytecodePatch(
    name = "Optional permissions",
    description = "Removes blanket permission requests and unused permissions, makes location opt-in, and adds system-settings shortcuts.",
    default = false,
) {
    category("Privacy")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch, evieSettingsPatch, optionalPermissionResourcesPatch)
    execute {
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/activity/onboarding/PermissionsSlide;")
            .methods.single { it.name == "needsPermissions" }.addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        val location = mutableClassDefBy(LOCATION)
        for ((name, exit) in listOf(
            "hasLocationPermission" to "const/4 v0, 0x0\nreturn v0",
            "connectToGms" to "return-void", "onLocationChanged" to "return-void",
        )) {
            val method = location.methods.single { it.name == name }
            method.addInstructionsWithLabels(0, """
                iget-object v0, p0, $LOCATION->context:Landroid/content/Context;
                invoke-static {v0}, $PERMISSIONS->locationEnabled(Landroid/content/Context;)Z
                move-result v0
                if-nez v0, :original_location
                $exit
            """, ExternalLabel("original_location", method.implementation!!.instructions.first()))
        }
        val launcher = mutableClassDefBy("Lcom/voxel/launcher3/Launcher;")
        val start = launcher.methods.single { it.name == "onStart" }
        val acquire = start.implementation!!.instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString() == "$LOCATION->acquireLocation(Ljava/lang/Object;)V"
        }
        check(acquire >= 0) { "Evie's automatic Home location request was not found." }
        start.replaceInstruction(acquire, "nop")
        launcher.methods.single { it.name == "startActivitySafely" && it.parameterTypes.size == 4 }
            .addInstructions(0, """
                invoke-static {p0, p2}, $PERMISSIONS->dialIntent(Landroid/content/Context;Landroid/content/Intent;)Landroid/content/Intent;
                move-result-object p2
            """)
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/activity/PermissionHelper;")
            .methods.single { it.name == "checkIntentPermission" }.addInstructions(0, """
                invoke-static {p1, p2}, $PERMISSIONS->checkCall(Landroid/app/Activity;Landroid/content/Intent;)Z
                move-result v0
                return v0
            """)
        val analytics = mutableClassDefBy("Lcom/voxel/simplesearchlauncher/analytics/AnalyticsHandler;")
            .methods.single { it.name == "generateEventLog" }
        val instructions = analytics.implementation!!.instructions.toList()
        val read = instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString() == "$LOCATION->getCurrentLocation()Landroid/location/Location;"
        }
        check(read >= 0 && instructions[read + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Evie's analytics location read was not found."
        }
        val register = (instructions[read + 1] as OneRegisterInstruction).registerA
        analytics.replaceInstruction(read, "nop")
        analytics.replaceInstruction(read + 1, "const/16 v$register, 0x0")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/SettingsFragment;")
            .methods.single { it.name == "onViewCreated" }.addInstructions(
                0, "invoke-static {p0, p1}, Lapp/eviepatches/extension/EvieSettings;->permissions(Ljava/lang/Object;Landroid/view/View;)V",
            )
    }
}
