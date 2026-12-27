package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

// Maps' inertial stage (dead reckoning between GPS fixes) starts only with an uncalibrated gyroscope (type 16) or a
// limited-axes one, and registers no motion sensor without, as on BYD DiLink 3. Its input class (nxd in
// 26.11.300005.E) implements SensorEventListener2 and holds "android.sensor.gyroscope_limited_axes_uncalibrated"; this
// anchor and the type mapping come from PR #17 (a BYD Seal owner). The patch:
// - routes every SensorManager.getDefaultSensor(int) of the class's constructor through MotionSensors.defaultSensor;
//   on a BYD with the car's fixed IMU (smi230 on the Dolphin, the "-iner" smi130 on the Seal, the lone SMI230 on the
//   Sealion 7, vehicle type Di5.0_DXF_W only), it gives the gyroscope for type 16 and the accelerometer for type 1,
//   and gravity and linear acceleration are absent (on the Dolphin and the Seal Android builds them from the screen's IMU,
//   on other axes; on the Sealion 7 from the same SMI230, but BYD's dispatch turns gravity and Maps asks before the turn
//   check);
//   otherwise, or with the feature switch off, Maps' own sensors;
// - routes every Sensor.getType() of the class through MotionSensors.type (the car's gyroscope reads as type 16);
// - calls MotionSensors.onEvent at the start of onSensorChanged (turns BYD's turned accelerometer values back; true
//   keeps an accelerometer event from Maps while its axes are not known);
// - routes the registerListener(listener, sensor, int, int, Handler) calls of the one method that reads the class's
//   Sensor fields (Maps' inertial start, nop.q) through MotionSensors.register (the car's pair at 20 ms);
// - gives MotionSensors.startedField the name of the class's "started" flag: the boolean field that method writes right
//   after its registrations and again right before it unregisters the listener.
// Required: one such class, a getDefaultSensor(16) in its constructor, getType() in onSensorChanged and
// onFlushCompleted, an onSensorChanged whose first instruction no branch reaches, one start method calling
// registerListener, and one such flag; else the patch fails.
//
// The car's speed (WheelSpeed): on an Android Automotive car, Maps' car service maps the car's speed
// (CarPropertyValue) to a speed event at most every 200 ms (gco.kl: a 200,000,000 ns window, new fmy(F, Duration), the
// Duration being the time since boot, SystemClock.elapsedRealtime()) and posts it on
// its event bus (GmmEventBusImpl, qmv.c, as gys.onChangeEvent does); its dead reckoning, "car moving" state and recorder
// subscribe to it. DiLink 3 has no car service. The DiLink 5 Sealion 7 has one, but its car API lists no
// PERF_VEHICLE_SPEED, so Maps gets none there either; WheelSpeed then reads the TS car adapter's speed, which goes to Maps
// only while it matches the GPS speed. The patch:
// - adds WheelSpeed.postToMaps(Object, float), which casts to the bus, builds the speed event with the time now and posts
//   it with the same call, and makes WheelSpeed.post call it;
// - calls WheelSpeed.start(bus) right after Maps' location pipeline (the method that creates the inertial monitor,
//   nsx.run) registers the subscriber set holding its dead reckoning's speed subscriber (const-class of the event, then
//   the bus's register call), with that call's bus;
// - calls WheelSpeed.stop() right before the pipeline's stop (nsv.run) deletes the inertial monitor (the one call of the
//   method that calls nativeDeleteInertialsMonitor outside finalize).
// Required: one speed event, one event bus with one post method that the car service's property listener calls, public
// event, constructor, bus and post method, one pipeline start, one stop call no branch reaches; else the patch fails.

