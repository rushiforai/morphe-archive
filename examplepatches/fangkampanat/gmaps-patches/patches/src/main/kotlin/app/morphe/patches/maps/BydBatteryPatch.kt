package app.morphe.patches.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.logging.Logger

private const val EXTENSION = "Lapp/morphe/extension/maps/patches/"
private const val BATTERY = "${EXTENSION}BydBatteryPatch;"
private const val GUIDANCE = "${EXTENSION}BydGuidanceBattery;"
private const val BRIDGE = "${EXTENSION}BydMapsBridge;"
private const val NAVIGATION_SERVICE = "Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;"
private const val TEXT_VIEW = "Landroid/support/v7/widget/AppCompatTextView;"
private const val OBJECT = "Ljava/lang/Object;"
private const val STRING = "Ljava/lang/String;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val INTEGER = "Ljava/lang/Integer;"
private const val DURATION = "Lj\$/time/Duration;"
private const val DESIRED_WIDTH = "Landroid/text/Layout;->getDesiredWidth(Ljava/lang/CharSequence;Landroid/text/TextPaint;)F"

// Strings that name the methods to hook.
private const val PROVIDER_STRING = "demo-vemlite"
private const val CAR_STRING = "projected"
private const val GUIDANCE_STRING = "SharedGuidedNavViewModelImpl.onNavigationUiStateChanged"
private const val ARRIVAL_STRING = "Invalid number for destinationIndex: %d, needs to be [0, %d)."
private val log = Logger.getLogger("app.morphe.patches.maps.BydBatteryPatch")

/** The route preview's battery level: the driver's choice, else Maps' estimate, else 90%. */
private val levelOpcodes = listOf(
    Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.IF_EQZ,
    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.GOTO, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET, Opcode.GOTO,
    Opcode.CONST_16, Opcode.RETURN,
)

private const val LEVEL_ESTIMATE = 8

/** How Maps turns the model of a car on Android Auto into what a provider publishes. */
private val carOpcodes = listOf(
    Opcode.NEW_INSTANCE, Opcode.CONST_STRING, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST, Opcode.IGET_OBJECT,
    // 5: the conversion.
    Opcode.SGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
    // 8: the metadata, its source and the source's presence bit.
    Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.IGET_OBJECT,
    Opcode.CHECK_CAST, Opcode.IPUT, Opcode.IGET, Opcode.OR_INT_LIT8, Opcode.IPUT,
    // 18: the metadata put into the model, with its presence bit.
    Opcode.INVOKE_VIRTUAL, Opcode.IGET_OBJECT, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
    Opcode.CHECK_CAST, Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.IPUT_OBJECT, Opcode.IGET, Opcode.OR_INT_LIT16,
    Opcode.IPUT,
    // 30: the finished model and its envelope.
    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.CHECK_CAST, Opcode.NEW_INSTANCE,
    Opcode.CONST_4, Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT,
)

private class TextCall(val method: Method, val index: Int, val call: MethodReference)

private class Anchors {
    val strings = listOf(PROVIDER_STRING, CAR_STRING, GUIDANCE_STRING, ARRIVAL_STRING).associateWith { mutableListOf<Method>() }
    val levels = mutableListOf<Method>()
    val measures = mutableListOf<Method>()
    val textCalls = mutableListOf<TextCall>()
}

private fun batteryGuard(ok: Boolean, why: String, at: Any) {
    if (!ok) throw PatchException("Unrecognized battery layout: $why in $at")
}

private fun <T> List<T>.only(what: String): T = singleOrNull()
    ?: throw PatchException("BYD battery: expected one $what, found $size${if (size in 1..5) ": $this" else ""}")

/**
 * Battery on arrival for BYD cars (hooks inspected on 26.49.01). The extension reads the car and builds the model an
 * Android Auto car would send; here Maps' own provider publishes it, the route preview starts from the car's level, and
 * the navigation bar's time text gets the battery Maps expects at the next stop. Every hook is resolved and checked
 * before the first change. Code that needs Maps' types is written into the extension's bridge class with the types found
 * here, so nothing is looked up by name while Maps runs.
 */
