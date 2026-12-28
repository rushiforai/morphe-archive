package xyz.urro.motioncues

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val CUES = "Lxyz/urro/motioncues/Cues;"
private const val VIEW = "Landroid/view/View;"
private const val MANAGER = "Landroid/view/ViewManager;"
private const val NAMESPACE = "http://schemas.android.com/apk/res/android"

private val overlayService = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            fun element(tag: String, vararg attributes: Pair<String, String>) = manifest.createElement(tag).also {
                for ((key, value) in attributes) it.setAttributeNS(NAMESPACE, "android:$key", value)
            }
            val service = element(
                "service",
                "name" to "xyz.urro.motioncues.OverlayService",
                "label" to "Motion Cues overlay",
                "permission" to "android.permission.BIND_ACCESSIBILITY_SERVICE",
                "exported" to "true",
            )
            val filter = manifest.createElement("intent-filter")
            filter.appendChild(element("action", "name" to "android.accessibilityservice.AccessibilityService"))
            service.appendChild(filter)
            (manifest.getElementsByTagName("application").item(0) as Element).appendChild(service)
        }
    }
}

@Suppress("unused")
val motionCuesOverlayPatch = bytecodePatch(
    name = "Show cues over every app",
    description = "Keeps the cues visible in apps that hide overlays, such as Files and Settings. Asks for the Accessibility permission when you open Motion Cues, until you grant it.",
    default = false,
) {
    compatibleWith(motionCuesCompatibility)
    dependsOn(overlayService)
    extendWith("extensions/motion-cues.mpe")

    execute {
        fun method(type: String, name: String) =
            mutableClassDefBy("Lcom/motion/cues/sickness/$type;").methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
                ?: throw PatchException("Couldn't find $type.$name. This patch supports Motion Cues 1.0.11.")

        fun redirect(name: String, call: String, hook: String, parameters: String) {
            val method = method("service/MotionForegroundService", name)
            val sites = method.implementation!!.instructions.toList().withIndex().filter { (_, i) ->
                ((i as? ReferenceInstruction)?.reference as? MethodReference)?.name == call
            }
            if (sites.size != 1) throw PatchException("Couldn't find where the app calls $call. This patch supports Motion Cues 1.0.11.")
            val (index, site) = sites.single()
            val r = site as FiveRegisterInstruction
            val registers = listOf(r.registerC, r.registerD, r.registerE).take(r.registerCount).joinToString { "v$it" }
            method.replaceInstruction(index, "invoke-static {$registers}, $CUES->$hook($MANAGER$parameters)V")
        }
        redirect("onCreate", "addView", "show", "${VIEW}Landroid/view/ViewGroup\$LayoutParams;")
        redirect("onDestroy", "removeViewImmediate", "hide", VIEW)

        method("presentation/main/MainActivity", "onStart")
            .addInstructions(0, "invoke-static/range {p0 .. p0}, $CUES->ask(Landroid/app/Activity;)V")
    }
}
