package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.logging.Logger

// Speed limits, a separate patch on top of the core one. Maps shows the road's speed limit in a sign next to the speed.
// In guidance the limit comes from Google's route; in free drive Maps' speed-limit source reads it from the road data of
// each location, but only while two of Google's client parameters allow it: one turns the free-drive limit on, the other
// lifts a list of countries. The source keeps both, and the list, from its constructor. The patch gives the source true
// for both flags at the start of its constructor (SpeedLimits.freeDrive and everyCountry: true while the feature is on,
// else Google's value), so Maps computes the limit on every road whose data has one; the sign is Maps' own.
// The other hooks only count, for the report: locations with and without road data (Maps' location path), the roads'
// limits and countries (the free-drive computation), the source's switch between free drive and guidance, what the sign
// got, and the fixed speed cameras Maps received.
// Anchors: the sign's view model dumps "isSpeedometerEligible: false" and "speedLimit: "; its constructor's second
// parameter is the source, whose constructor takes (…, Executor, boolean, a set, boolean, …) and stores the three in
// fields. The fixed cameras' holder dumps "  latestFixedCameraDiff: " from a field whose class takes (added, removed).
// Required: a missing anchor, an ambiguity or another shape fails the patch.

private const val SPEED_LIMITS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/SpeedLimits;"
private const val SIGN_DUMP = "isSpeedometerEligible: false"
private const val SIGN_LIMIT_DUMP = "speedLimit: "
private const val CAMERA_DIFF_DUMP = "  latestFixedCameraDiff: "
private const val EXECUTOR = "Ljava/util/concurrent/Executor;"
private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private val speedLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.SpeedLimitsPatch")

@Suppress("unused")
val speedLimitsPatch = bytecodePatch(
    name = "Speed limits",
    description = "Shows Maps' own speed limit sign also without guidance, on every road where Google's map data has a " +
        "limit. Google turns it on for this app only in some countries.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireSpeedLimitsMethods()
        val source = limitSource()
        forceSourceFlags(source)
        countRoads(source)
        countLocations(source)
        hookGuidanceFlag(source.type, "$SPEED_LIMITS_CLASS->guidance(Z)V")
        countSignUpdates(source)
        countFixedCameras()
        IncludedFeatures.features += "speed_limits"
    }
}

// The speed-limit source: its class, constructor, the fields of its three values and the sign's class.
private class LimitSource(
    val type: String,
    val constructor: Method,
    val freeDrive: FieldReference,
    val everyCountry: FieldReference,
    val freeDriveParameter: Int,
    val countriesParameter: Int,
    val everyCountryParameter: Int,
    val sign: ClassDef,
    val signDump: Method,
)

private fun Instruction.speedString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.speedField() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.speedMethod() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.speedRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

private fun Instruction.writesRegister(register: Int) =
    opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA?.let {
        it == register || opcode.setsWideRegister() && it + 1 == register
    } == true

private fun FieldReference.speedKey() = "$definingClass->$name:$type"

private fun isExtension(type: String) = type.startsWith("Lapp/morphe/extension/")

private fun BytecodePatchContext.requireSpeedLimitsMethods() {
    requireExtensionMethod(SPEED_LIMITS_CLASS, "source", listOf("Z", "Ljava/lang/Object;", "Z"), "V")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "freeDrive", listOf("Z"), "Z")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "everyCountry", listOf("Z"), "Z")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "roadData", listOf("Z"), "V")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "road", listOf("Ljava/lang/Object;", STRING), "V")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "guidance", listOf("Z"), "V")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "sign", listOf("I", "Ljava/lang/Object;"), "V")
    requireExtensionMethod(SPEED_LIMITS_CLASS, "fixedCameras", listOf(LIST, LIST), "V")
}

// The register of parameter [index] (0 = the first after this) of an instance method.
private fun parameterRegister(method: Method, index: Int): Int {
    val registers = method.implementation?.registerCount ?: throw PatchException("No code in $method")
    val types = method.parameterTypes.map { it.toString() }
    val ins = 1 + types.sumOf { if (it == "J" || it == "D") 2 else 1 }
    return registers - ins + 1 + types.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }
}

