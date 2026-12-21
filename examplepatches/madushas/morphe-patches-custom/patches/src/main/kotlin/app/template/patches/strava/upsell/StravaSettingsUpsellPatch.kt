package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.strava.shared.*

/**
 * Strava's own Settings screen has a native Subscriptions section. Removing
 * the renderer and the header call keeps the surrounding settings list intact.
 */
internal fun BytecodePatchContext.applyStravaSettingsSubscriptionsGate() {
    val sectionRenderer = mutableStravaMethod(
        resolveStravaMethod("Strava Settings Subscriptions renderer", StravaTargets.settingsRenderer),
    )
    sectionRenderer.apply {
        clearBody()
        addInstructions(0, "return-void")
    }

    val settingsHeader = resolveStravaMethod(
        "Strava Settings Subscriptions header",
        StravaTargets.settingsHeader,
    )
    val settingsCaller = mutableStravaMethod(
        resolveStravaMethod("Strava Settings Subscriptions caller", StravaTargets.settingsCaller),
    )

    var headerCallRemoved = false
    val callerImpl = checkNotNull(settingsCaller.implementation)
    callerImpl.instructions.forEachIndexed { index, instruction ->
        val isHeaderCall = instruction is ReferenceInstruction &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == settingsHeader.classDef.type &&
                    reference.name == settingsHeader.method.name
            } == true

        if (isHeaderCall) {
            callerImpl.replaceInstruction(index, BuilderInstruction10x(Opcode.NOP))
            headerCallRemoved = true
        }
    }

    if (!headerCallRemoved) {
        throw PatchException(
            "Settings header call " +
                "(${settingsHeader.classDef.type}->${settingsHeader.method.name}) not found.",
        )
    }

    patchLog("Morphe settings: Settings Subscriptions section disabled")
}
