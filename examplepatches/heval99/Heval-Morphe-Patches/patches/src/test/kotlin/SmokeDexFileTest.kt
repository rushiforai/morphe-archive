import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.debug.LineNumber
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.PayloadInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.ZipFile

/** The kept dex file (SmokeDexFile) answers like dexlib2's own, and the aligned copy holds what the plain one holds. */
class SmokeDexFileTest {

    @TempDir
    lateinit var dir: File

    // The smallest held APK with several dex files, unless -Dsmoke.compare names others (comma separated slugs).
    private fun apks(): List<File> {
        val store = File(repoRoot(), "apks")
        val named = System.getProperty("smoke.compare")?.split(',')?.map { File(store, "$it/base.apk") }
        return named ?: store.listFiles().orEmpty().map { File(it, "base.apk") }.filter { it.isFile }.sortedBy { it.length() }
            .firstOrNull { apk -> ZipFile(apk).use { it.getEntry("classes2.dex") != null } }.let(::listOfNotNull)
    }

    /** Entries with bit 3 of the flags set, in the file's directory of entries. */
    private fun descriptors(apk: File): Int {
        val bytes = ByteBuffer.wrap(apk.readBytes()).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        val end = (bytes.limit() - 22 downTo 0).first { bytes.getInt(it) == 0x06054b50 }
        var at = bytes.getInt(end + 16)
        return (0 until (bytes.getShort(end + 10).toInt() and 0xffff)).count {
            check(bytes.getInt(at) == 0x02014b50)
            val flags = bytes.getShort(at + 8).toInt()
            at += 46 + listOf(28, 30, 32).sumOf { o -> bytes.getShort(at + o).toInt() and 0xffff }
            flags and 8 != 0
        }
    }

    private fun dexes(apk: File) = ZipFile(apk).use { zip ->
        zip.entries().asSequence().filter { Regex("""classes\d*\.dex""").matches(it.name) }
            .map { it.name to zip.getInputStream(it).use { s -> s.readBytes() } }.toList()
    }