// The p-number of parameter [index] of an instance method (p0 is this).
private fun parameterP(method: Method, index: Int): Int =
    1 + method.parameterTypes.take(index).sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }

private fun BytecodePatchContext.isSetType(type: String): Boolean {
    var current: String? = type
    val seen = mutableSetOf<String>()
    while (current != null && current.startsWith("L") && seen.add(current)) {
        val classDef = classDefByOrNull(current) ?: return false
        if ("Ljava/util/Set;" in classDef.interfaces) return true
        current = classDef.superclass
    }
    return false
}

// The speed limit sign's class with its dump, and the type of the source it reads (its constructor's second parameter).
private fun BytecodePatchContext.signAndSource(): Triple<ClassDef, Method, String> {
    val dumps = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.speedString() == SIGN_DUMP } == true) dumps += classDef to method
        }
    }
    val (sign, signDump) = dumps.singleOrNull() ?: throw PatchException("Expected one dump with '$SIGN_DUMP', found ${dumps.map { it.second }}")
    val signConstructors = sign.methods.filter { it.name == "<init>" }
    val signConstructor = signConstructors.singleOrNull()
        ?: throw PatchException("Expected one constructor in the speed limit sign ${sign.type}, found ${signConstructors.size}")
    val type = signConstructor.parameterTypes.getOrNull(1)?.toString()
        ?: throw PatchException("The speed limit sign's constructor $signConstructor has no second parameter")
    return Triple(sign, signDump, type)
}

internal fun BytecodePatchContext.speedLimitSourceType(): String = signAndSource().third

private fun BytecodePatchContext.limitSource(): LimitSource {
    val (sign, signDump, type) = signAndSource()
    val sourceClass = classDefByOrNull(type) ?: throw PatchException("Missing speed limit source $type")
    val constructors = sourceClass.methods.filter { it.name == "<init>" }
    val constructor = constructors.singleOrNull() ?: throw PatchException("Expected one constructor in $type, found ${constructors.size}")
    val parameters = constructor.parameterTypes.map { it.toString() }
    if (parameters.size != 7 || parameters[2] != EXECUTOR || parameters[3] != "Z" || !isSetType(parameters[4]) || parameters[5] != "Z") {
        throw PatchException("Unexpected speed limit source constructor $constructor")
    }
    val code = constructor.implementation!!.instructions.toList()
    val thisRegister = parameterRegister(constructor, 0) - 1
    // The field each of the three parameters is stored in, with the parameter's register unchanged before.
    fun storedIn(index: Int, opcode: Opcode): FieldReference {
        val register = parameterRegister(constructor, index)
        val stores = code.indices.filter { i ->
            code[i].opcode == opcode && (code[i] as TwoRegisterInstruction).registerA == register &&
                (code[i] as TwoRegisterInstruction).registerB == thisRegister && code[i].speedField()?.definingClass == type
        }
        val store = stores.singleOrNull() ?: throw PatchException("Expected one store of parameter $index in $constructor, found ${stores.size}")
        if ((0 until store).any { code[it].writesRegister(register) }) throw PatchException("Parameter $index of $constructor changes before its store")
        return code[store].speedField()!!
    }
    val freeDrive = storedIn(3, Opcode.IPUT_BOOLEAN)
    storedIn(4, Opcode.IPUT_OBJECT)
    val everyCountry = storedIn(5, Opcode.IPUT_BOOLEAN)
    speedLogger.info("Speed limits: source $type (free drive ${freeDrive.name}, every country ${everyCountry.name}), sign ${sign.type}")
    return LimitSource(type, constructor, freeDrive, everyCountry, 3, 4, 5, sign, signDump)
}