@Suppress("unused")
val bydBatteryPatch = bytecodePatch(
    name = "BYD battery on arrival",
    description = "Shows the battery left on arrival in the route preview and during navigation, on fully electric BYD " +
        "cars with DiLink 3. Experimental, made for Maps 26.49. You can adjust the energy use in Maps Settings.",
    default = false,
) {
    compatibleWith(compatibility)
    dependsOn(googleMapsMicroGPatch, mapsSettingsRowsPatch)

    execute {
        batteryGuard(classDefByOrNull(NAVIGATION_SERVICE) != null, "Maps' navigation service is missing", NAVIGATION_SERVICE)
        val start = findSuperclassHook(MAPS_APPLICATION_CLASS, "BYD battery start") {
            it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val anchors = batteryAnchors()
        val provider = providerPlan(anchors)
        val car = carPlan(anchors, provider)
        val arrival = arrivalPlan(anchors)
        val guidance = guidancePlan(anchors, arrival)
        val view = timeViewPlan(anchors)
        val level = levelPlan(anchors)

        start.addInstructions(0, "invoke-static/range { p0 .. p0 }, $BATTERY->onApplicationCreate(Landroid/app/Application;)V")
        provider.hook()
        guidance.hook()
        view.hook()
        level.hook()

        writeBridge("model", 5, car.model)
        writeBridge("envelope", 6, car.envelope)
        writeBridge("publish", 1, provider.publish)
        writeBridge("arrival", 6, guidance.arrival)
        writeBridge("timeWidth", 2, view.width)
        enableSettingsRow("bydBatteryRow")
        log.info("BYD battery: provider ${provider.republish}; car model ${car.method}; level ${level.method}; " +
            "guidance ${guidance.update}; time text ${guidance.binding.method}@${guidance.binding.index}; " +
            "time view ${view.measure}; Settings row enabled")
    }
}

private fun BytecodePatchContext.batteryAnchors() = Anchors().also { found ->
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        val textView = classDef.superclass == TEXT_VIEW
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            var size = 0
            code.forEachIndexed { index, instruction ->
                size++
                instruction.getReference<StringReference>()?.let { text ->
                    found.strings[text.string]?.let { methods -> if (method !in methods) methods.add(method) }
                }
                val call = instruction.getReference<MethodReference>() ?: return@forEachIndexed
                if (instruction.opcode == Opcode.INVOKE_INTERFACE && call.returnType == TEXT && call.parameterTypes.isEmpty())
                    found.textCalls.add(TextCall(method, index, call))
                if (textView && method.name == "onMeasure" && call.toString() == DESIRED_WIDTH && method !in found.measures)
                    found.measures.add(method)
            }
            if (size == levelOpcodes.size && method.returnType == "I" && method.parameterTypes.isEmpty()) {
                val body = code.toList()
                if (body.map { it.opcode } == levelOpcodes && body[5].call()?.toString() == "$INTEGER->intValue()I" &&
                    body[12].literal() == 90) found.levels.add(method)
            }
        }
    }
}

private class LevelPlan(val method: MutableMethod, val estimate: FieldReference) {
    fun hook() {
        // The replaced read keeps the label of the "nothing chosen" branch.
        method.replaceInstruction(LEVEL_ESTIMATE, "invoke-static { }, $BATTERY->previewBatteryPercent()I")
        method.addInstructionsWithLabels(LEVEL_ESTIMATE + 1, """
            move-result v0
            if-ltz v0, :maps
            return v0
            :maps
            iget-object v1, v1, $estimate
        """.trimIndent())
        val after = method.code()
        batteryGuard(after.size == levelOpcodes.size + 4 && after[LEVEL_ESTIMATE].labels() == 1 &&
            after[LEVEL_ESTIMATE].call()?.definingClass == BATTERY && after[LEVEL_ESTIMATE + 3].opcode == Opcode.RETURN &&
            after[LEVEL_ESTIMATE + 4].field()?.toString() == estimate.toString(), "the car's level comes before Maps' estimate", method)
    }
}

/** The level a preview starts from: what the driver set on that screen stays first. */
private fun BytecodePatchContext.levelPlan(anchors: Anchors): LevelPlan {
    val method = mutable(anchors.levels.only("preview battery level"))
    val code = method.code()
    val estimate = code[LEVEL_ESTIMATE]
    batteryGuard(method.implementation!!.registerCount == 2 && code[4].a() == 0 && code[LEVEL_ESTIMATE].labels() == 1 &&
        estimate.a() == 1 && estimate.b() == 1 && estimate.field()?.definingClass == method.definingClass,
        "Maps' estimate follows the driver's choice", method)
    return LevelPlan(method, estimate.field()!!)
}

