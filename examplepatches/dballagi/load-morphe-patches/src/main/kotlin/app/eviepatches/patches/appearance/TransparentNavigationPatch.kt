package app.eviepatches.patches.appearance

import app.eviepatches.shared.EVIE_EXTENSION
import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.eviepatches.shared.ANDROID
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private val drawerInsetsResourcesPatch = resourcePatch {
    execute {
        for (path in listDecodableFiles("res/layout*/launcher.xml")) document(path).use { xml ->
            val nodes = xml.getElementsByTagName("*")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttributeNS(ANDROID, "id").endsWith("/all_apps_container")) {
                    element.setAttributeNS("http://schemas.android.com/apk/res-auto", "app:consumeBottom", "false")
                }
            }
        }
    }
}

@Suppress("unused")
val transparentNavigationPatch = bytecodePatch(
    name = "Transparent system bars",
    description = "Keeps Evie's launcher system bars transparent and removes display-cutout letterboxing.",
    default = false,
) {
    category("Appearance")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch, drawerInsetsResourcesPatch)
    execute {
        val method = mutableClassDefBy("Lcom/voxel/launcher3/Utilities;").methods.single {
            it.name == "setupTransparentSystemBarsForLmp" &&
                it.parameterTypes == listOf("Landroid/app/Activity;") && it.returnType == "V"
        }
        method.addInstructions(
            0,
            "invoke-static {p0}, $EVIE_EXTENSION->transparentSystemBars(Landroid/app/Activity;)V",
        )
        mutableClassDefBy("Lcom/voxel/launcher3/DeviceProfile;").methods.single {
            it.name == "layout" && it.parameterTypes == listOf("Lcom/voxel/launcher3/Launcher;")
        }.addInstructions(
            0, "invoke-static {p1}, $EVIE_EXTENSION->dockBackground(Landroid/app/Activity;)V",
        )
        val drawer = mutableClassDefBy(
            "Lcom/voxel/simplesearchlauncher/allapps/AllAppsFragment;",
        ).methods.single { it.name == "onCreateView" }
        val instructions = drawer.implementation!!.instructions.toList()
        val inflate = instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString() ==
                "Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;"
        }
        check(inflate >= 0 && instructions[inflate + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Evie's drawer layout inflation was not found."
        }
        val register = (instructions[inflate + 1] as OneRegisterInstruction).registerA
        drawer.addInstructions(inflate + 2, "invoke-static {v$register}, $EVIE_EXTENSION->drawerInsets(Landroid/view/View;)V")
    }
}