// At the start of the source's constructor: Google's three values to SpeedLimits.source, then both flags through it.
private fun BytecodePatchContext.forceSourceFlags(source: LimitSource) {
    val method = mutableMethodOf(source.constructor)
    val freeDrive = parameterP(source.constructor, source.freeDriveParameter)
    val countries = parameterP(source.constructor, source.countriesParameter)
    val everyCountry = parameterP(source.constructor, source.everyCountryParameter)
    if (countries != freeDrive + 1 || everyCountry != countries + 1) throw PatchException("The source's values are not in a row in ${source.constructor}")
    method.addInstructions(
        0,
        """
            invoke-static/range { p$freeDrive .. p$everyCountry }, $SPEED_LIMITS_CLASS->source(ZLjava/lang/Object;Z)V
            invoke-static/range { p$freeDrive .. p$freeDrive }, $SPEED_LIMITS_CLASS->freeDrive(Z)Z
            move-result p$freeDrive
            invoke-static/range { p$everyCountry .. p$everyCountry }, $SPEED_LIMITS_CLASS->everyCountry(Z)Z
            move-result p$everyCountry
        """.trimIndent(),
    )
    speedLogger.info("Speed limits: both flags of ${source.type} pass through SpeedLimits from its constructor")
}

// The free-drive computation: the source's only method that reads the every-country flag. Before that read it loads the
// road's limits and country (a string) from the same road object and checks both for null:
// iget-object vL, vR, limits; iget-object vC, vR, country; if-eqz vL; if-eqz vC; iget-boolean every country.
private fun BytecodePatchContext.countRoads(source: LimitSource) {
    val reads = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].speedField()?.speedKey() == source.everyCountry.speedKey() }
                .forEach { reads += method to it }
        }
    }
    val (site, read) = reads.singleOrNull() ?: throw PatchException("Expected one read of the every-country flag, found ${reads.map { it.first }}")
    if (site.definingClass != source.type) throw PatchException("The every-country flag is read outside the source, in $site")
    val code = site.implementation!!.instructions.toList()
    if (read < 4) throw PatchException("No road checks before the every-country flag in $site")
    val limits = code[read - 4] as? TwoRegisterInstruction
    val country = code[read - 3] as? TwoRegisterInstruction
    val limitsCheck = code[read - 2] as? OneRegisterInstruction
    val countryCheck = code[read - 1] as? OneRegisterInstruction
    val limitsField = code[read - 4].speedField()
    val countryField = code[read - 3].speedField()
    if (limits == null || country == null || limitsCheck == null || countryCheck == null || limitsField == null || countryField == null ||
        code[read - 4].opcode != Opcode.IGET_OBJECT || code[read - 3].opcode != Opcode.IGET_OBJECT ||
        countryField.type != STRING || limitsField.type == STRING || limitsField.definingClass != countryField.definingClass ||
        limits.registerB != country.registerB || limits.registerA == country.registerA ||
        code[read - 2].opcode != Opcode.IF_EQZ || limitsCheck.registerA != limits.registerA ||
        code[read - 1].opcode != Opcode.IF_EQZ || countryCheck.registerA != country.registerA
    ) {
        throw PatchException("Unexpected road checks before the every-country flag in $site")
    }
    val limitsRegister = limits.registerA
    val countryRegister = country.registerA
    if (limitsRegister > 15 || countryRegister > 15) throw PatchException("Road registers out of range in $site")
    if (read - 2 in jumpTargets(site, code)) throw PatchException("No straight-line point before the road checks in $site")
    mutableMethodOf(site).addInstructions(
        read - 2,
        "invoke-static { v$limitsRegister, v$countryRegister }, $SPEED_LIMITS_CLASS->road(Ljava/lang/Object;$STRING)V",
    )
    speedLogger.info("Speed limits: the road's limits ${limitsField.name} and country ${countryField.name} in $site go to SpeedLimits.road")
}