private class ProviderPlan(
    val republish: MutableMethod, val constructor: MutableMethod, val publishAt: Int, val envelopeInit: MethodReference,
    val watchInit: MethodReference, val end: Int, val self: Int,
) {
    val envelopeType: String = envelopeInit.definingClass
    val modelType = envelopeInit.parameterTypes[1].toString()

    val publish = """
        check-cast p0, ${republish.definingClass}
        invoke-virtual { p0 }, $republish
        return-void
    """

    fun hook() {
        // The replaced call keeps the branch label, so Maps' "nothing to publish" path passes the extension too.
        val call = republish.code()[publishAt]
        val (publisher, envelope) = call.invokeRegisters()!!
        val target = call.call()!!
        val size = republish.code().size
        republish.replaceInstruction(publishAt, "invoke-static { v$envelope }, $BATTERY->envelope($OBJECT)$OBJECT")
        republish.addInstructions(publishAt + 1, """
            move-result-object v$envelope
            check-cast v$envelope, $envelopeType
            invoke-virtual { v$publisher, v$envelope }, $target
        """.trimIndent())
        val after = republish.code()
        batteryGuard(after.size == size + 3 && after[publishAt].call()?.definingClass == BATTERY &&
            after[publishAt + 3].call()?.toString() == target.toString() &&
            after[publishAt + 4].opcode == Opcode.RETURN_VOID, "the published model passes the extension", republish)
        constructor.addInstructions(end, "invoke-static/range { v$self .. v$self }, $BATTERY->registerProvider($OBJECT)V")
        batteryGuard(constructor.code().let { it.size == end + 2 && it[end].call()?.definingClass == BATTERY &&
            it[end + 1].opcode == Opcode.RETURN_VOID }, "a new provider is registered last", constructor)
    }
}

/** Maps' provider of its demo model: its publishing method and its constructor. */
private fun BytecodePatchContext.providerPlan(anchors: Anchors): ProviderPlan {
    val found = anchors.strings.getValue(PROVIDER_STRING).only("model provider")
    publicMember(found)
    val republish = mutable(found)
    val code = republish.code()
    batteryGuard(found.name != "<init>" && found.returnType == "V" && found.parameterTypes.isEmpty() &&
        !AccessFlags.STATIC.isSet(found.accessFlags), "publishing method", found)
    val envelopeAt = code.indices.filter { at -> code[at].call()?.let {
        it.name == "<init>" && it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == STRING } == true }
        .only("envelope in $found")
    val envelopeInit = code[envelopeAt].call()!!
    val watchInit = code[envelopeAt - 1].call()
    batteryGuard(watchInit != null && watchInit.toString() ==
        "${envelopeInit.parameterTypes[2]}-><init>(${DURATION}I)V" && code[envelopeAt - 2].let {
        it.opcode == Opcode.CONST_4 && it.literal() == 3 && it.a() == code[envelopeAt - 1].invokeRegisters()!![2] },
        "the model's age starts at its publication", found)
    val publishAt = code.indices.filter { at -> code[at].call()?.let {
        it.name != "<init>" && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf(envelopeInit.definingClass) } == true }
        .only("publication in $found")
    val operands = code[publishAt].invokeRegisters()!!
    batteryGuard(code[publishAt].opcode == Opcode.INVOKE_VIRTUAL && operands.size == 2 && operands[0] != operands[1] &&
        code[publishAt + 1].opcode == Opcode.RETURN_VOID, "the model is published last", found)

    val constructor = mutable(classDefBy(found.definingClass).methods.filter { it.name == "<init>" }.only("provider constructor"))
    val body = constructor.code()
    val self = constructor.firstParameter() - 1
    batteryGuard(body.last().opcode == Opcode.RETURN_VOID && body.count { it.opcode == Opcode.RETURN_VOID } == 1 &&
        body.last().labels() == 0 && constructor.implementation!!.tryBlocks.isEmpty() && body.none { it.writes(self) },
        "one end that still holds the provider", constructor)
    return ProviderPlan(republish, constructor, publishAt, envelopeInit, watchInit!!, body.lastIndex, self)
}

private class CarPlan(val method: Method, val model: String, val envelope: String)

