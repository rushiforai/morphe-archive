package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.*
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

/**
 * The approach and the places to hook come from https://github.com/heval99/Heval-Morphe-Patches
 * (GPL-3.0, commit df4d1e3); rewritten for this build on 2026-12-24.
 */
internal object WeatherEdits {
    const val fetchType = "Lb/jD9qVSs1uucUE;"
    const val fetchMethod = "uxhJ6TNa6c4KQ9xhUCe17RKz1"
    const val longPressType = "Lb/SmPjtIjkHuQiteNzWBoM6mNn0;"
    const val longPressMethod = "xxo7fdHwZGQBRDlijsW7L"
    private const val OBJECT = "Ljava/lang/Object;"
    private const val STRING = "Ljava/lang/String;"
    private const val REPOSITORY = "Lb/tS1qkw0OuK2a1d28oI2UtvmN3p;"
    private const val LOCATION = "Lb/Tfw6fU8yal6UGcPFRB6t5Tzp6;"
    private const val RUNTIME = "Lio/github/wunderwungiel/patches/niagara/runtime"
    private const val NO_DATA = "Lbitpit/launcher/weather/NoWeatherDataException;"
    private const val UNREACHABLE = "Lbitpit/launcher/util/exception/ServerUnreachableException;"
    private val noDataConstructor =
        ImmutableMethodReference(NO_DATA, "<init>", listOf("I", "Ljava/lang/Exception;", STRING), "V")
    private val stepField = ImmutableFieldReference(fetchType, "dkdbTbt9U8xbSTk50qPUy1xGvyKGf", "I")
    private val locationField = ImmutableFieldReference(fetchType, "T5DN9Zm5y1", OBJECT)
    private val languageField = ImmutableFieldReference(fetchType, "cROccwP0R1xCFKGsMLuBSj27N", OBJECT)
    private val latitudeField = ImmutableFieldReference(LOCATION, "xqsc6kXFsNFyKs", "F")
    private val longitudeField = ImmutableFieldReference(LOCATION, "JFtEWnAKkwVEAaAtxUyf1j9oonJM", "F")

    /**
     * On the fetch coroutine's first step, asks Open-Meteo before Niagara checks for an account. An answer
     * takes the place of the server's body, so Niagara parses, caches and reports errors as usual. Without an
     * answer or an account, Niagara gets the error for an unreachable server: it then waits for a connection and
     * retries, instead of waiting for the next refresh.
     */
    fun useOpenMeteo(lookup: (String) -> MutableClass) {
        val body = body(lookup, fetchType, fetchMethod, listOf(OBJECT))
        val code = body.instructions.toList()
        // The fetch case starts by loading the repository into v0, with `this` in v7.
        val start = code.indexOfFirst { it.isAt(Opcode.CHECK_CAST, 0, REPOSITORY) } + 1
        // The server's body is in v1 when the current time is taken for the store call.
        val store = code.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL && it.reference().startsWith("$REPOSITORY->") &&
                it.reference().contains("(${STRING}J)")
        }
        val clock = store - 2
        // throw new NoWeatherDataException(6, null, "st missing"), with null in v5.
        val noAccount = code.indexOfFirst { it.reference() == "st missing" }
        val expected = start > 0 && clock > start && noAccount > clock && noAccount + 3 < code.size &&
            code[noAccount - 1].isAt(Opcode.NEW_INSTANCE, 0, NO_DATA) &&
            code[noAccount].isAt(Opcode.CONST_STRING, 1) &&
            code[noAccount + 1].let { it.isAt(Opcode.CONST_4, 2) && (it as NarrowLiteralInstruction).narrowLiteral == 6 } &&
            code[noAccount + 2].let { it.reference() == noDataConstructor.toString() && it.registers() == listOf(0, 2, 10, 1) } &&
            code[noAccount + 3].isAt(Opcode.THROW, 0) &&
            code[start + 1].let { it.isAt(Opcode.IGET, 2, stepField.toString()) && (it as TwoRegisterInstruction).registerB == 7 } &&
            code[clock - 1].isAt(Opcode.CHECK_CAST, 1, STRING) &&
            code[clock].reference() == "Ljava/lang/System;->currentTimeMillis()J" &&
            code[store].registers() == listOf(0, 1, 4, 5) &&
            listOf(latitudeField, longitudeField).all { field -> code.subList(start, clock).any { it.reference() == field.toString() } } &&
            code.none { it.reference().startsWith(RUNTIME) }
        if (!expected) throw failure("weather request")

