package me.toidicakhia.patches.locket

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val RUNTIME = "Lme/toidicakhia/extension/locket/LocketRuntime;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Injects the Locket Extra switch values into the native feature-configuration
 * snapshot as it is built from FirebaseRemoteConfig.
 *
 * <p>In 2.2.0 every native feature read goes through the snapshot map
 * (`mq4.a(key)` / `mq4.b(key)`), so putting the Extra values into that map
 * before the snapshot object is constructed replaces the React Native
 * `getConstants()` bridge used by 1.247.3. The map values are strings in the
 * native snapshot; [me.toidicakhia.extension.locket.LocketRuntime] publishes
 * "true"/"false" for boolean gates.
 *
 * <p>Settings are initialized in `LocketApplication.onCreate` first so the
 * snapshot builder can read the switches whenever it runs.
 */
internal val locketConfigConstantsPatch = bytecodePatch(
    description = "Publishes the Locket Extra switch values to the native feature configuration."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }

        val method = LocketConfigSnapshotFingerprint.matchSingle().method
        val instructions = method.instructions.toList()
        var constructorIndex = -1
        var mapRegister = -1
        for ((index, instruction) in instructions.withIndex()) {
            val reference = (instruction as? ReferenceInstruction)?.reference ?: continue
            if (reference.toString().contains("Lmq4;-><init>(JLjava/util/Map;)V")) {
                constructorIndex = index
                // 35c registers are {instance, timeLow, timeHigh, map}: the
                // map is the fourth register (F), not the third.
                mapRegister = (instruction as FiveRegisterInstruction).registerF
                break
            }
        }
        if (constructorIndex < 0) {
            throw PatchException("Could not locate the feature-configuration snapshot constructor call.")
        }
        method.addInstruction(
            constructorIndex,
            "invoke-static {v$mapRegister}, $RUNTIME->addConfigConstants(Ljava/util/Map;)V"
        )
    }
}