/** The steps Maps takes for a car on Android Auto, to repeat them for the extension's model. */
private fun BytecodePatchContext.carPlan(anchors: Anchors, provider: ProviderPlan): CarPlan {
    val method = anchors.strings.getValue(CAR_STRING).filter { method ->
        method.code().any { it.call()?.toString() == provider.envelopeInit.toString() } }.only("Android Auto model")
    val whole = method.code()
    val first = whole.indices.filter { whole[it].getReference<StringReference>()?.string == CAR_STRING }.only("model label in $method") - 1
    batteryGuard(first >= 0 && first + carOpcodes.size <= whole.size, "model block", method)
    val code = whole.subList(first, first + carOpcodes.size)
    batteryGuard(code.map { it.opcode } == carOpcodes, "model block", method)

    val zero = code[5].field()!!
    val convert = code[6].call()!!
    val metadata = code[8].field()!!
    val newBuilder = code[9].call()!!
    val prepare = code[11].call()!!
    val instance = code[12].field()!!
    val source = code[14].field()!!
    val metadataBits = code[15].field()!!
    val metadataField = code[26].field()!!
    val modelBits = code[27].field()!!
    val build = code[21].call()!!
    val message = newBuilder.definingClass
    val builder = newBuilder.returnType
    val metadataType = metadata.type
    val modelType = provider.modelType
    batteryGuard(zero.toString() == "$DURATION->ZERO:$DURATION" &&
        convert.parameterTypes.map(CharSequence::toString).let { it.size == 2 && it[1] == DURATION } &&
        convert.returnType == builder && metadata.definingClass == metadataType &&
        newBuilder.toString() == "$message->createBuilder()$builder" && prepare.toString() == "$builder->copyOnWrite()V" &&
        instance.definingClass == builder && instance.type == message && build.toString() == "$builder->build()$message",
        "model messages", method)
    batteryGuard(source.definingClass == metadataType && source.type == "I" && metadataBits.definingClass == metadataType &&
        metadataBits.type == "I" && metadataBits.name != source.name && code[17].field().toString() == metadataBits.toString() &&
        code[16].literal() == 4 && metadataField.definingClass == modelType && metadataField.type == metadataType &&
        modelBits.definingClass == modelType && modelBits.type == "I" && code[29].field().toString() == modelBits.toString() &&
        code[28].literal() == 128, "model metadata", method)
    batteryGuard(code[18].call().toString() == prepare.toString() && code[30].call().toString() == build.toString() &&
        code[19].field().toString() == instance.toString() && code[13].type() == metadataType && code[23].type() == metadataType &&
        code[20].type() == modelType && code[33].type() == modelType && code[34].type() == provider.watchInit.definingClass &&
        code[36].call().toString() == provider.watchInit.toString() && code[37].call().toString() == provider.envelopeInit.toString(),
        "model types", method)

    // Which object each step works on.
    val modelBuilder = code[7].a()
    val metadataBuilder = code[10].a()
    val watch = code[36].invokeRegisters()!!
    batteryGuard(code[6].invokeRegisters()!![1] == code[5].a() && code[9].invokeRegisters() == listOf(code[8].a()) &&
        code[11].invokeRegisters() == listOf(metadataBuilder) && code[12].b() == metadataBuilder && code[14].b() == code[13].a() &&
        code[18].invokeRegisters() == listOf(modelBuilder) && code[19].b() == modelBuilder &&
        code[21].invokeRegisters() == listOf(metadataBuilder) && code[26].a() == code[23].a() && code[26].b() == code[20].a() &&
        code[30].invokeRegisters() == listOf(modelBuilder) && code[37].invokeRegisters() ==
        listOf(code[0].a(), code[1].a(), code[33].a(), code[34].a()) && watch[0] == code[34].a(), "model steps", method)
    batteryGuard(constantBefore(whole, first + 14, code[14].a()) == 1, "a car's own model has source 1", method)
    batteryGuard(constantBefore(whole, first + 36, watch[1]) == 0 && code[35].a() == watch[2] && code[35].literal() == 3,
        "the model's age starts at its publication", method)

    val carType = convert.parameterTypes[0].toString()
    val empty = classDefBy(carType).fields.filter { it.type == carType && AccessFlags.STATIC.isSet(it.accessFlags) }
        .only("empty car message in $carType")
    val parse = classDefBy(message).methods.filter { it.name == "parseFrom" && it.returnType == message &&
        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map(CharSequence::toString) == listOf(message, "[B") }
        .only("parser of $message")
    listOf(convert, newBuilder, prepare, build, provider.watchInit, provider.envelopeInit, parse).forEach { publicMember(it) }
    listOf(zero, metadata, instance, source, metadataBits, metadataField, modelBits, empty).forEach { publicMember(it) }

    return CarPlan(method, """
        sget-object v0, $empty
        invoke-static { v0, p0 }, $parse
        move-result-object v0
        check-cast v0, $carType
        sget-object v1, $zero
        invoke-static { v0, v1 }, $convert
        move-result-object v0
        sget-object v1, $metadata
        invoke-virtual { v1 }, $newBuilder
        move-result-object v1
        invoke-virtual { v1 }, $prepare
        iget-object v2, v1, $instance
        check-cast v2, $metadataType
        const/4 v3, 0x1
        iput v3, v2, $source
        iget v3, v2, $metadataBits
        or-int/lit8 v3, v3, 0x4
        iput v3, v2, $metadataBits
        invoke-virtual { v0 }, $prepare
        iget-object v2, v0, $instance
        check-cast v2, $modelType
        invoke-virtual { v1 }, $build
        move-result-object v1
        check-cast v1, $metadataType
        iput-object v1, v2, $metadataField
        iget v3, v2, $modelBits
        or-int/lit16 v3, v3, 0x80
        iput v3, v2, $modelBits
        invoke-virtual { v0 }, $build
        move-result-object v0
        check-cast v0, $modelType
        return-object v0
    """, """
        check-cast p0, $modelType
        new-instance v0, ${provider.envelopeType}
        const-string v1, "$CAR_STRING"
        new-instance v2, ${provider.watchInit.definingClass}
        const/4 v3, 0x0
        const/4 v4, 0x3
        invoke-direct { v2, v3, v4 }, ${provider.watchInit}
        invoke-direct { v0, v1, p0, v2 }, ${provider.envelopeInit}
        return-object v0
    """)
}