private const val MOTION_SENSORS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/MotionSensors;"
private const val LIMITED_AXES_GYRO = "android.sensor.gyroscope_limited_axes_uncalibrated"
private const val SENSOR = "Landroid/hardware/Sensor;"
private const val SENSOR_MANAGER = "Landroid/hardware/SensorManager;"
private const val SENSOR_EVENT = "Landroid/hardware/SensorEvent;"
private const val SENSOR_LISTENER = "Landroid/hardware/SensorEventListener;"
private const val HANDLER = "Landroid/os/Handler;"
private const val GET_DEFAULT_SENSOR = "$SENSOR_MANAGER->getDefaultSensor(I)$SENSOR"
private const val GET_TYPE = "$SENSOR->getType()I"
private const val REGISTER_LISTENER = "$SENSOR_MANAGER->registerListener($SENSOR_LISTENER${SENSOR}II$HANDLER)Z"
private const val UNREGISTER_LISTENER = "$SENSOR_MANAGER->unregisterListener($SENSOR_LISTENER)V"
private const val TYPE_GYROSCOPE_UNCALIBRATED = 16
private const val WHEEL_SPEED_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/WheelSpeed;"
private const val OBJECT = "Ljava/lang/Object;"
private const val CAR_PROPERTY_VALUE = "Landroid/car/hardware/CarPropertyValue;"
private const val INERTIALS_MONITOR = "Lcom/google/android/apps/gmm/location/navigation/InertialsMonitorJniCpp;"
private const val DURATION = "Lj\$/time/Duration;"
private const val DURATION_OF_MILLIS = "$DURATION->ofMillis(J)$DURATION"
private val SPEED_EVENT_PARAMETERS = listOf("F", DURATION)
private const val CREATE_INERTIALS_MONITOR = "$INERTIALS_MONITOR->nativeCreateInertialsMonitor([BZZJLjava/lang/String;)J"
private const val DELETE_INERTIALS_MONITOR = "$INERTIALS_MONITOR->nativeDeleteInertialsMonitor(J)V"
private const val BUS_REGISTER = "GmmEventBusImpl.register "
/** The car service's speed window: at most one speed event per 200 ms. */
private const val SPEED_WINDOW_NS = 200_000_000L
private val motionLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.BydMotionSensorsPatch")

@Suppress("unused")
val bydMotionSensorsPatch = bytecodePatch(
    name = "BYD motion sensors",
    description = "On BYD cars with the Dolphin's, the Seal's or the Sealion 7's motion sensors, Maps' dead reckoning between GPS fixes uses " +
        "the car's gyroscope, accelerometer and speed (on DiLink 3 the speed needs BYD battery on). Tested on a Dolphin, a Seal and a Sealion 7.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(MOTION_SENSORS_CLASS, "defaultSensor", listOf(SENSOR_MANAGER, "I"), SENSOR)
        requireExtensionMethod(MOTION_SENSORS_CLASS, "type", listOf(SENSOR), "I")
        requireExtensionMethod(MOTION_SENSORS_CLASS, "onEvent", listOf(SENSOR_EVENT), "Z")
        requireExtensionMethod(MOTION_SENSORS_CLASS, "startedField", emptyList(), "Ljava/lang/String;")
        requireExtensionMethod(
            MOTION_SENSORS_CLASS, "register", listOf(SENSOR_MANAGER, SENSOR_LISTENER, SENSOR, "I", "I", HANDLER), "Z",
        )
        val input = inertialInput()
        routeDefaultSensors(input)
        routeSensorTypes(input)
        hookSensorEvents(input)
        routeRegistrations(input)
        IncludedFeatures.features += "motion_sensors"

        requireExtensionMethod(WHEEL_SPEED_CLASS, "start", listOf(OBJECT), "V")
        requireExtensionMethod(WHEEL_SPEED_CLASS, "stop", listOf(), "V")
        requireExtensionMethod(WHEEL_SPEED_CLASS, "post", listOf(OBJECT, "F"), "V")
        val event = speedEvent()
        val bus = eventBus(event)
        addSpeedPost(event, bus)
        hookPipelineStart(event, bus)
        hookPipelineStop()
        IncludedFeatures.features += "wheel_speed"
    }
}

// The class implementing SensorEventListener2 that holds the limited-axes gyroscope's string type.
private fun BytecodePatchContext.inertialInput(): ClassDef {
    val found = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        if ("Landroid/hardware/SensorEventListener2;" !in classDef.interfaces) return@classDefForEach
        val holds = classDef.methods.any { method ->
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == LIMITED_AXES_GYRO
            } == true
        }
        if (holds) found += classDef
    }
    return found.singleOrNull()
        ?: throw PatchException("Expected one inertial input class, found ${found.joinToString { it.type }}")
}

