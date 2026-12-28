package xyz.urro.motioncues

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val AUTO_START = "Lxyz/urro/motioncues/AutoStart;"
private const val RECEIVER = "xyz.urro.motioncues.SampleReceiver"
private const val APP = "Lcom/motion/cues/sickness/"
private const val PLAY_SERVICES = "com.google.android.gms.location.internal.IGoogleLocationManagerService"
private const val SWITCH = "auto_start_in_vehicle"
private const val ANDROID = "http://schemas.android.com/apk/res/android"

/** Play services' own numbers for its calls, so they stay the same in every version of the app. */
private const val REQUEST_TRANSITIONS = 72
private const val REMOVE_TRANSITIONS = 73

internal val motionCuesCompatibility = Compatibility(
    name = "Motion Cues",
    packageName = "com.motion.cues.sickness",
    appIconColor = 0x141218,
    targets = listOf(AppTarget(version = "1.0.11")),
)

private val Instruction.reference get() = (this as? ReferenceInstruction)?.reference
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun unsupported(what: String): Nothing =
    throw PatchException("Couldn't find $what. This patch supports Motion Cues 1.0.11 (com.motion.cues.sickness).")

private val sampleReceiver = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as Element
            val receiver = manifest.createElement("receiver")
            receiver.setAttributeNS(ANDROID, "android:name", RECEIVER)
            receiver.setAttributeNS(ANDROID, "android:exported", "false")
            val filter = manifest.createElement("intent-filter")
            val action = manifest.createElement("action")
            action.setAttributeNS(ANDROID, "android:name", "android.intent.action.MY_PACKAGE_REPLACED")
            filter.appendChild(action)
            receiver.appendChild(filter)
            app.appendChild(receiver)
        }
    }
}

@Suppress("unused")
val motionCuesAutoStartPatch = bytecodePatch(
    name = "Vehicle auto-start fix",
    description = "Makes Auto-Start open the overlay when a ride begins and close it when the ride ends, on phones where it never does. Also keeps detection working after updates and failed sign-ups.",
    default = true,
) {
    compatibleWith(motionCuesCompatibility)
    dependsOn(sampleReceiver)
    extendWith("extensions/motion-cues.mpe")

    execute {
        val connections = mutableListOf<Pair<String, String>>()
        val switches = mutableListOf<Pair<String, String>>()
        classDefForEach { c ->
            if (!c.type.startsWith("Lxyz/urro/")) for (m in c.methods) {
                val strings = m.code().mapNotNull { (it.reference as? StringReference)?.string }
                if (PLAY_SERVICES in strings) connections += c.type to m.toString()
                // The activity's own use of the switch is someone tapping it, which has to keep working.
                if (SWITCH in strings && !c.type.startsWith(APP)) switches += c.type to m.toString()
            }
        }
        fun method(target: Pair<String, String>) =
            mutableClassDefBy(target.first).methods.single { it.toString() == target.second }

        // Subscribe and unsubscribe alongside the app, over the connection it just used.
        val hooked = mutableMapOf(REQUEST_TRANSITIONS to 0, REMOVE_TRANSITIONS to 0)
        for (target in connections) {
            val method = method(target)
            val code = method.code()
            for (index in code.indices.reversed()) {
                val call = code[index].reference as? MethodReference ?: continue
                val registers = code[index] as? FiveRegisterInstruction ?: continue
                if (call.parameterTypes.map { it.toString() } != listOf("Landroid/os/Parcel;", "I") || registers.registerCount != 3) continue
                val number = code.take(index).lastOrNull { it is NarrowLiteralInstruction && (it as OneRegisterInstruction).registerA == registers.registerE }
                val transaction = (number as? NarrowLiteralInstruction)?.narrowLiteral
                if (transaction == null || transaction !in hooked) continue
                val hook = if (transaction == REQUEST_TRANSITIONS) "subscribed" else "unsubscribed"
                method.addInstructions(index + 1, "invoke-static {v${registers.registerC}}, $AUTO_START->$hook(Landroid/os/IInterface;)V")
                hooked[transaction] = hooked.getValue(transaction) + 1
            }
        }
        if (hooked.values.any { it != 1 }) unsupported("where the app subscribes to vehicle detection")

        // Two places turn Auto-Start off when Play services doesn't answer, even at boot.
        var failures = 0
        for (target in switches) {
            val method = method(target)
            val code = method.code()
            for (index in 2 until code.size) {
                val call = code[index].reference as? MethodReference ?: continue
                val parameters = call.parameterTypes.map { it.toString() }
                val value = code[index - 1].reference as? FieldReference
                if (parameters != listOf("Landroid/content/SharedPreferences;", "Ljava/lang/String;", "Ljava/lang/Object;") ||
                    value?.definingClass != "Ljava/lang/Boolean;" || value.name != "FALSE" ||
                    (code[index - 2].reference as? StringReference)?.string != SWITCH) continue
                val r = code[index] as FiveRegisterInstruction
                method.replaceInstruction(index, "invoke-static {v${r.registerC}, v${r.registerD}, v${r.registerE}}, $AUTO_START->failed(${parameters.joinToString("")})V")
                failures++
            }
        }
        if (failures != 2) unsupported("where the app switches Auto-Start off")

        val start = mutableClassDefBy("${APP}App;").methods.singleOrNull { it.name == "onCreate" } ?: unsupported("the app's startup")
        start.addInstructions(0, "invoke-static/range {p0 .. p0}, $AUTO_START->start(Landroid/content/Context;)V")
    }
}