/** How Maps reads a leg's battery on arrival, from its own arrival figure. */
private class ArrivalPlan(
    val legCount: MethodReference, val legAt: MethodReference, val battery: FieldReference, val bits: FieldReference,
    val energy: FieldReference, val capacity: FieldReference, val deficit: FieldReference,
)

private fun BytecodePatchContext.arrivalPlan(anchors: Anchors): ArrivalPlan {
    val method = anchors.strings.getValue(ARRIVAL_STRING).only("arrival figure")
    val legs = method.parameterTypes.firstOrNull()?.toString()
    val code = method.code()
    batteryGuard(method.parameterTypes.map(CharSequence::toString) == listOf(legs, "I", "Z", INTEGER) &&
        code.take(12).map { it.opcode } == listOf(Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
            Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_GE, Opcode.IF_LTZ, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL), "arrival of one leg", method)
    val count = code[1].call()!!
    val at = code[8].call()!!
    val battery = code[10].field()!!
    val figure = code[11].call()!!
    batteryGuard(count.toString() == "$legs->${count.name}()I" && code[4].call().toString() == count.toString() &&
        at.definingClass == legs && at.parameterTypes.map(CharSequence::toString) == listOf("I") &&
        battery.definingClass == at.returnType && figure.definingClass == method.definingClass &&
        figure.parameterTypes.map(CharSequence::toString) == listOf(battery.type, "Z", INTEGER), "a leg's battery", method)

    val detail = classDefBy(figure.definingClass).methods.single { it.toString() == figure.toString() }
    val body = detail.code()
    batteryGuard(body.take(18).map { it.opcode } == listOf(Opcode.IF_EQZ, Opcode.IGET, Opcode.AND_INT_LIT8, Opcode.IF_EQZ,
        Opcode.AND_INT_LIT8, Opcode.IF_EQZ, Opcode.IGET, Opcode.IF_LEZ, Opcode.AND_INT_LIT16, Opcode.IF_EQZ, Opcode.IGET,
        Opcode.NEG_INT, Opcode.GOTO, Opcode.IGET, Opcode.NEW_INSTANCE, Opcode.IGET, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC) &&
        body[2].literal() == 4 && body[4].literal() == 16 && body[8].literal() == 512, "arrival energy and its bits", detail)
    val fields = listOf(1, 6, 10, 13).map { body[it].field()!! }
    batteryGuard(fields.all { it.definingClass == battery.type && it.type == "I" } && fields.map { it.name }.toSet().size == 4 &&
        body[15].field().toString() == fields[1].toString() && body[10].a() == body[11].b() &&
        body[11].a() == body[13].a() && body[17].invokeRegisters()!!.take(2) == listOf(body[13].a(), body[15].a()),
        "arrival energy against capacity", detail)
    listOf(count, at).forEach { publicMember(it) }
    (fields + battery).forEach { publicMember(it) }
    return ArrivalPlan(count, at, battery, bits = fields[0], energy = fields[3], capacity = fields[1], deficit = fields[2])
}

private class GuidancePlan(val update: MutableMethod, val binding: TextCall, val bound: MutableMethod, val arrival: String) {
    fun hook() {
        update.addInstructions(0, "invoke-static/range { p0 .. p1 }, $GUIDANCE->captureState($OBJECT$OBJECT)V")
        val code = bound.code()
        val at = binding.index
        val screen = code[at].invokeRegisters()!!.single()
        val text = code[at + 1].a()
        bound.addInstructions(at + 2, """
            invoke-static { v$screen, v$text }, $GUIDANCE->decorate($OBJECT$TEXT)$TEXT
            move-result-object v$text
        """.trimIndent())
        val after = bound.code()
        batteryGuard(after.size == code.size + 2 && after[at].call()?.toString() == binding.call.toString() &&
            after[at + 1].a() == text && after[at + 2].call()?.definingClass == GUIDANCE && after[at + 3].a() == text,
            "the time text passes the extension", bound)
    }
}