// The literal the last write of [register] before [index] loads, or null when that write is not a literal.
private fun literalBefore(code: List<Instruction>, index: Int, register: Int): Int? {
    for (i in index - 1 downTo 0) {
        val instruction = code[i]
        if (instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == register) {
            return (instruction as? NarrowLiteralInstruction)?.narrowLiteral
        }
    }
    return null
}

private fun BytecodePatchContext.routeDefaultSensors(input: ClassDef) {
    val constructors = input.methods.filter { it.name == "<init>" }
    val types = mutableListOf<Int?>()
    constructors.forEach { constructor ->
        val mutable = mutableMethodOf(constructor)
        val code = mutable.implementation!!.instructions.toList()
        code.indices.filter { memberKey(code[it]) == GET_DEFAULT_SENSOR }.forEach { index ->
            val call = code[index] as? FiveRegisterInstruction
            if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 2) {
                throw PatchException("Unexpected getDefaultSensor call at $index in ${input.type} constructor")
            }
            types += literalBefore(code, index, call.registerD)
            mutable.replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$MOTION_SENSORS_CLASS->defaultSensor(${SENSOR_MANAGER}I)$SENSOR",
            )
        }
    }
    if (TYPE_GYROSCOPE_UNCALIBRATED !in types) {
        throw PatchException("Expected getDefaultSensor($TYPE_GYROSCOPE_UNCALIBRATED) in ${input.type}'s constructor, found types $types")
    }
    motionLogger.info("Motion sensors: ${input.type} constructor, getDefaultSensor of types $types routed")
}

private fun BytecodePatchContext.routeSensorTypes(input: ClassDef) {
    val routed = mutableMapOf<String, Int>()
    input.methods.forEach { method ->
        if (method.implementation == null) return@forEach
        val mutable = mutableMethodOf(method)
        val code = mutable.implementation!!.instructions.toList()
        code.indices.filter { memberKey(code[it]) == GET_TYPE }.forEach { index ->
            val call = code[index] as? FiveRegisterInstruction
            if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 1) {
                throw PatchException("Unexpected getType call at $index in ${input.type}->${method.name}")
            }
            mutable.replaceInstruction(index, "invoke-static { v${call.registerC} }, $MOTION_SENSORS_CLASS->type($SENSOR)I")
            routed[method.name] = (routed[method.name] ?: 0) + 1
        }
    }
    if (routed.keys.containsAll(listOf("onSensorChanged", "onFlushCompleted")).not()) {
        throw PatchException("Expected getType() in onSensorChanged and onFlushCompleted of ${input.type}, found $routed")
    }
    motionLogger.info("Motion sensors: getType() routed in $routed")
}

private fun BytecodePatchContext.hookSensorEvents(input: ClassDef) {
    val method = input.methods.singleOrNull {
        it.name == "onSensorChanged" && it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf(SENSOR_EVENT)
    } ?: throw PatchException("No onSensorChanged in ${input.type}")
    val mutable = mutableMethodOf(method)
    // Code inserted before a branch target would be skipped by that branch.
    if (mutable.implementation!!.instructions.first().location.labels.isNotEmpty()) {
        throw PatchException("${input.type}->onSensorChanged starts with a branch target")
    }
    // The first instruction copies a parameter into a register of its own, which can hold the answer before it.
    val first = mutable.implementation!!.instructions.first()
    val answer = (first as? TwoRegisterInstruction)?.registerA
    val parameters = mutable.implementation!!.registerCount - 2
    if (!first.opcode.name.startsWith("move-object") || answer == null || answer >= parameters) {
        throw PatchException("${input.type}->onSensorChanged does not start by copying a parameter")
    }
    mutable.addInstructionsWithLabels(
        0,
        """
            invoke-static/range { p1 .. p1 }, $MOTION_SENSORS_CLASS->onEvent($SENSOR_EVENT)Z
            move-result v$answer
            if-eqz v$answer, :maps
            return-void
        """,
        ExternalLabel("maps", first),
    )
    motionLogger.info("Motion sensors: MotionSensors.onEvent at the start of ${input.type}->onSensorChanged")
}

