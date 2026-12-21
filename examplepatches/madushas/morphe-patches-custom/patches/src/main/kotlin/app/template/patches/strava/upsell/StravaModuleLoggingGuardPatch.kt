package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.template.patches.strava.shared.*

/**
 * Strava's modular UI debug logger uses Kotlin reflection over data classes
 * that may not retain metadata. Forcing the flag read to false prevents the
 * crash path while leaving the rest of modular rendering intact.
 */
internal fun BytecodePatchContext.applyStravaModuleLoggingGuard() {
    val loggerField = resolveStravaField(
        label = "Strava module-data logger flag",
        classTypes = StravaTargets.loggerFieldClasses,
        fieldName = "a",
        fieldType = "Z",
    )

    val bindView = mutableStravaMethod(
        resolveStravaMethod("Strava modular ViewHolder bindView", StravaTargets.viewHolder),
    )
    val impl = checkNotNull(bindView.implementation)

    var flagReadForced = false
    impl.instructions.forEachIndexed { index, instruction ->
        val isLoggerRead = instruction.opcode == Opcode.SGET_BOOLEAN &&
            instruction is ReferenceInstruction &&
            (instruction.reference as? FieldReference)?.let { reference ->
                reference.definingClass == loggerField.classDef.type &&
                    reference.name == loggerField.field.name &&
                    reference.type == loggerField.field.type
            } == true

        if (isLoggerRead && !flagReadForced) {
            val destination = (instruction as OneRegisterInstruction).registerA
            impl.replaceInstruction(
                index,
                if (destination <= 15) {
                    BuilderInstruction11n(Opcode.CONST_4, destination, 0)
                } else {
                    BuilderInstruction21s(Opcode.CONST_16, destination, 0)
                },
            )
            flagReadForced = true
        }
    }

    if (!flagReadForced) {
        throw PatchException(
            "Logger flag read " +
                "(${loggerField.classDef.type}->${loggerField.field.name}) not found.",
        )
    }

    patchLog("Morphe settings: module-data-logging crash guard wired")
}