/** The navigation screen's state update, the arrival battery inside its state, and where its time text is read. */
private fun BytecodePatchContext.guidancePlan(anchors: Anchors, arrival: ArrivalPlan): GuidancePlan {
    val update = mutable(anchors.strings.getValue(GUIDANCE_STRING).only("navigation state update"))
    val owner = classDefBy(update.definingClass)
    val state = update.parameterTypes.firstOrNull()?.toString()
    val code = update.code()
    batteryGuard(update.returnType == "V" && !AccessFlags.STATIC.isSet(update.accessFlags) &&
        update.parameterTypes.map(CharSequence::toString) == listOf(state, state, "Z"), "navigation state update", update)
    // The new state is the first parameter; R8 copies it to a low register first.
    val current = code.take(4).filter { it.opcode == Opcode.MOVE_OBJECT_FROM16 && it.b() == update.firstParameter() }
        .only("copy of the navigation state").a()
    val navigationAt = code.indexOfFirst { it.opcode == Opcode.IGET_OBJECT && it.field()?.definingClass == state }
    batteryGuard(navigationAt in 2..12 && code[navigationAt].b() == current && code[navigationAt + 1].let {
        it.opcode == Opcode.IF_NEZ && it.a() == code[navigationAt].a() } &&
        code.subList(2, navigationAt).none { it.writes(current) }, "navigation in the state", update)
    val navigation = code[navigationAt].field()!!

    // Seconds and metres to the next stop, then the two texts that need both: the remaining time and the arrival time.
    val progress = listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT,
        Opcode.IPUT, Opcode.IGET, Opcode.CONST_4, Opcode.IF_EQ, Opcode.IF_EQ, Opcode.IF_EQZ, Opcode.IF_EQZ)
    val at = code.indices.filter { index -> index + progress.size <= code.size &&
        code[index].call()?.definingClass == navigation.type && progress.indices.all { code[index + it].opcode == progress[it] } }
        .only("navigation progress in $update")
    val guidance = code[at].call()!!
    val guidanceType = guidance.returnType
    batteryGuard(guidance.parameterTypes.isEmpty() && code[at + 2].call().let {
        it?.definingClass == guidanceType && it.returnType == "I" && it.parameterTypes.isEmpty() } &&
        code[at + 4].field()?.definingClass == owner.type && code[at + 5].field()?.definingClass == guidanceType &&
        code[at + 6].literal() == -1, "navigation progress", update)
    val time = code[at + 9].a()
    val clock = code[at + 10].a()
    val timeAt = code.withIndex().indexOfFirst { (index, it) -> index > at + 10 && it.opcode == Opcode.IPUT_OBJECT &&
        it.a() == time && it.field()?.let { field -> field.definingClass == owner.type && field.type == TEXT } == true }
    batteryGuard(timeAt > 0 && code.subList(at + 11, timeAt).none { it.writes(time) || it.writes(clock) } &&
        code[timeAt + 1].let { it.opcode == Opcode.IPUT_OBJECT && it.a() == clock && it.field()?.definingClass == owner.type },
        "remaining time and arrival time are stored together", update)
    val timeField = code[timeAt].field()!!

    val routes = classDefBy(guidanceType).fields.filter { route -> !AccessFlags.STATIC.isSet(route.accessFlags) &&
        route.type.startsWith("L") && legsOf(route.type, arrival).size == 1 }
    val route = routes.only("route with legs in $guidanceType")
    val legs = legsOf(route.type, arrival).single()
    batteryGuard(code.any { it.opcode == Opcode.IGET_OBJECT && it.field()?.toString() == route.toString() },
        "the navigation screen reads that route", update)

    val getter = owner.methods.filter { method -> method.returnType == TEXT && method.parameterTypes.isEmpty() &&
        method.implementation?.instructions?.toList()?.let { it.size == 2 && it[0].field()?.toString() == timeField.toString() &&
            it[1].opcode == Opcode.RETURN_OBJECT } == true }.only("remaining time of ${owner.type}")
    val binding = anchors.textCalls.filter { it.call.name == getter.name && it.call.definingClass in owner.interfaces }
        .only("use of the remaining time")
    val bound = mutable(binding.method)
    val text = bound.code()
    val index = binding.index
    val screen = text[index - 1]
    batteryGuard(text[index].invokeRegisters()?.size == 1 && screen.opcode == Opcode.CHECK_CAST &&
        screen.a() == text[index].invokeRegisters()!!.single() && text[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        text[index + 1].a() <= 15 && text[index + 1].a() != screen.a() && text[index + 2].labels() == 0,
        "the remaining time is read once and passed on", bound)
    val screenType = screen.type()!!
    batteryGuard(AccessFlags.INTERFACE.isSet(classDefBy(screenType).accessFlags), "navigation screen", screenType)
    listOf(guidance).forEach { publicMember(it) }
    listOf(navigation, route, legs).forEach { publicMember(it) }
    listOf(screenType, state!!).forEach { publicType(it) }

    return GuidancePlan(update, binding, bound, """
        instance-of v0, p0, $screenType
        if-nez v0, :screen
        const/4 v0, -0x1
        return v0
        :screen
        check-cast p1, $state
        if-eqz p1, :no_navigation
        iget-object v0, p1, $navigation
        if-eqz v0, :no_navigation
        invoke-virtual { v0 }, $guidance
        move-result-object v0
        if-eqz v0, :no_navigation
        iget-object v0, v0, $route
        if-eqz v0, :no_arrival
        iget-object v0, v0, $legs
        if-eqz v0, :no_arrival
        invoke-virtual { v0 }, ${arrival.legCount}
        move-result v1
        if-lez v1, :no_arrival
        const/4 v1, 0x0
        invoke-virtual { v0, v1 }, ${arrival.legAt}
        move-result-object v0
        if-eqz v0, :no_arrival
        iget-object v0, v0, ${arrival.battery}
        if-eqz v0, :no_arrival
        iget v2, v0, ${arrival.bits}
        aput v2, p2, v1
        const/4 v1, 0x1
        iget v2, v0, ${arrival.energy}
        aput v2, p2, v1
        const/4 v1, 0x2
        iget v2, v0, ${arrival.capacity}
        aput v2, p2, v1
        const/4 v1, 0x3
        iget v2, v0, ${arrival.deficit}
        aput v2, p2, v1
        const/4 v0, 0x2
        return v0
        :no_navigation
        const/4 v0, 0x0
        return v0
        :no_arrival
        const/4 v0, 0x1
        return v0
    """)
}