        // throw new NoWeatherDataException(5, new ServerUnreachableException(3, null, null), null). It comes after
        // the other edit, so it goes first. The numbers mark the arguments to leave out.
        body.replaceInstruction(noAccount, BuilderInstruction21c(Opcode.NEW_INSTANCE, 1, ImmutableTypeReference(UNREACHABLE)))
        body.replaceInstruction(noAccount + 1, BuilderInstruction11n(Opcode.CONST_4, 2, 5))
        body.replaceInstruction(noAccount + 2, BuilderInstruction35c(Opcode.INVOKE_DIRECT, 4, 0, 2, 1, 10, 0, noDataConstructor))
        body.insert(noAccount + 1, listOf(
            BuilderInstruction11n(Opcode.CONST_4, 2, 3),
            BuilderInstruction35c(Opcode.INVOKE_DIRECT, 4, 1, 2, 10, 10, 0,
                ImmutableMethodReference(UNREACHABLE, "<init>", listOf("I", STRING, "Ljava/lang/Throwable;"), "V")),
        ))

        val original = body.newLabelForIndex(start)
        val useBody = body.newLabelForIndex(clock)
        // v12 to v15 are first written later in this case.
        body.insert(start, listOf(
            BuilderInstruction22c(Opcode.IGET, 12, 7, stepField),
            BuilderInstruction21t(Opcode.IF_NEZ, 12, original),
            BuilderInstruction22c(Opcode.IGET_OBJECT, 12, 7, locationField),
            BuilderInstruction21c(Opcode.CHECK_CAST, 12, ImmutableTypeReference(LOCATION)),
            BuilderInstruction22c(Opcode.IGET, 13, 12, latitudeField),
            BuilderInstruction22c(Opcode.IGET, 14, 12, longitudeField),
            BuilderInstruction22c(Opcode.IGET_OBJECT, 15, 7, languageField),
            BuilderInstruction21c(Opcode.CHECK_CAST, 15, ImmutableTypeReference(STRING)),
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 3, 13, 14, 15, 0, 0,
                ImmutableMethodReference("$RUNTIME/OpenMeteo;", "forecast", listOf("F", "F", STRING), STRING)),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
            BuilderInstruction21t(Opcode.IF_EQZ, 1, original),
            // Niagara's error code for a body it cannot parse.
            BuilderInstruction11n(Opcode.CONST_4, 2, 5),
            BuilderInstruction20t(Opcode.GOTO_16, useBody),
        ))
    }

    /** Lets the helper change the OpenWeather intent just before Niagara starts it. */
    fun preferBreezy(lookup: (String) -> MutableClass) {
        val body = body(lookup, longPressType, longPressMethod, listOf(OBJECT, OBJECT))
        val code = body.instructions.toList()
        val name = code.indexOfFirst { it.reference() == "uk.co.openweather.MainActivity" }
        // new Intent(MAIN).setClassName(...).addCategory(LAUNCHER) in v5, then the context into v0.
        val start = name + 8
        val expected = name > 0 && start < code.size &&
            code[name + 4].let { it.reference().startsWith("Landroid/content/Intent;->setClassName(") && it.registers() == listOf(5, 2, 3) } &&
            code[name + 7].isAt(Opcode.IGET_OBJECT, 0) && code[name + 7].reference().endsWith(":Landroid/content/Context;") &&
            code[start].let { it.opcode == Opcode.INVOKE_STATIC && it.registers() == listOf(5, 0, 1) } &&
            code.none { it.reference().startsWith(RUNTIME) }
        if (!expected) throw failure("weather long press")
        body.insert(start, listOf(
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 5, 0, 0, 0, 0, ImmutableMethodReference(
                "$RUNTIME/WeatherApp;", "preferBreezy",
                listOf("Landroid/content/Intent;", "Landroid/content/Context;"), "V",
            )),
        ))
    }

    private fun body(
        lookup: (String) -> MutableClass, type: String, name: String, parameters: List<String>,
    ): MutableMethodImplementation = lookup(type).takeIf { it.type == type }?.methods?.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == OBJECT
    }?.implementation as? MutableMethodImplementation ?: throw failure(type)

    private fun MutableMethodImplementation.insert(index: Int, added: List<BuilderInstruction>) =
        added.forEachIndexed { offset, instruction -> addInstruction(index + offset, instruction) }

    private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

    private fun Instruction.isAt(opcode: Opcode, register: Int, reference: String = reference()) =
        this.opcode == opcode && (this as OneRegisterInstruction).registerA == register && reference() == reference

    private fun Instruction.registers() = (this as FiveRegisterInstruction).let {
        listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
    }

    private fun failure(part: String) = PatchException("Unexpected Niagara $part; the input is not the analyzed original.")
}