private fun BytecodePatchContext.routeRegistrations(input: ClassDef) {
    // Maps' inertial start: the one method outside the class that reads one of its Sensor fields and registers.
    val starts = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type == input.type || classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            val readsSensor = code.any { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == input.type && it.type == SENSOR
                    }
            }
            if (readsSensor && code.any { memberKey(it) == REGISTER_LISTENER }) starts += method
        }
    }
    val start = starts.singleOrNull()
        ?: throw PatchException("Expected one inertial start registering ${input.type}'s sensors, found ${starts.joinToString()}")
    val mutable = mutableMethodOf(start)
    val code = mutable.implementation!!.instructions.toList()
    val sites = code.indices.filter { memberKey(code[it]) == REGISTER_LISTENER }
    sites.forEach { index ->
        val call = code[index] as? RegisterRangeInstruction
        if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL_RANGE || call.registerCount != 6) {
            throw PatchException("Unexpected registerListener call at $index in ${start.definingClass}->${start.name}")
        }
        val first = call.startRegister
        mutable.replaceInstruction(
            index,
            "invoke-static/range { v$first .. v${first + 5} }, " +
                "$MOTION_SENSORS_CLASS->register($SENSOR_MANAGER$SENSOR_LISTENER${SENSOR}II$HANDLER)Z",
        )
    }
    motionLogger.info("Motion sensors: ${sites.size} registerListener call(s) in ${start.definingClass}->${start.name} routed")
    nameStartedFlag(input, code)
}

// The "started" flag: the first boolean field of the input class that the start method ([code], as Maps has it) writes
// after its last registration, which must also be the last one it writes before the stop's unregisterListener.
private fun BytecodePatchContext.nameStartedFlag(input: ClassDef, code: List<Instruction>) {
    val registered = code.indexOfLast { memberKey(it) == REGISTER_LISTENER }
    val unregisters = (registered + 1 until code.size).firstOrNull { memberKey(code[it]) == UNREGISTER_LISTENER }
        ?: throw PatchException("No unregisterListener after the registrations of ${input.type}'s sensors")
    val written = (registered + 1 until unregisters).mapNotNull { index ->
        val instruction = code[index]
        if (instruction.opcode != Opcode.IPUT_BOOLEAN) return@mapNotNull null
        ((instruction as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == input.type }?.name
    }
    if (written.isEmpty() || written.first() != written.last()) {
        throw PatchException("Expected one started flag of ${input.type}, found writes of $written")
    }
    val method = classDefByOrNull(MOTION_SENSORS_CLASS)?.methods?.singleOrNull { it.name == "startedField" }
        ?: throw PatchException("Missing $MOTION_SENSORS_CLASS.startedField")
    mutableMethodOf(method).addInstructions(0, "const-string v0, \"${written.first()}\"\nreturn-object v0")
    motionLogger.info("Motion sensors: started flag ${input.type}->${written.first()}")
}

// The speed event: the type the car service's 200 ms speed mapper builds with a float and a time in milliseconds, and the
// event interface the mapper returns.
private class SpeedEvent(val type: String, val eventInterface: String)

private fun BytecodePatchContext.speedEvent(): SpeedEvent {
    val found = mutableListOf<Pair<Method, String>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.parameterTypes.map { it.toString() } != listOf(CAR_PROPERTY_VALUE)) return@forEach
            val code = method.implementation?.instructions ?: return@forEach
            if (code.none { (it as? WideLiteralInstruction)?.wideLiteral == SPEED_WINDOW_NS }) return@forEach
            if (code.count { memberKey(it) == DURATION_OF_MILLIS } != 1) return@forEach
            val built = code.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .filter { it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == SPEED_EVENT_PARAMETERS }
                .map { it.definingClass }.distinct()
            built.singleOrNull()?.let { found += method to it }
        }
    }
    val (mapper, type) = found.singleOrNull()
        ?: throw PatchException(
            "Expected one car speed mapper, found ${found.joinToString { "${it.first.definingClass}->${it.first.name} (${it.second})" }}",
        )
    val eventClass = classDefBy(type)
    val publicConstructor = eventClass.methods.any {
        it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == SPEED_EVENT_PARAMETERS && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
    if (!AccessFlags.PUBLIC.isSet(eventClass.accessFlags) || !publicConstructor) {
        throw PatchException("Speed event $type or its constructor is not public")
    }
    motionLogger.info("Wheel speed: event $type (${mapper.definingClass}->${mapper.name} returns ${mapper.returnType})")
    return SpeedEvent(type, mapper.returnType)
}

