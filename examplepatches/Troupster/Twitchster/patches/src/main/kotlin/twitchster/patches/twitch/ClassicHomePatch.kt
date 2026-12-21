package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.HOME_LAYOUT
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

/**
 * Phones get Twitch's home, browse and player screens from its React Native app, which the
 * code calls Ultralight; tablets and the devices on a server-sent blocklist get the older
 * screens built from Android views. One method answers "may this device use Ultralight":
 * it reads the tablet setting, the include-tablets experiment (the only code naming
 * "isEnabled()Z") and the blocklist, which is matched against Build.MODEL.
 */
private fun Method.isUltralightGate(): Boolean {
    if (returnType != "Z" || parameterTypes.isNotEmpty()) return false
    val code = implementation?.instructions ?: return false
    val namesExperiment = code.any {
        it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == "isEnabled()Z"
    }
    val readsModel = code.any {
        it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
            f.definingClass == "Landroid/os/Build;" && f.name == "MODEL"
        }
    }
    return namesExperiment && readsModel
}

/** The gate answers "no", as it does for a blocklisted device, while the setting is on. */
val classicHomePatch = patch(
    name = "Classic home screen",
    description = "Uses Twitch's older home, browse and player screens (the ones tablets get) instead of the " +
        "newer ones phones get. Needed by the Twitchster patches that change the Following tab and the Live tab.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch)

    execute {
        val gates = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.isUltralightGate() }) gates += classDef.type
        }
        val gate = gates.singleOrNull() ?: throw PatchException("Newer home screen gate: ${gates.size} candidates")
        val method = mutableClassDefBy(gate).methods.single { it.isUltralightGate() }
        // v0 must be a local, not "this", for the code below to use it.
        if ((method.implementation?.registerCount ?: 0) < 2) throw PatchException("Newer home screen gate changed: registers")
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOME_LAYOUT->classicHome()Z
                move-result v0
                if-eqz v0, :twitchster_original
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("twitchster_original", method.getInstruction(0)),
        )
        enableFeature("enableClassicHome")
    }
}