// Maps' location path: iget-boolean free-drive flag; if-eqz; invoke-virtual has-road-data()Z; move-result vY; if-eqz vY;
// invoke-virtual the free-drive computation. One such place.
private fun BytecodePatchContext.countLocations(source: LimitSource) {
    val matches = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            for (i in 0 until code.size - 5) {
                if (code[i].opcode != Opcode.IGET_BOOLEAN || code[i].speedField()?.speedKey() != source.freeDrive.speedKey()) continue
                val flag = (code[i] as TwoRegisterInstruction).registerA
                val check = code[i + 1]
                val has = code[i + 2]
                val result = code[i + 3]
                val hasCheck = code[i + 4]
                val compute = code[i + 5]
                val hasMethod = has.speedMethod()
                val computeMethod = compute.speedMethod()
                if (check.opcode == Opcode.IF_EQZ && (check as OneRegisterInstruction).registerA == flag &&
                    has.opcode == Opcode.INVOKE_VIRTUAL && hasMethod != null && hasMethod.parameterTypes.isEmpty() && hasMethod.returnType == "Z" &&
                    result.opcode == Opcode.MOVE_RESULT && hasCheck.opcode == Opcode.IF_EQZ &&
                    (hasCheck as OneRegisterInstruction).registerA == (result as OneRegisterInstruction).registerA &&
                    compute.opcode == Opcode.INVOKE_VIRTUAL && computeMethod?.definingClass == source.type && computeMethod.returnType == "V" &&
                    computeMethod.parameterTypes.size == 1 && computeMethod.parameterTypes[0].toString() == hasMethod.definingClass &&
                    compute.speedRegisters().getOrNull(1) == has.speedRegisters().singleOrNull()
                ) {
                    matches += method to i + 4
                }
            }
        }
    }
    val (site, index) = matches.singleOrNull() ?: throw PatchException("Expected one location path into the free-drive limit, found ${matches.map { it.first }}")
    val code = site.implementation!!.instructions.toList()
    if (index in jumpTargets(site, code)) throw PatchException("No straight-line point after the road data check in $site")
    val register = (code[index - 1] as OneRegisterInstruction).registerA
    mutableMethodOf(site).addInstructions(
        index,
        "invoke-static/range { v$register .. v$register }, $SPEED_LIMITS_CLASS->roadData(Z)V",
    )
    speedLogger.info("Speed limits: $site gives whether a location has road data to SpeedLimits.roadData")
}

// The source's only boolean that changes (its two Google flags are final): true while it reads the route in guidance.
// Every write outside its constructor (two in 26.11.300005.E, in one method: false in free drive, true when guidance starts)
// first goes to [callback], a static method taking the boolean. Also used by Traffic delay and trip bar, in either order.
internal fun BytecodePatchContext.hookGuidanceFlag(sourceType: String, callback: String) {
    val sourceClass = classDefByOrNull(sourceType) ?: throw PatchException("Missing $sourceType")
    val flags = sourceClass.fields.filter {
        it.type == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.FINAL.isSet(it.accessFlags)
    }
    val guidance = flags.singleOrNull() ?: throw PatchException("Expected one changing boolean in $sourceType, found ${flags.map { it.name }}")
    val key = "$sourceType->${guidance.name}:Z"
    val writes = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.definingClass == sourceType && method.name == "<init>") return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { code[it].speedField()?.speedKey() == key }.forEach { index ->
                if (code[index].opcode == Opcode.IPUT_BOOLEAN) writes += method to index
            }
        }
    }
    val sites = writes.map { it.first }.distinct()
    if (writes.size != 2 || sites.size != 1) throw PatchException("Expected two writes of $key in one method, found ${writes.map { it.first }}")
    val site = sites.single()
    val code = site.implementation!!.instructions.toList()
    val targets = jumpTargets(site, code)
    val method = mutableMethodOf(site)
    writes.map { it.second }.sortedDescending().forEach { index ->
        if (index in targets) throw PatchException("No straight-line point before the write of $key in $site at $index")
        val register = (code[index] as TwoRegisterInstruction).registerA
        method.addInstructions(index, "invoke-static/range { v$register .. v$register }, $callback")
    }
    speedLogger.info("Guidance flag: $site gives the speed limit source's ${guidance.name} to $callback")
}