// The event bus: the class whose register method holds "GmmEventBusImpl.register ", and its post method: the one that
// takes the event interface, returns void and calls another such method of the class, and that a car property listener
// (a method taking a CarPropertyValue) calls.
private class EventBus(val type: String, val registerKey: String, val postKey: String)

private fun BytecodePatchContext.eventBus(event: SpeedEvent): EventBus {
    val registers = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val holds = method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == BUS_REGISTER
            } == true
            if (holds) registers += method
        }
    }
    val register = registers.singleOrNull()
        ?: throw PatchException("Expected one event bus register method, found ${registers.joinToString { "${it.definingClass}->${it.name}" }}")
    val busClass = classDefBy(register.definingClass)
    fun Method.takesEvent() = returnType == "V" && parameterTypes.map { it.toString() } == listOf(event.eventInterface)
    val posts = busClass.methods.filter { method ->
        method.takesEvent() && method.implementation?.instructions?.any { instruction ->
            val called = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            called != null && called.definingClass == busClass.type && called.name != method.name &&
                called.returnType == "V" && called.parameterTypes.map { it.toString() } == listOf(event.eventInterface)
        } == true
    }
    val post = posts.singleOrNull()
        ?: throw PatchException("Expected one post method in ${busClass.type}, found ${posts.joinToString { it.name }}")
    if (!AccessFlags.PUBLIC.isSet(busClass.accessFlags) || !AccessFlags.PUBLIC.isSet(post.accessFlags) ||
        AccessFlags.STATIC.isSet(post.accessFlags)
    ) {
        throw PatchException("Event bus ${busClass.type} or its post method ${post.name} is not public and virtual")
    }
    val postKey = "${busClass.type}->${post.name}(${event.eventInterface})V"
    var listenerCalls = 0
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.parameterTypes.map { it.toString() } != listOf(CAR_PROPERTY_VALUE)) return@forEach
            listenerCalls += method.implementation?.instructions?.count { memberKey(it) == postKey } ?: 0
        }
    }
    if (listenerCalls == 0) throw PatchException("No car property listener posts with $postKey")
    val registerKey = "${register.definingClass}->${register.name}" +
        register.parameterTypes.joinToString("", "(", ")") + register.returnType
    motionLogger.info(
        "Wheel speed: event bus ${busClass.type}, register ${register.name}, post ${post.name} " +
            "($listenerCalls call(s) from car property listeners)",
    )
    return EventBus(busClass.type, registerKey, postKey)
}

