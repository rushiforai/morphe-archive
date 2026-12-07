package app.zaxor.patches.maps.car

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

private const val MOTION_EXT = "Lapp/zaxor/extension/maps/MapsBydMotionSensors;"
private const val LIMITED_AXES_GYRO = "android.sensor.gyroscope_limited_axes_uncalibrated"
private const val SENSOR = "Landroid/hardware/Sensor;"
private const val SENSOR_MANAGER = "Landroid/hardware/SensorManager;"
private const val SENSOR_EVENT = "Landroid/hardware/SensorEvent;"
private const val SENSOR_LISTENER = "Landroid/hardware/SensorEventListener;"
private const val HANDLER = "Landroid/os/Handler;"
private const val GET_DEFAULT_SENSOR = "$SENSOR_MANAGER->getDefaultSensor(I)$SENSOR"
private const val GET_TYPE = "$SENSOR->getType()I"
private const val REGISTER_LISTENER = "$SENSOR_MANAGER->registerListener($SENSOR_LISTENER${SENSOR}II$HANDLER)Z"
private const val TYPE_GYROSCOPE_UNCALIBRATED = 16

private fun Instruction.callKey(): String? =
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
        "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}"
    }

private fun literalBefore(code: List<Instruction>, index: Int, reg: Int): Int? {
    for (i in index - 1 downTo 0) {
        val insn = code[i]
        if (insn.opcode.setsRegister() && (insn as? OneRegisterInstruction)?.registerA == reg) {
            return (insn as? NarrowLiteralInstruction)?.narrowLiteral
        }
    }
    return null
}

/**
 * Opt-in BYD DiLink 3 dead-reckoning motion sensor bridge. Routes Maps' inertial stage
 * through BYD's fixed car IMU (smi230-gyro-iner / smi230-accel-iner) at 20 ms with
 * automatic BYD quarter-turn axis compensation. Completely inert on non-BYD phones.
 * Ported from fangkampanat/google-maps-automotive-patches (GPL-3.0).
 */
