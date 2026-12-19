package app.template.patches.runna.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Expert-only: lets the Morphe switches be scripted from adb so every switch
 * combination can be exercised on a real device.
 *
 * Two paths are provided:
 *
 * - an explicit activity start carrying the switch values as boolean extras
 *   (reliable everywhere; OEM battery optimisers never defer it), and
 * - a shell-only broadcast receiver (useful when the app is already running).
 *
 * The patch is off by default and must stay off in release bundles.
 */
@Suppress("unused")
val runnaSwitchControlPatch = bytecodePatch(
    name = "Expert: script Morphe switches from adb",
    description = "EXPERT ONLY — lets adb set the Morphe switches (activity start extras or a " +
        "shell-only broadcast), so every switch combination can be exercised on a real " +
        "device. Remove before any release build.",
    default = false,
) {
    category("Expert")
    compatibleWith(COMPATIBILITY_RUNNA)

    dependsOn(runnaSettingsPatch)

    execute {
        // MainActivity: apply the switch values carried by the launch intent.
        val activity = mutableClassDefBy("Lcom/runbuddyapp/MainActivity;")
        val onCreate = activity.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        if (onCreate != null) {
            onCreate.addInstructions(
                0,
                "invoke-static { p0 }, $SWITCH_CONTROL->applyFromActivity(Landroid/app/Activity;)V",
            )
        } else {
            val hook = ImmutableMethod(
                "Lcom/runbuddyapp/MainActivity;",
                "onCreate",
                listOf(
                    ImmutableMethodParameter("Landroid/os/Bundle;", null, null),
                ),
                "V",
                AccessFlags.PUBLIC.value,
                null,
                null,
                ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            hook.addInstructions(
                0,
                """
                invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
                invoke-static { p0 }, $SWITCH_CONTROL->applyFromActivity(Landroid/app/Activity;)V
                return-void
                """.trimIndent(),
            )
            activity.methods.add(hook)
        }

        document("AndroidManifest.xml").use(::addSwitchControlReceiver)
    }
}

private fun addSwitchControlReceiver(doc: Document) {
    val application = doc.getElementsByTagName("application").item(0) as Element
    val existing = application.getElementsByTagName("receiver")
    for (index in 0 until existing.length) {
        val name = (existing.item(index) as Element).getAttribute("android:name")
        if (name == SWITCH_CONTROL_RECEIVER) return
    }

    val receiver = doc.createElement("receiver")
    receiver.setAttribute("android:name", SWITCH_CONTROL_RECEIVER)
    receiver.setAttribute("android:exported", "true")
    // The action must live inside an intent-filter, otherwise the platform
    // registers no matching broadcast at all.
    val filter = doc.createElement("intent-filter")
    val action = doc.createElement("action")
    action.setAttribute("android:name", "app.template.extension.runna.SET_SWITCH")
    filter.appendChild(action)
    receiver.appendChild(filter)
    application.appendChild(receiver)
}

private const val SWITCH_CONTROL = "Lapp/template/extension/runna/RunnaSwitchControl;"
private const val SWITCH_CONTROL_RECEIVER = "app.template.extension.runna.RunnaSwitchControlReceiver"