// WheelSpeed.postToMaps(Object bus, float m/s): (bus) bus.post(new event(m/s, now)); WheelSpeed.post calls it.
private fun BytecodePatchContext.addSpeedPost(event: SpeedEvent, bus: EventBus) {
    val wheelSpeed = mutableClassDefBy(WHEEL_SPEED_CLASS)
    if (wheelSpeed.methods.any { it.name == "postToMaps" }) throw PatchException("$WHEEL_SPEED_CLASS already has postToMaps")
    wheelSpeed.methods.add(
        ImmutableMethod(
            WHEEL_SPEED_CLASS,
            "postToMaps",
            listOf(ImmutableMethodParameter(OBJECT, null, null), ImmutableMethodParameter("F", null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(4),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    check-cast p0, ${bus.type}
                    invoke-static { }, Landroid/os/SystemClock;->elapsedRealtime()J
                    move-result-wide v0
                    invoke-static { v0, v1 }, $DURATION_OF_MILLIS
                    move-result-object v0
                    new-instance v1, ${event.type}
                    invoke-direct { v1, p1, v0 }, ${event.type}-><init>(F$DURATION)V
                    invoke-virtual { p0, v1 }, ${bus.postKey}
                    return-void
                """.trimIndent(),
            )
        },
    )
    val stub = wheelSpeed.methods.single {
        it.name == "post" && it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf(OBJECT, "F")
    }
    val code = stub.implementation!!.instructions.toList()
    if (code.size != 1 || code[0].opcode != Opcode.RETURN_VOID) {
        throw PatchException("$WHEEL_SPEED_CLASS->post is not the empty stub (${code.map { it.opcode }})")
    }
    stub.addInstructions(0, "invoke-static { p0, p1 }, $WHEEL_SPEED_CLASS->postToMaps(${OBJECT}F)V")
    motionLogger.info("Wheel speed: WheelSpeed.post builds ${event.type} and calls ${bus.postKey}")
}

// Maps' location pipeline start: the one method that creates the inertial monitor and loads the speed event's class;
// the first register call after that class goes on with WheelSpeed.start(bus).
private fun BytecodePatchContext.hookPipelineStart(event: SpeedEvent, bus: EventBus) {
    val starts = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            if (code.any { memberKey(it) == CREATE_INERTIALS_MONITOR } && code.any { it.loadsClass(event.type) }) starts += method
        }
    }
    val start = starts.singleOrNull()
        ?: throw PatchException("Expected one location pipeline start, found ${starts.joinToString { "${it.definingClass}->${it.name}" }}")
    val mutable = mutableMethodOf(start)
    val code = mutable.implementation!!.instructions.toList()
    val loads = code.indices.filter { code[it].loadsClass(event.type) }
    val load = loads.singleOrNull()
        ?: throw PatchException("Expected one const-class ${event.type} in ${start.definingClass}->${start.name}, found $loads")
    val index = (load + 1 until code.size).firstOrNull { memberKey(code[it]) == bus.registerKey }
        ?: throw PatchException("No ${bus.registerKey} after const-class ${event.type} in ${start.definingClass}->${start.name}")
    val call = code[index] as? FiveRegisterInstruction
    if (call == null || call.opcode != Opcode.INVOKE_VIRTUAL || call.registerCount != 3) {
        throw PatchException("Unexpected register call at $index in ${start.definingClass}->${start.name}")
    }
    mutable.addInstructions(
        index + 1,
        "invoke-static/range { v${call.registerC} .. v${call.registerC} }, $WHEEL_SPEED_CLASS->start($OBJECT)V",
    )
    motionLogger.info("Wheel speed: WheelSpeed.start after the register call at $index in ${start.definingClass}->${start.name}")
}

// Maps' location pipeline stop: the one call, outside finalize, of the method that deletes the inertial monitor;
// WheelSpeed.stop() goes right before it.
private fun BytecodePatchContext.hookPipelineStop() {
    val deletes = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { memberKey(it) == DELETE_INERTIALS_MONITOR } == true) deletes += method
        }
    }
    val delete = deletes.singleOrNull()
        ?: throw PatchException(
            "Expected one method deleting the inertial monitor, found ${deletes.joinToString { "${it.definingClass}->${it.name}" }}",
        )
    val deleteKey = "${delete.definingClass}->${delete.name}" + delete.parameterTypes.joinToString("", "(", ")") + delete.returnType
    val sites = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.name == "finalize") return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { memberKey(code[it]) == deleteKey }.forEach { sites += method to it }
        }
    }
    val (stop, index) = sites.singleOrNull()
        ?: throw PatchException(
            "Expected one call of $deleteKey outside finalize, found ${sites.joinToString { "${it.first.definingClass}->${it.first.name}@${it.second}" }}",
        )
    val mutable = mutableMethodOf(stop)
    // Code inserted before a branch target would be skipped by that branch.
    if (mutable.implementation!!.instructions[index].location.labels.isNotEmpty()) {
        throw PatchException("The call of $deleteKey in ${stop.definingClass}->${stop.name} is a branch target")
    }
    mutable.addInstructions(index, "invoke-static { }, $WHEEL_SPEED_CLASS->stop()V")
    motionLogger.info("Wheel speed: WheelSpeed.stop before $deleteKey at $index in ${stop.definingClass}->${stop.name}")
}

private fun Instruction.loadsClass(type: String) =
    opcode == Opcode.CONST_CLASS && ((this as ReferenceInstruction).reference as TypeReference).type == type
