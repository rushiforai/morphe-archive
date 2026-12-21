import app.template.patches.shared.liveRegistersAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val WEATHER_PKG = "bitpit.launcher"
private const val WEATHER_EXTENSION = "Lapp/template/extension/niagara/OpenMeteoWeather;"

/**
 * Focused test of Niagara's opt-in weather patches on 1.16.41:
 * - "Custom weather provider": the weather fetch case starts with a first-run (label 0) block that asks the
 *   extension for Open-Meteo's forecast at the location's lat/long floats, which runs the stock success path by
 *   name inside a try (store(String, now) on the stock repository, the "weather2" cache write) and returns the
 *   parsed result; on null both branches land on the stock case start. The scratch registers are dead in
 *   stock there, and every stock instruction is unchanged.
 * - "Open Breezy Weather": the long press opens org.breezyweather's main activity with the same intent.
 */
class NiagaraWeatherSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    private fun Instruction.method(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
    private fun Instruction.field(): FieldReference = (this as ReferenceInstruction).reference as FieldReference
    private fun Instruction.type(): String = ((this as ReferenceInstruction).reference as TypeReference).type
    private fun Method.strings(): List<String> = instructions().mapNotNull { it.string() }

    /** Instruction index a branch at [index] jumps to. */
    private fun targetOf(insns: List<Instruction>, index: Int): Int {
        val offsets = insns.runningFold(0) { acc, insn -> acc + insn.codeUnits }
        val target = offsets[index] + (insns[index] as OffsetInstruction).codeOffset
        return offsets.indexOf(target)
    }

    @Test
    fun `Weather comes from the extension first and the long press opens Breezy Weather`() {
        val root = repoRoot()
        val apk = File(root, "apks/niagara/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = WEATHER_PKG,
            version = "1.16.41",
            patchNames = setOf("Custom weather provider", "Open Breezy Weather"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val byType = classes.associateBy { it.type }

        // 0. The extension is merged with its public static forecast(FF)String.
        val extension = byType[WEATHER_EXTENSION] ?: error("$WEATHER_EXTENSION not merged")
        val forecast = extension.methods.single { it.name == "forecast" }
        assertEquals(listOf("F", "F"), forecast.parameterTypes.map(CharSequence::toString))
        assertEquals("Ljava/lang/String;", forecast.returnType)
        assertTrue(AccessFlags.STATIC.isSet(forecast.accessFlags) && AccessFlags.PUBLIC.isSet(forecast.accessFlags), "forecast is public static")

        // 1. The fetch, found the way the patch finds it, and its stock anchors.
        val fetch = classes.flatMap { it.methods }.single { m ->
            m.returnType == "Ljava/lang/Object;" && m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") &&
                m.strings().containsAll(listOf("weather2", "lat", "long", "lang"))
        }
        val stockFetch = StockMethods.find(fetch) ?: error("stock fetch not found")
        val stock = stockFetch.instructions()
        val patched = fetch.instructions()
        val dispatch = stock.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
        val repositoryCast = dispatch + 2
        assertEquals(Opcode.CHECK_CAST, stock[repositoryCast].opcode, "stock repository cast")
        val repositoryRegister = (stock[repositoryCast] as OneRegisterInstruction).registerA
        val insertAt = repositoryCast + 1
        val labelField = stock[insertAt + 1].field()
        assertEquals(Opcode.IGET, stock[insertAt + 1].opcode, "stock label read")
        assertEquals(Opcode.IF_EQZ, stock[insertAt + 2].opcode, "stock first-run branch")
        val lat = stock.indexOfFirst { it.string() == "lat" }
        val long = stock.indexOfFirst { it.string() == "long" }
        val latitude = stock[lat - 3].field()
        val longitude = stock[long - 3].field()
        val locationRegister = (stock[lat - 3] as TwoRegisterInstruction).registerB
        val locationCast = (lat - 4 downTo 0).first { (stock[it] as? OneRegisterInstruction)?.registerA == locationRegister }
        val locationField = stock[locationCast - 1].field()
        val storeIndex = (long until stock.size).first { stock[it].method()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J") }
        val store = stock[storeIndex].method()!!
        val persist = stock[storeIndex + 2].method()!!
        assertEquals(store.definingClass, stock[repositoryCast].type(), "store is on the repository")
        assertEquals(listOf("Ljava/lang/String;"), persist.parameterTypes.map(CharSequence::toString), "persist takes the body")

        // 2. Exactly the 13-instruction block at the case start; everything else is stock (opcodes and registers).
        val n = 13
        val block = patched.subList(insertAt, insertAt + n)
        // Payload alignment nops may come or go with the inserted code units (25 here): compare without them.
        fun List<Instruction>.real() = filter { it.opcode != Opcode.NOP }
        assertEquals(stock.real().size + n, patched.real().size, "$n instructions inserted")
        assertEquals(
            listOf(
                Opcode.MOVE_OBJECT_FROM16, Opcode.IGET, Opcode.IF_NEZ, Opcode.IGET_OBJECT, Opcode.CHECK_CAST, Opcode.IGET, Opcode.IGET,
                Opcode.CONST_STRING, Opcode.CONST_STRING, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT,
            ),
            block.map { it.opcode },
            "inserted block",
        )
        for (i in 0 until insertAt) assertEquals(stock[i].opcode, patched[i].opcode, "instruction $i")
        val stockTail = stock.drop(insertAt).real()
        val patchedTail = patched.drop(insertAt + n).real()
        for (i in stockTail.indices) assertEquals(stockTail[i].opcode, patchedTail[i].opcode, "instruction ${insertAt + i} (+$n)")
        assertEquals(repositoryRegister, (patched[repositoryCast] as OneRegisterInstruction).registerA, "repository cast register is stock")

        // Registers: vA = this -> location -> store name -> result, vB/vC = label, lat, lon, vD = cache write name.
        val vA = (block[0] as TwoRegisterInstruction).registerA
        val vB = (block[1] as TwoRegisterInstruction).registerA
        val vC = (block[6] as TwoRegisterInstruction).registerA
        val vD = (block[8] as OneRegisterInstruction).registerA
        assertEquals(fetch.implementation!!.registerCount - 2, (block[0] as TwoRegisterInstruction).registerB, "vA = p0")
        assertEquals(listOf(vA + 1, vA + 2, vA + 3), listOf(vB, vC, vD), "four consecutive scratch registers")
        assertTrue(vD <= 15, "scratch registers fit 4-bit operands")
        val live = stockFetch.liveRegistersAt(insertAt)
        assertTrue(listOf(vA, vB, vC, vD).none { it in live || it == repositoryRegister }, "scratch v$vA..v$vD dead in stock at the case start (live $live)")

        // First run only: label field of this, if-nez to the stock case start.
        assertEquals(labelField, block[1].field(), "label field")
        assertEquals(vA, (block[1] as TwoRegisterInstruction).registerB, "label read from this")
        assertEquals(insertAt + n, targetOf(patched, insertAt + 2), "if-nez lands on the stock case start")
        // Location and coordinates: the stock fields.
        assertEquals(locationField, block[3].field(), "location field")
        assertEquals(latitude.definingClass, block[4].type(), "location cast")
        assertEquals(latitude, block[5].field(), "latitude field")
        assertEquals(longitude, block[6].field(), "longitude field")
        assertEquals(vB, (block[5] as TwoRegisterInstruction).registerA, "latitude in vB")
        // The stock store and cache write, by name, for the extension to call inside its try.
        assertEquals(store.name, block[7].string(), "store method name")
        assertEquals(vA, (block[7] as OneRegisterInstruction).registerA, "store name in vA")
        assertEquals(persist.name, block[8].string(), "cache write method name")
        val storedCall = block[9] as FiveRegisterInstruction
        assertEquals(
            "$WEATHER_EXTENSION->forecastStored(Ljava/lang/Object;FFLjava/lang/String;Ljava/lang/String;)Ljava/lang/Object;",
            block[9].method().toString(), "extension call",
        )
        assertEquals(listOf(repositoryRegister, vB, vC, vA, vD), listOf(storedCall.registerC, storedCall.registerD, storedCall.registerE, storedCall.registerF, storedCall.registerG),
            "forecastStored(repository, lat, lon, store, persist)")
        assertEquals(vA, (block[10] as OneRegisterInstruction).registerA, "result in vA")
        assertEquals(vA, (block[11] as OneRegisterInstruction).registerA, "null check on the result")
        assertEquals(insertAt + n, targetOf(patched, insertAt + 11), "if-eqz lands on the stock case start")
        assertEquals(vA, (block[12] as OneRegisterInstruction).registerA, "returns the parsed result")
        // The extension calls them by name on the repository's class (or a superclass): names and shapes must exist.
        val repositoryClass = byType.getValue(store.definingClass)
        assertTrue(repositoryClass.methods.any { it.name == store.name && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J") }, "store found by name")
        assertTrue(repositoryClass.methods.any { it.name == persist.name && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "V" }, "cache write found by name")
        val stored = extension.methods.single { it.name == "forecastStored" }
        assertTrue(AccessFlags.STATIC.isSet(stored.accessFlags) && AccessFlags.PUBLIC.isSet(stored.accessFlags), "forecastStored is public static")

        // 3. Open Breezy Weather: the launch passes org.breezyweather and its main activity to setClassName,
        // and nothing else changes.
        val launch = classes.flatMap { it.methods }.single { m -> m.strings().contains("org.breezyweather.ui.main.MainActivity") }
        val stockLaunch = StockMethods.find(launch)!!.instructions()
        val launchInsns = launch.instructions()
        assertEquals(stockLaunch.map { it.opcode }, launchInsns.map { it.opcode }, "launch opcodes stock")
        assertTrue(launch.strings().none { it.startsWith("uk.co.openweather") }, "no OpenWeather strings left")
        val setClassName = launchInsns.indexOfFirst { it.method()?.name == "setClassName" }
        val call = launchInsns[setClassName] as FiveRegisterInstruction
        val pkg = launchInsns.indexOfFirst { it.string() == "org.breezyweather" }
        val activity = launchInsns.indexOfFirst { it.string() == "org.breezyweather.ui.main.MainActivity" }
        assertEquals(stockLaunch.indexOfFirst { it.string() == "uk.co.openweather" }, pkg, "package string in place")
        assertEquals(stockLaunch.indexOfFirst { it.string() == "uk.co.openweather.MainActivity" }, activity, "activity string in place")
        assertEquals((launchInsns[pkg] as OneRegisterInstruction).registerA, call.registerD, "setClassName package")
        assertEquals((launchInsns[activity] as OneRegisterInstruction).registerA, call.registerE, "setClassName activity")
        assertEquals((stockLaunch[pkg] as OneRegisterInstruction).registerA, call.registerD, "package register is stock")
    }
}