private fun BytecodePatchContext.legsOf(route: String, arrival: ArrivalPlan): List<FieldReference> =
    classDefByOrNull(route)?.fields?.filter {
        it.type == arrival.legCount.definingClass && !AccessFlags.STATIC.isSet(it.accessFlags) }.orEmpty()

private class TimeViewPlan(val measure: MutableMethod, val superclass: String, val width: String) {
    fun hook() {
        val self = measure.firstParameter() - 1
        val (width, height) = listOf(self + 1, self + 2)
        val size = measure.code().size
        measure.addInstructionsWithLabels(0, """
            invoke-static { v$self, v$width }, $GUIDANCE->etaWidth(Landroid/view/View;I)I
            move-result v0
            if-eqz v0, :maps
            move v$width, v0
            invoke-super { v$self, v$width, v$height }, $superclass->onMeasure(II)V
            return-void
        """.trimIndent(), ExternalLabel("maps", measure.implementation!!.instructions.first()))
        val after = measure.code()
        batteryGuard(after.size == size + 6 && after[4].opcode == Opcode.INVOKE_SUPER &&
            after[4].invokeRegisters() == listOf(self, width, height) && after[5].opcode == Opcode.RETURN_VOID,
            "only a text with the battery is measured differently", measure)
    }
}

/** The view of the navigation bar's texts: Maps gives it a width and shrinks its text to it. */
private fun BytecodePatchContext.timeViewPlan(anchors: Anchors): TimeViewPlan {
    val measure = mutable(anchors.measures.only("self-measuring time view"))
    val code = measure.code()
    val self = measure.firstParameter() - 1
    batteryGuard(measure.returnType == "V" && measure.parameterTypes.map(CharSequence::toString) == listOf("I", "I") &&
        self in 1..13 && measure.implementation!!.tryBlocks.isEmpty() &&
        code[0].call()?.toString() == "Landroid/view/View\$MeasureSpec;->getMode(I)I" &&
        code[0].invokeRegisters() == listOf(self + 1) && code[1].opcode == Opcode.MOVE_RESULT && code[1].a() == 0,
        "measuring starts with a free register", measure)
    val budgetAt = code.indices.filter { code[it].opcode == Opcode.INVOKE_INTERFACE && code[it].call()?.let { call ->
        call.returnType == "I" && call.parameterTypes.isEmpty() } == true }.only("width allowance in $measure")
    val budget = code[budgetAt].call()!!
    val field = code[budgetAt - 1].field()
    batteryGuard(code[budgetAt - 1].opcode == Opcode.IGET_OBJECT && field?.definingClass == measure.definingClass &&
        field.type == budget.definingClass && code[budgetAt - 1].b() == self &&
        code[budgetAt].invokeRegisters() == listOf(code[budgetAt - 1].a()) && code[budgetAt + 1].opcode == Opcode.MOVE_RESULT &&
        code.drop(budgetAt + 2).any { it.call()?.toString() == "Ljava/lang/Math;->min(II)I" &&
            it.invokeRegisters()!![0] == code[budgetAt + 1].a() }, "the width allowance limits the text", measure)
    publicMember(field!!)
    publicMember(budget)
    return TimeViewPlan(measure, TEXT_VIEW, """
        check-cast p0, ${measure.definingClass}
        iget-object v0, p0, $field
        if-eqz v0, :none
        invoke-interface { v0 }, $budget
        move-result v0
        return v0
        :none
        const/4 v0, 0x0
        return v0
    """)
}