@Suppress("unused")
val bydMotionSensorsPatch = bytecodePatch(
    name = "BYD dead-reckoning motion sensors",
    description = "On BYD DiLink 3 head units lacking an uncalibrated gyroscope, bridges the car's fixed " +
        "smi230 IMU into Google Maps' inertial dead-reckoning stage for smoother tunnel/low-GPS tracking. " +
        "Automatically inactive on non-BYD devices; toggleable in Customization.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, applicationStartHookPatch)

    execute {
        val log = Logger.getLogger("app.zaxor.patches.maps.car.BydMotionSensorsPatch")

        // 1. Locate Maps' inertial input class (implements SensorEventListener2 + limited-axes gyro string)
        val inputs = mutableListOf<ClassDef>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            if ("Landroid/hardware/SensorEventListener2;" !in cls.interfaces) return@classDefForEach
            val holds = cls.methods.any { m ->
                m.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == LIMITED_AXES_GYRO
                } == true
            }
            if (holds) inputs += cls
        }
        val input = inputs.singleOrNull()
            ?: throw PatchException("Expected one inertial input class, found ${inputs.size}")
        val mutableInput = mutableClassDefBy(input.type)

        // 2. Route getDefaultSensor(int) in constructors
        val seenTypes = mutableListOf<Int?>()
        for (ctor in mutableInput.methods.filter { it.name == "<init>" }) {
            val code = ctor.implementation?.instructions?.toList() ?: continue
            for (idx in code.indices) {
                if (code[idx].callKey() != GET_DEFAULT_SENSOR) continue
                val call = code[idx] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected getDefaultSensor at $idx in ${input.type}")
                if (call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 2) {
                    throw PatchException("Unexpected getDefaultSensor register count in ${input.type}")
                }
                seenTypes += literalBefore(code, idx, call.registerD)
                ctor.replaceInstruction(
                    idx,
                    "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                        "$MOTION_EXT->defaultSensor(${SENSOR_MANAGER}I)$SENSOR",
                )
            }
        }
        if (TYPE_GYROSCOPE_UNCALIBRATED !in seenTypes) {
            throw PatchException("Expected getDefaultSensor(16) in ${input.type} constructor, found $seenTypes")
        }

        // 3. Route Sensor.getType() across input class methods
        val routedTypes = mutableMapOf<String, Int>()
        for (m in mutableInput.methods) {
            val code = m.implementation?.instructions?.toList() ?: continue
            for (idx in code.indices) {
                if (code[idx].callKey() != GET_TYPE) continue
                val call = code[idx] as? FiveRegisterInstruction
                    ?: throw PatchException("Unexpected getType at $idx in ${input.type}->${m.name}")
                if (call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 1) {
                    throw PatchException("Unexpected getType register count in ${input.type}->${m.name}")
                }
                m.replaceInstruction(idx, "invoke-static { v${call.registerC} }, $MOTION_EXT->type($SENSOR)I")
                routedTypes[m.name] = (routedTypes[m.name] ?: 0) + 1
            }
        }
        if (!routedTypes.keys.containsAll(listOf("onSensorChanged", "onFlushCompleted"))) {
            throw PatchException("Expected Sensor.getType() in onSensorChanged and onFlushCompleted, found $routedTypes")
        }

        // 4. Prepend MapsBydMotionSensors.onEvent(SensorEvent)V to onSensorChanged
        val onSensorChanged = mutableInput.methods.singleOrNull {
            it.name == "onSensorChanged" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(SENSOR_EVENT)
        } ?: throw PatchException("Missing onSensorChanged in ${input.type}")
        if (onSensorChanged.implementation!!.instructions.first().location.labels.isNotEmpty()) {
            throw PatchException("${input.type}->onSensorChanged starts with a branch target")
        }
        onSensorChanged.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $MOTION_EXT->onEvent($SENSOR_EVENT)V",
        )

        // 5. Route SensorManager.registerListener(..., Handler) in external inertial start method
        val starts = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type == input.type || ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                val code = m.implementation?.instructions ?: continue
                val readsSensor = code.any { insn ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        ((insn as ReferenceInstruction).reference as FieldReference).let {
                            it.definingClass == input.type && it.type == SENSOR
                        }
                }
                if (readsSensor && code.any { it.callKey() == REGISTER_LISTENER }) starts += m
            }
        }
        val startDef = starts.singleOrNull()
            ?: throw PatchException("Expected one inertial start registering ${input.type} sensors, found ${starts.size}")
        val mutableStart = mutableClassDefBy(startDef.definingClass).methods.single {
            it.name == startDef.name && it.returnType == startDef.returnType && it.parameterTypes == startDef.parameterTypes
        }
        val startCode = mutableStart.implementation!!.instructions.toList()
        var regCount = 0
        for (idx in startCode.indices) {
            if (startCode[idx].callKey() != REGISTER_LISTENER) continue
            val call = startCode[idx] as? RegisterRangeInstruction
                ?: throw PatchException("Unexpected registerListener format at $idx in $startDef")
            if (call.opcode != Opcode.INVOKE_VIRTUAL_RANGE || call.registerCount != 6) {
                throw PatchException("Unexpected registerListener count ${call.registerCount} in $startDef")
            }
            val first = call.startRegister
            mutableStart.replaceInstruction(
                idx,
                "invoke-static/range { v$first .. v${first + 5} }, " +
                    "$MOTION_EXT->register($SENSOR_MANAGER$SENSOR_LISTENER${SENSOR}II$HANDLER)Z",
            )
            regCount++
        }
        if (regCount == 0) throw PatchException("No registerListener calls routed in $startDef")

        markZaxorPatched("bydMotionSensorsPatched")
        log.info("BydMotionSensors: hooked ${input.type} and $regCount registerListener calls in $startDef")
    }
}