    @Test
    fun `every class reads the same as from dexlib2, the first time and the second`() {
        val held = apks()
        assumeTrue(held.isNotEmpty(), "skipping: no APK held")
        for (apk in held) for ((name, bytes) in dexes(apk)) {
            val plain = DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)).classes.toList()
            val kept = SmokeDexFile(bytes).classes.toList()
            assertEquals(plain.size, kept.size, "$apk $name")
            val wrong = plain.indices.toList().parallelStream().filter { i ->
                val expected = describe(plain[i])
                expected != describe(kept[i]) || expected != describe(kept[i])
            }.map { plain[it].type }.toList()
            assertEquals(emptyList<String>(), wrong, "$apk $name")
            println("${apk.parentFile.name} $name: ${plain.size} classes equal")
        }
    }

    @Test
    fun `an aligned copy has the same entries, and changes nothing for the classes`() {
        val held = apks()
        assumeTrue(held.isNotEmpty(), "skipping: no APK held")
        for (apk in held) {
            val copy = File(dir, "copy.apk")
            copyAligned(apk, copy)
            // Compared by content, not by the checksums the copy could have taken over.
            ZipFile(apk).use { a ->
                ZipFile(copy).use { b ->
                    val names = a.entries().asSequence().map { it.name }.toList()
                    assertEquals(names.sorted(), b.entries().asSequence().map { it.name }.toList().sorted())
                    for (n in names) assertTrue(a.getInputStream(a.getEntry(n)).readBytes().contentEquals(b.getInputStream(b.getEntry(n)).readBytes()), "$apk $n")
                }
            }
            assertEquals(0, descriptors(copy), "$apk: entries with a data descriptor in the copy")
            println("${apk.parentFile.name}: ${descriptors(apk)} data descriptors dropped, ${zipContents(apk).size} entries equal, whole file ${if (Files.mismatch(apk.toPath(), copy.toPath()) < 0) "equal" else "differs in layout"}")
        }
    }

    @Test
    fun `an entry with a zip64 field and a data descriptor gets a plain copy, soon`() {
        // Three deflated texts, written by Python's zipfile to a stream with force_zip64. A short stored one does not do it:
        // ARSCLib drops its descriptor when it reads the file.
        val zip = "UEsDBC0ACAAIAAAAIQAAAAAA//////////8MABQAYXNzZXRzL2EudHh0AQAQAAAAAAAAAAAAAAAAAAAAAABLTBypAABQSwcIgttngAYAAAAAAAAA+gAAAAAAAABQSwMELQAIAAgAAAAhAAAAAAD//////////wwAFABhc3NldHMvYi50eHQBABAAAAAAAAAAAAAAAAAAAAAAAO3BgQAAAADDINf5QxzhAlUBAAAAAAAAAAAAAAAAAEDXAFBLBwhi1K+iIQAAAAAAAACYOgAAAAAAAFBLAwQtAAgACAAAACEAAAAAAP//////////DAAUAGFzc2V0cy9jLnR4dAEAEAAAAAAAAAAAAAAAAAAAAAAAAwBQSwcIAAAAAAIAAAAAAAAAAAAAAAAAAABQSwECLQAtAAgACAAAACEAgttngAYAAAD6AAAADAAAAAAAAAAAAAAAgAEAAAAAYXNzZXRzL2EudHh0UEsBAi0ALQAIAAgAAAAhAGLUr6IhAAAAmDoAAAwAAAAAAAAAAAAAAIABXAAAAGFzc2V0cy9iLnR4dFBLAQItAC0ACAAIAAAAIQAAAAAAAgAAAAAAAAAMAAAAAAAAAAAAAACAAdMAAABhc3NldHMvYy50eHRQSwUGAAAAAAMAAwCuAAAAKwEAAAAA"
        val bytes = java.util.Base64.getDecoder().decode(zip)
        // The library looks at the sizes and the length of the field, not at its id: 1, and one that means nothing.
        for (id in listOf(1, 0x77)) {
            val apk = File(dir, "zip64-$id.apk").apply {
                writeBytes(bytes.copyOf().also { b ->
                    for (i in 0..b.size - 4) if (b[i] == 1.toByte() && b[i + 1] == 0.toByte() && b[i + 2] == 16.toByte() && b[i + 3] == 0.toByte()) b[i] = id.toByte()
                })
            }
            val copy = File(dir, "zip64-$id-copy.apk")
            assertTimeoutPreemptively(java.time.Duration.ofSeconds(20)) { copyAligned(apk, copy) }
            assertTrue(apk.readBytes().contentEquals(copy.readBytes()), "id $id")
        }
    }

    @Test
    fun `the methods with a string are those a walk over the app finds`() {
        val held = apks()
        assumeTrue(held.isNotEmpty(), "skipping: no APK held")
        for (apk in held) {
            val classes = patchedApkClasses(apk)
            fun walk(string: String) = classes.flatMap { cls ->
                cls.methods.filter { m -> m.instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == string } }.map { cls to it }
            }
            val strings = classes.asSequence().flatMap { it.methods }.flatMap { it.instructions() }
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.distinct().toList()
            // Thirty spread over the app, the empty string and one no app holds.
            for (string in strings.filterIndexed { i, _ -> i % (strings.size / 30 + 1) == 0 } + "" + "no app holds this") {
                assertEquals(walk(string), classes.methodsWithString(string), "$apk \"$string\"")
            }
        }
    }

    @Test
    fun `a changed app is read again, an unchanged one is not`() {
        val apk = apks().firstOrNull()
        assumeTrue(apk != null, "skipping: no APK held")
        val copy = Files.copy(apk!!.toPath(), File(dir, "a.apk").toPath(), StandardCopyOption.REPLACE_EXISTING).toFile()
        val first = StockApk.read(copy)
        assertSame(first, StockApk.read(copy))
        assertSame(first, patchedApkClasses(copy))
        copy.setLastModified(copy.lastModified() - 10_000)
        assertTrue(first !== StockApk.read(copy), "a rewritten file was not read again")
        assertEquals(first.map { it.type }, StockApk.read(copy).map { it.type })
    }

    /** Everything a test can ask a class. */
    private fun describe(c: ClassDef): String = buildString {
        append(c.type).append(c.accessFlags).append(c.superclass).append(c.interfaces.toList()).append(c.sourceFile)
        append(notes(c.annotations))
        for (part in listOf(c.staticFields, c.instanceFields, c.fields)) { append("\nF"); part.forEach { append(describe(it)) } }
        for (part in listOf(c.directMethods, c.virtualMethods, c.methods)) { append("\nM"); part.forEach { append(describe(it)) } }
    }

    private fun notes(all: Collection<com.android.tools.smali.dexlib2.iface.Annotation>) = all.map { a ->
        "${a.visibility}${a.type}" + a.elements.map { "${it.name}=${it.value.valueType}:${it.value}" }.sorted()
    }.sorted().toString().replace(Regex("@[0-9a-f]+"), "")

    private fun describe(f: Field) = "${f.definingClass}->${f.name}:${f.type} ${f.accessFlags} ${f.initialValue?.valueType} ${f.hiddenApiRestrictions} ${notes(f.annotations)}\n"

    private fun describe(m: Method): String = buildString {
        append(m.definingClass).append(m.name).append(m.parameterTypes.map { it.toString() }).append(m.returnType).append(m.accessFlags)
        append(notes(m.annotations)).append(m.hiddenApiRestrictions).append(m.parameters.map { "${it.type} ${it.name} ${notes(it.annotations)}" }).append(m.hashCode())
        val code = m.implementation ?: return@buildString
        append(code.registerCount)
        for (i in code.instructions) append('\n').append(describe(i))
        append(m.instructions().size)
        for (t in code.tryBlocks) append(t.startCodeAddress).append('+').append(t.codeUnitCount).append(t.exceptionHandlers.map { "${it.exceptionType}@${it.handlerCodeAddress}" })
        for (d in code.debugItems) append(d.debugItemType).append('@').append(d.codeAddress).append((d as? LineNumber)?.lineNumber)
    }

    private fun describe(i: Instruction): String = buildString {
        append(i.opcode).append(i.codeUnits)
        if (i is OneRegisterInstruction) append(" a").append(i.registerA)
        if (i is TwoRegisterInstruction) append(" b").append(i.registerB)
        if (i is ThreeRegisterInstruction) append(" c").append(i.registerC)
        if (i is FiveRegisterInstruction) append(listOf(i.registerCount, i.registerC, i.registerD, i.registerE, i.registerF, i.registerG))
        if (i is RegisterRangeInstruction) append(" r").append(i.startRegister).append('+').append(i.registerCount)
        if (i is NarrowLiteralInstruction) append(" n").append(i.narrowLiteral)
        if (i is WideLiteralInstruction) append(" w").append(i.wideLiteral)
        if (i is OffsetInstruction) append(" o").append(i.codeOffset)
        if (i is ReferenceInstruction) append(' ').append(i.referenceType).append(i.reference).append(i.reference.hashCode())
        if (i is SwitchPayload) append(i.switchElements.map { "${it.key}>${it.offset}" })
        if (i is ArrayPayload) append(i.elementWidth).append(i.arrayElements)
        if (i is PayloadInstruction) append(" p")
    }
}