// The sign's limit field: read last before "speedLimit: " in its dump and appended as an int after it. Its only writer
// outside the sign's constructor, an instance method (int limit, units), passes both to SpeedLimits.sign at its start.
private fun BytecodePatchContext.countSignUpdates(source: LimitSource) {
    val dump = source.signDump.implementation!!.instructions.toList()
    val label = dump.indexOfFirst { it.speedString() == SIGN_LIMIT_DUMP }
    if (label < 0) throw PatchException("No '$SIGN_LIMIT_DUMP' in ${source.signDump}")
    val read = (label - 1 downTo 0).firstOrNull { dump[it].opcode == Opcode.IGET }
        ?: throw PatchException("No limit read before '$SIGN_LIMIT_DUMP' in ${source.signDump}")
    val limit = dump[read].speedField()
    val limitRegister = (dump[read] as TwoRegisterInstruction).registerA
    if (limit == null || limit.definingClass != source.sign.type || limit.type != "I") throw PatchException("Unexpected limit read in ${source.signDump}")
    val appended = (label + 1 until minOf(dump.size, label + 4)).any { i ->
        val call = dump[i].speedMethod()
        call?.definingClass == "Ljava/lang/StringBuilder;" && call.name == "append" &&
            call.parameterTypes.map { it.toString() } == listOf("I") && dump[i].speedRegisters().getOrNull(1) == limitRegister
    }
    if (!appended) throw PatchException("The limit read in ${source.signDump} is not what it prints")
    val writers = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.definingClass == source.sign.type && method.name == "<init>") return@forEach
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            code.indices.filter { code[it].opcode == Opcode.IPUT && code[it].speedField()?.speedKey() == limit.speedKey() }
                .forEach { writers += method to it }
        }
    }
    val (writer, write) = writers.singleOrNull() ?: throw PatchException("Expected one write of the sign's limit, found ${writers.map { it.first }}")
    val parameters = writer.parameterTypes.map { it.toString() }
    if (AccessFlags.STATIC.isSet(writer.accessFlags) || parameters.size != 2 || parameters[0] != "I" || !parameters[1].startsWith("L") ||
        writer.returnType != "V"
    ) {
        throw PatchException("Unexpected writer of the sign's limit $writer")
    }
    val code = writer.implementation!!.instructions.toList()
    val register = parameterRegister(writer, 0)
    if ((code[write] as TwoRegisterInstruction).registerA != register || (0 until write).any { code[it].writesRegister(register) }) {
        throw PatchException("The sign's limit in $writer is not its first parameter")
    }
    mutableMethodOf(writer).addInstructions(0, "invoke-static/range { p1 .. p2 }, $SPEED_LIMITS_CLASS->sign(ILjava/lang/Object;)V")
    speedLogger.info("Speed limits: the sign's limit ${limit.name} and its units go from $writer to SpeedLimits.sign")
}

// The fixed cameras' holder: the field read last before "  latestFixedCameraDiff: " in its dump; that field's class
// takes (added, removed) in its only constructor, whose start passes both to SpeedLimits.fixedCameras.
private fun BytecodePatchContext.countFixedCameras() {
    val dumps = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (isExtension(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any { it.speedString() == CAMERA_DIFF_DUMP } == true) dumps += method
        }
    }
    val dump = dumps.singleOrNull() ?: throw PatchException("Expected one dump with '$CAMERA_DIFF_DUMP', found $dumps")
    val code = dump.implementation!!.instructions.toList()
    val label = code.indexOfFirst { it.speedString() == CAMERA_DIFF_DUMP }
    val read = (label - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.IGET_OBJECT }
        ?: throw PatchException("No camera change read before '$CAMERA_DIFF_DUMP' in $dump")
    val field = code[read].speedField()
    if (field == null || field.definingClass != dump.definingClass) throw PatchException("Unexpected camera change read in $dump")
    val diffClass = classDefByOrNull(field.type) ?: throw PatchException("Missing camera change class ${field.type}")
    val constructors = diffClass.methods.filter { it.name == "<init>" }
    val constructor = constructors.singleOrNull() ?: throw PatchException("Expected one constructor in ${field.type}, found ${constructors.size}")
    if (constructor.parameterTypes.map { it.toString() } != listOf(LIST, LIST)) throw PatchException("Unexpected camera change constructor $constructor")
    mutableMethodOf(constructor).addInstructions(
        0,
        "invoke-static/range { p1 .. p2 }, $SPEED_LIMITS_CLASS->fixedCameras($LIST$LIST)V",
    )
    speedLogger.info("Speed limits: each change of Maps' fixed cameras ($constructor) goes to SpeedLimits.fixedCameras")
}