/** Gives a bridge method its body; the stub Java compiled has too few registers for it. */
private fun BytecodePatchContext.writeBridge(name: String, registers: Int, body: String) {
    val methods = mutableClassDefBy(BRIDGE).methods
    val stub = methods.filter { it.name == name }.only("bridge method $name")
    methods.remove(stub)
    methods.add(ImmutableMethod(BRIDGE, name, stub.parameters, stub.returnType, stub.accessFlags, null, null,
        MutableMethodImplementation(registers)).toMutable().apply { addInstructionsWithLabels(0, body.trimIndent()) })
}

private fun BytecodePatchContext.mutable(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single { it.toString() == method.toString() }

// The bridge class calls these from outside Maps' packages, so each has to be public, and so has its class.

private fun BytecodePatchContext.publicType(type: String): ClassDef? = classDefByOrNull(type)?.also {
    batteryGuard(AccessFlags.PUBLIC.isSet(it.accessFlags), "a class the bridge uses is not public", type)
}

private fun BytecodePatchContext.publicMember(method: MethodReference) = publicMember(method.definingClass, method) { type ->
    type.methods.firstOrNull { it.name == method.name && it.returnType == method.returnType &&
        it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString) }?.accessFlags
}

private fun BytecodePatchContext.publicMember(field: FieldReference) = publicMember(field.definingClass, field) { type ->
    type.fields.firstOrNull { it.name == field.name && it.type == field.type }?.accessFlags
}

private fun BytecodePatchContext.publicMember(owner: String, member: Any, flags: (ClassDef) -> Int?) {
    publicType(owner)
    var type: String? = owner
    while (type != null) {
        val classDef = classDefByOrNull(type) ?: break
        flags(classDef)?.let {
            batteryGuard(AccessFlags.PUBLIC.isSet(it), "a member the bridge uses is not public", member)
            return
        }
        type = classDef.superclass
    }
    // Members of the platform and of its desugared library are public API.
    batteryGuard(owner.startsWith("Lj\$/"), "a member the bridge uses is missing", member)
}

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList()
    ?: throw PatchException("BYD battery: no code in $this")

/** The register of the first parameter; an instance method's receiver is just before it. */
private fun Method.firstParameter() = implementation!!.registerCount -
    parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2L else 1L }.toInt()

private fun Instruction.call() = getReference<MethodReference>()
private fun Instruction.field() = getReference<FieldReference>()
private fun Instruction.type() = getReference<TypeReference>()?.type
private fun Instruction.literal() = (this as? NarrowLiteralInstruction)?.narrowLiteral
private fun Instruction.a() = (this as OneRegisterInstruction).registerA
private fun Instruction.b() = (this as TwoRegisterInstruction).registerB
private fun Instruction.labels() = (this as BuilderInstruction).location.labels.size

private fun Instruction.writes(register: Int) = opcode.setsRegister() &&
    (a() == register || opcode.setsWideRegister() && a() + 1 == register)

/** The constant a register holds at [end] when it is set only once before, else null. */
private fun constantBefore(code: List<Instruction>, end: Int, register: Int): Int? =
    code.take(end).filter { it.writes(register) }.singleOrNull()?.takeIf { it.opcode == Opcode.CONST_4 }?.literal()
