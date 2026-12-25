package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.*
import io.github.wunderwungiel.patches.util.AppArchive
import java.io.ByteArrayInputStream
import kotlin.test.*
import org.junit.jupiter.api.Assumptions.assumeTrue

class WeatherEditsTest {
    private val any = "Ljava/lang/Object;"
    private val string = "Ljava/lang/String;"
    private val intent = "Landroid/content/Intent;"
    private val repository = "Lb/tS1qkw0OuK2a1d28oI2UtvmN3p;"
    private val location = "Lb/Tfw6fU8yal6UGcPFRB6t5Tzp6;"
    private val noData = "Lbitpit/launcher/weather/NoWeatherDataException;"
    private val unreachable = "Lbitpit/launcher/util/exception/ServerUnreachableException;"
    private val runtime = "Lio/github/wunderwungiel/patches/niagara/runtime"

    private fun field(owner: String, name: String, type: String) = ImmutableFieldReference(owner, name, type)
    private fun call(owner: String, name: String, parameters: List<String>, returns: String) =
        ImmutableMethodReference(owner, name, parameters, returns)

    /** The parts of the fetch case that the edit relies on. */
    private fun fetchCode(): List<ImmutableInstruction> = listOf(
        ImmutableInstruction21c(Opcode.CHECK_CAST, 0, ImmutableTypeReference(repository)),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 1, field("Lb/State;", "a", any)),
        ImmutableInstruction22c(Opcode.IGET, 2, 7, field(WeatherEdits.fetchType, "dkdbTbt9U8xbSTk50qPUy1xGvyKGf", "I")),
        ImmutableInstruction22c(Opcode.IGET, 12, 3, field(location, "xqsc6kXFsNFyKs", "F")),
        ImmutableInstruction22c(Opcode.IGET, 13, 3, field(location, "JFtEWnAKkwVEAaAtxUyf1j9oonJM", "F")),
        ImmutableInstruction21c(Opcode.CHECK_CAST, 1, ImmutableTypeReference(string)),
        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, call("Ljava/lang/System;", "currentTimeMillis", emptyList(), "J")),
        ImmutableInstruction11x(Opcode.MOVE_RESULT_WIDE, 4),
        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 4, 0, 1, 4, 5, 0, call(repository, "store", listOf(string, "J"), "Lb/Result;")),
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(noData)),
        ImmutableInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("st missing")),
        ImmutableInstruction11n(Opcode.CONST_4, 2, 6),
        ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 4, 0, 2, 10, 1, 0,
            call(noData, "<init>", listOf("I", "Ljava/lang/Exception;", string), "V")),
        ImmutableInstruction11x(Opcode.THROW, 0),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
    )

    private fun longPressCode(): List<ImmutableInstruction> = listOf(
        ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("uk.co.openweather")),
        ImmutableInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("uk.co.openweather.MainActivity")),
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 5, ImmutableTypeReference(intent)),
        ImmutableInstruction21c(Opcode.CONST_STRING, 6, ImmutableStringReference("android.intent.action.MAIN")),
        ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 2, 5, 6, 0, 0, 0, call(intent, "<init>", listOf(string), "V")),
        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 3, 5, 2, 3, 0, 0, call(intent, "setClassName", listOf(string, string), intent)),
        ImmutableInstruction21c(Opcode.CONST_STRING, 2, ImmutableStringReference("android.intent.category.LAUNCHER")),
        ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 5, 2, 0, 0, 0, call(intent, "addCategory", listOf(string), intent)),
        ImmutableInstruction22c(Opcode.IGET_OBJECT, 0, 0, field("Lb/Starter;", "a", "Landroid/content/Context;")),
        ImmutableInstruction35c(Opcode.INVOKE_STATIC, 3, 5, 0, 1, 0, 0,
            call("Lb/Launch;", "start", listOf(intent, "Landroid/content/Context;", "Landroid/view/View;"), "V")),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
    )

    private fun type(type: String, method: String, parameters: Int, code: List<ImmutableInstruction>) = MutableClass(ImmutableClassDef(
        type, 1, any, emptyList(), null, emptySet(), emptyList(), listOf(ImmutableMethod(
            type, method, List(parameters) { ImmutableMethodParameter(any, emptySet(), null) }, any, 1, emptySet(), emptySet(),
            ImmutableMethodImplementation(25, code, emptyList(), emptyList()),
        )),
    ))

    private fun fetch(code: List<ImmutableInstruction> = fetchCode()) =
        type(WeatherEdits.fetchType, WeatherEdits.fetchMethod, 1, code)

    private fun longPress(code: List<ImmutableInstruction> = longPressCode()) =
        type(WeatherEdits.longPressType, WeatherEdits.longPressMethod, 2, code)

    private fun body(type: MutableClass, method: String) =
        type.methods.single { it.name == method }.implementation as MutableMethodImplementation

    private fun Instruction.text() = "$opcode ${(this as? ReferenceInstruction)?.reference}"

    /** Without the padding that aligns switch tables. */
    private fun List<Instruction>.texts() = filter { it.opcode != Opcode.NOP }.map { it.text() }

    private fun assertOpenMeteo(type: MutableClass, before: List<Instruction>) {
        val code = body(type, WeatherEdits.fetchMethod).instructions
        val start = code.indexOfFirst { it.text().contains(stepReference) }
        val added = code.subList(start, start + 13)
        val rest = code.take(start) + code.drop(start + 13)
        val error = before.indexOfFirst { it.text() == "CONST_STRING st missing" }
        // The five instructions of the replaced error stay in place, with two added.
        assertEquals(before.take(error).texts(), rest.take(error).texts())
        assertEquals(before.drop(error + 3).texts(), rest.drop(error + 5).texts())
        val replaced = rest.subList(error, error + 5)
        assertEquals("NEW_INSTANCE $unreachable", replaced[0].text())
        assertEquals("INVOKE_DIRECT $unreachable-><init>(I${string}Ljava/lang/Throwable;)V", replaced[2].text())
        assertEquals(before[error + 2].text(), replaced[4].text())
        assertEquals(listOf(3, 5), listOf(1, 3).map { (replaced[it] as NarrowLiteralInstruction).narrowLiteral })
        assertEquals(listOf(listOf(1, 2, 10, 10), listOf(0, 2, 1, 10)), listOf(2, 4).map { index ->
            (replaced[index] as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD, it.registerE, it.registerF) }
        })
        assertEquals("INVOKE_STATIC $runtime/OpenMeteo;->forecast(FF$string)$string", added[8].text())
        val original = code[start + 13]
        assertEquals(Opcode.SGET_OBJECT, original.opcode)
        for (branch in listOf(1, 10)) assertSame(original, (added[branch] as BuilderOffsetInstruction).target.location.instruction)
        assertTrue((added[12] as BuilderOffsetInstruction).target.location.instruction!!.text().contains("currentTimeMillis"))
    }

    private val stepReference = "->dkdbTbt9U8xbSTk50qPUy1xGvyKGf:I"

    private fun assertBreezy(type: MutableClass, before: List<Instruction>) {
        val code = body(type, WeatherEdits.longPressMethod).instructions
        val index = code.indexOfFirst {
            it.text() == "INVOKE_STATIC $runtime/WeatherApp;->preferBreezy(${intent}Landroid/content/Context;)V"
        }
        assertEquals(before.texts(), code.filterIndexed { i, _ -> i != index }.texts())
        assertTrue(code[index - 1].text().endsWith(":Landroid/content/Context;"))
        assertTrue(code[index + 1].text().contains("($intent" + "Landroid/content/Context;Landroid/view/View;)V"))
    }

    @Test
    fun `asks Open-Meteo first and reports a missing account as an unreachable server`() {
        val type = fetch()
        val before = body(type, WeatherEdits.fetchMethod).instructions.toList()
        WeatherEdits.useOpenMeteo { type }
        assertOpenMeteo(type, before)
    }

    @Test
    fun `adjusts the OpenWeather intent just before it starts`() {
        val type = longPress()
        val before = body(type, WeatherEdits.longPressMethod).instructions.toList()
        WeatherEdits.preferBreezy { type }
        assertBreezy(type, before)
    }

    @Test
    fun `rejects unexpected and already patched code without changes`() {
        fun <T> without(list: List<T>) = list.indices.map { list.filterIndexed { i, _ -> i != it } }
        // The trailing return is not checked.
        val cases = without(fetchCode()).dropLast(1).map { fetch(it) to WeatherEdits::useOpenMeteo } +
            listOf(1, 3, 5, 7, 8, 9).map { longPressCode().filterIndexed { i, _ -> i != it } }
                .map { longPress(it) to WeatherEdits::preferBreezy } +
            listOf(
                fetch().also { WeatherEdits.useOpenMeteo { _ -> it } } to WeatherEdits::useOpenMeteo,
                longPress().also { WeatherEdits.preferBreezy { _ -> it } } to WeatherEdits::preferBreezy,
                longPress() to WeatherEdits::useOpenMeteo,
            )
        for ((index, case) in cases.withIndex()) {
            val (type, edit) = case
            val before = type.methods.single().implementation!!.instructions.map { it.text() }
            assertFailsWith<PatchException>("case $index") { edit { _: String -> type } }
            assertEquals(before, type.methods.single().implementation!!.instructions.map { it.text() })
        }
    }

    @Test
    fun `both patches are selected by default and restricted to the analyzed build`() {
        for ((patch, name) in listOf(openMeteoPatch to "Open-Meteo weather", openBreezyWeatherPatch to "Open Breezy Weather")) {
            assertEquals(name, patch.name)
            assertTrue(patch.default)
            assertEquals(NiagaraBuild.compatibility, patch.compatibility!!.single())
        }
    }

    @Test
    fun `integration - weather edits against the original`() {
        val path = System.getProperty("niagara.test.archive")
        assumeTrue(!path.isNullOrBlank(), "Set NIAGARA_TEST_ARCHIVE to the original APK")
        val dex = AppArchive(path!!).use { it.read("classes.dex") }
        val classes = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), ByteArrayInputStream(dex)).classes
        val fetch = MutableClass(classes.single { it.type == WeatherEdits.fetchType })
        val fetchBefore = body(fetch, WeatherEdits.fetchMethod).instructions.toList()
        WeatherEdits.useOpenMeteo { fetch }
        // The step field is also read elsewhere; the first use is the added one.
        assertOpenMeteo(fetch, fetchBefore)
        val press = MutableClass(classes.single { it.type == WeatherEdits.longPressType })
        val pressBefore = body(press, WeatherEdits.longPressMethod).instructions.toList()
        WeatherEdits.preferBreezy { press }
        assertBreezy(press, pressBefore)
    }
}
