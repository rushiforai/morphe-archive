package app.names.patches.meteofrance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HUMIDITY = "Lapp/morphe/extension/meteofrance/Humidity;"
private const val FORECAST_UI = "Lfr/meteo/features/forecast/"
private const val MODEL = "${FORECAST_UI}models/UiForecastModel;"
private const val STACK = "${FORECAST_UI}components/info/ForecastInfoStackKt;"
private const val FN = "Lkotlin/jvm/functions/Function1;"

private fun MutableMethod.callIndex(owner: String, name: String): Int =
    implementation!!.instructions.withIndex().single { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == owner && ref.name == name
    }.index

private fun MutableMethod.beforeReturn(code: (Int) -> String) {
    val (index, ret) = implementation!!.instructions.withIndex().single { it.value.opcode == Opcode.RETURN_OBJECT }
    val result = (ret as OneRegisterInstruction).registerA
    check(result < 16)
    addInstructions(index, code(result))
}

@Suppress("unused")
val humidityPatch = patch(
    name = "Show relative humidity",
    description = "Uses Open-Meteo’s Météo-France models for current and hourly humidity. Sends rounded forecast coordinates to Open-Meteo. For personal, non-commercial use.",
    default = false,
) {
    compatibleWith(meteoFranceCompatibility)
    extendWith("extensions/humidity.mpe")
    execute {
        // Follow each individual weather model through the app. No global last city.
        for (type in listOf("Observation", "Forecast")) {
            val model = "Lfr/meteo/business/${type.lowercase()}/$type"
            Fingerprint(
                definingClass = "${model}Mapper;", name = "map", returnType = "$model;", parameters = listOf("[B"),
            ).match().method.beforeReturn { result ->
                val method = if (type == "Observation") "observation" else "forecast"
                "invoke-static {v$result}, $HUMIDITY->$method(Ljava/lang/Object;)V"
            }
        }

        val apiMoment = "Lfr/meteo/api/common/models/Day\$Moment;"
        val moment = "Lfr/meteo/usecase/common/models/Day\$Moment;"
        val utils = "Lfr/meteo/api/common/utils/forecast/ForecastUtils;"
        for (input in listOf("Lfr/meteo/business/forecast/Forecast\$Moment;", "Lfr/meteo/business/observation/Observation;")) {
            val method = Fingerprint(definingClass = utils, name = "createMoment", returnType = apiMoment,
                custom = { m, _ -> m.parameterTypes.firstOrNull() == input }).match().method
            method.propagate("p1")
        }
        Fingerprint(
            definingClass = "Lfr/meteo/usecase/common/format/DayMapperKt;", name = "toFormatted",
            parameters = listOf(apiMoment), returnType = moment,
        ).match().method.propagate("p0")
        Fingerprint(definingClass = "${FORECAST_UI}models/UiForecastModelKt;", name = "toUi", returnType = MODEL)
            .match().method.propagate("p0")
        Fingerprint(definingClass = MODEL, name = "copy", returnType = MODEL).match().method.propagate("p0")

        // The list and the captured model are both live at the creation of the temperature lambda.
        for (now in listOf(true, false)) {
            val method = Fingerprint(
                definingClass = "${FORECAST_UI}components/detail/ForecastDetailKt;",
                name = if (now) "NowDetail" else "MomentDetail", returnType = "V",
            ).match().method
            val end = method.callIndex("Lkotlin/collections/CollectionsKt;", if (now) "listOf" else "listOfNotNull") + 1
            val result = method.implementation!!.instructions[end]
            check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
            val reg = (result as OneRegisterInstruction).registerA
            val capture = method.implementation!!.instructions[end + 2]
            check(capture.opcode == Opcode.INVOKE_DIRECT)
            val ctor = (capture as ReferenceInstruction).reference as MethodReference
            check(ctor.name == "<init>" && ctor.parameterTypes.first() == MODEL)
            val source = (capture as FiveRegisterInstruction).registerD
            val bind = if (now) "bindCurrent" else "bindForecast"
            method.addInstructions(end + 1, """
                invoke-static {v$source, v$reg}, $HUMIDITY->$bind(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object v$reg
            """.trimIndent())
        }

        // Compose AndroidView in the existing column using the 8.8.0 runtime.
        val stack = Fingerprint(definingClass = STACK, name = "ForecastInfoStack-ZUYZQmM").match()
        val bridge = MutableMethod(ImmutableMethod(
            STACK, "lithiumHumidity",
            listOf("Ljava/util/List;", "Lnl0;", "Z").map { ImmutableMethodParameter(it, emptySet(), null) },
            "V", AccessFlags.PRIVATE.value or AccessFlags.STATIC.value, emptySet(), emptySet(),
            MutableMethodImplementation(9),
        ))
        bridge.addInstructions(0, """
            invoke-static {p0, p2}, $HUMIDITY->update(Ljava/util/List;Z)$FN
            move-result-object v2
            if-eqz v2, :done
            invoke-static {}, $HUMIDITY->factory()$FN
            move-result-object v0
            sget-object v1, Lyq3;->a:Lyq3;
            move-object v3, p1
            const/4 v4, 0x0
            const/4 v5, 0x0
            invoke-static/range {v0 .. v5}, Lht5;->a(${FN}Lbr3;${FN}Lnl0;II)V
            :done
            return-void
        """.trimIndent())
        stack.classDef.methods.add(bridge)
        val row = stack.method.callIndex(STACK, "ForecastInfoRow-3I3CZnE")
        val endGroup = row + 3
        val call = stack.method.implementation!!.instructions[endGroup]
        val closeGroup = (call as ReferenceInstruction).reference as MethodReference
        check(closeGroup.definingClass == "Le02;" && closeGroup.name == "q")
        check(call is FiveRegisterInstruction && call.registerC == 4 && call.registerD == 0)
        // v4 is the composer and v0 is false at the loop exit. Render hourly
        // humidity after wind/rain. Insert the later hook first to keep indices stable.
        stack.method.addInstructions(endGroup, """
            move-object/from16 v1, p0
            invoke-static {v1, v4, v0}, $STACK->lithiumHumidity(Ljava/util/List;Lnl0;Z)V
        """.trimIndent())
        // The current card stacks the same rows directly under the temperature.
        val beforeRows = stack.method.callIndex("Ljava/lang/Iterable;", "iterator") - 2
        check(stack.method.implementation!!.instructions[beforeRows].opcode == Opcode.MOVE_OBJECT_FROM16)
        stack.method.addInstructions(beforeRows, """
            move-object/from16 v1, p0
            const/4 v0, 0x1
            invoke-static {v1, v4, v0}, $STACK->lithiumHumidity(Ljava/util/List;Lnl0;Z)V
        """.trimIndent())

        // The fixed-height card clips the attribution with four native rows.
        // Reduce the 2 dp gap between padded rows only on crowded forecasts.
        val arrangement = stack.method.callIndex("Ldt;", "<init>")
        check(stack.method.implementation!!.instructions[arrangement - 1].opcode == Opcode.CONST_4)
        // The spacing now varies between hours. Clear the Compose static flag.
        check(stack.method.implementation!!.instructions[arrangement + 1].opcode == Opcode.CONST_16)
        stack.method.addInstructions(arrangement + 2, "const/16 v3, 0x30")
        stack.method.addInstructions(arrangement - 1, """
            move-object/from16 v6, p0
            invoke-static {v6, v3}, $HUMIDITY->rowGap(Ljava/util/List;F)F
            move-result v3
        """.trimIndent())

        // Share the measured label column and the two native row spacings.
        val width = stack.method.callIndex(STACK, "rememberLabelWidth-ziNgDLE")
        check(stack.method.implementation!!.instructions[width + 1].opcode == Opcode.MOVE_RESULT)
        stack.method.addInstructions(width + 2, """
            move/from16 v5, v18
            invoke-static {v6, v1, v5, v3}, $HUMIDITY->columns(Ljava/util/List;FFF)F
            move-result v1
        """.trimIndent())
    }
}

private fun MutableMethod.propagate(source: String) = beforeReturn { result ->
    // A scratch register is safe immediately before the single object return.
    val tmp = if (result == 0) 1 else 0
    """
        move-object/from16 v$tmp, $source
        invoke-static {v$tmp, v$result}, $HUMIDITY->transfer(Ljava/lang/Object;Ljava/lang/Object;)V
    """.trimIndent()
}
