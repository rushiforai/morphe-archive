/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.util.addInstruction
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** One entry of a written module: where its bytes start in the file, how they're kept, and the bytes. */
internal class WrittenEntry(val name: String, val offset: Int, val stored: Boolean, val bytes: ByteArray)

/** The entries of [module] in the order its own directory lists them, with the offsets Android maps them from. */
internal fun writtenEntries(module: File): List<WrittenEntry> {
    val raw = ByteBuffer.wrap(module.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
    val end = (raw.capacity() - 22 downTo 0).first { raw.getInt(it) == 0x06054b50 }
    var at = raw.getInt(end + 16)
    return ZipFile(module).use { zip ->
        List(raw.getShort(end + 10).toInt()) {
            assertEquals("a directory entry", 0x02014b50, raw.getInt(at))
            val nameLength = raw.getShort(at + 28).toInt()
            val name = String(raw.array(), at + 46, nameLength)
            val local = raw.getInt(at + 42)
            val offset = local + 30 + raw.getShort(local + 26) + raw.getShort(local + 28)
            val stored = raw.getShort(at + 10).toInt() == ZipEntry.STORED
            at += 46 + nameLength + raw.getShort(at + 30) + raw.getShort(at + 32)
            WrittenEntry(name, offset, stored, zip.getInputStream(zip.getEntry(name)).use { it.readBytes() })
        }
    }
}

internal fun dexIn(bytes: ByteArray): DexBackedDexFile = DexBackedDexFile.fromInputStream(null, ByteArrayInputStream(bytes))

/**
 * The reader and writer for the code of an on-demand module, on a small module made here: what a
 * method is found by, that the module's own dex files come through byte for byte behind the edited
 * classes, and that a stored dex stays where Android can map it.
 */
class ModuleDexTest {
    @get:Rule val folder = TemporaryFolder()

    private fun owner(type: String, vararg texts: String): ClassDef = ImmutableClassDef(
        type, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", null, null, null, null,
        listOf(
            ImmutableMethod(
                type, "run", listOf(ImmutableMethodParameter("Lapp/Moved;", null, null), ImmutableMethodParameter("I", null, null)),
                "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
                ImmutableMethodImplementation(
                    3,
                    texts.map { ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(it)) } +
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    null, null,
                ),
            ),
        ),
    )

    private fun dex(vararg classes: ClassDef): ByteArray = MemoryDataStore().also { store ->
        DexPool(Opcodes.getDefault()).apply { classes.forEach(::internClass) }.writeTo(store)
    }.data

    /** A module the way PineDrama ships one: stored dex files, the second ahead of the first. */
    private fun module(vararg entries: Pair<String, ByteArray>, stored: Boolean = true): File {
        val file = folder.newFile()
        ZipOutputStream(file.outputStream()).use { zip ->
            for ((name, bytes) in entries) {
                zip.putNextEntry(ZipEntry(name).apply {
                    if (stored) {
                        method = ZipEntry.STORED
                        size = bytes.size.toLong()
                        compressedSize = size
                        crc = CRC32().apply { update(bytes) }.value
                    }
                })
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file
    }

    private val hello = ModuleMethod("saying hello", listOf("L", "I"), listOf("hello", "there"))

    private fun ModuleDex.greet() =
        edit("Test patch", hello).addInstruction(0, "invoke-static {}, Lfixture/Ext;->greeted()V")

    @Test
    fun `the edited class goes in front and the module's own code comes through untouched`() {
        val first = dex(owner("LX/One;", "hello you", "there"), owner("LX/Two;", "hello"))
        val second = dex(owner("LX/Three;", "bye"))
        val read = ModuleDex.read(module("classes2.dex" to second, "classes.dex" to first))!!
        assertEquals(3, read.classCount)
        read.greet()

        val written = folder.newFile().apply { writeBytes(read.write()) }
        val entries = writtenEntries(written)
        assertEquals(listOf("classes.dex", "classes3.dex", "classes2.dex"), entries.map { it.name })
        assertArrayEquals(second, entries[1].bytes)
        assertArrayEquals(first, entries[2].bytes)
        for (entry in entries) {
            assertTrue("${entry.name} is stored", entry.stored)
            assertEquals("${entry.name} sits on a four byte boundary", 0, entry.offset % 4)
        }

        val front = dexIn(entries[0].bytes).classes.single()
        assertEquals("LX/One;", front.type)
        val body = front.methods.single().implementation!!.instructions.toList()
        assertEquals("greeted", body.first().getReference<MethodReference>()?.name)
        assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.CONST_STRING, Opcode.CONST_STRING, Opcode.RETURN_VOID), body.map { it.opcode })
    }

    @Test
    fun `the written module can be read again and gives the edited class`() {
        val read = ModuleDex.read(module("classes.dex" to dex(owner("LX/One;", "hello", "there"))))!!.apply { greet() }
        val again = ModuleDex.read(folder.newFile().apply { writeBytes(read.write()) })!!
        assertEquals("one definition is used, the first", 1, again.classCount)
        val (_, method) = again.find(hello).single()
        assertEquals(Opcode.INVOKE_STATIC, method.implementation!!.instructions.first().opcode)
    }

    @Test
    fun `the same edit always gives the same bytes`() {
        val file = module("classes.dex" to dex(owner("LX/One;", "hello", "there")))
        fun once() = ModuleDex.read(file)!!.apply { greet() }.write()
        assertArrayEquals(once(), once())
    }

    @Test
    fun `a compressed dex stays compressed`() {
        val file = module("classes.dex" to dex(owner("LX/One;", "hello", "there")), stored = false)
        val written = folder.newFile().apply { writeBytes(ModuleDex.read(file)!!.apply { greet() }.write()) }
        assertEquals(listOf(false, false), writtenEntries(written).map { it.stored })
    }

    @Test
    fun `none or several matches are refused by name`() {
        val none = ModuleDex.read(module("classes.dex" to dex(owner("LX/One;", "hello"))))!!
        assertTrue(assertThrows(PatchException::class.java) { none.edit("Test patch", hello) }.message!!.contains("saying hello, found 0"))
        val several = ModuleDex.read(
            module("classes.dex" to dex(owner("LX/One;", "hello", "there"), owner("LX/Two;", "there", "hello"))),
        )!!
        val refusal = assertThrows(PatchException::class.java) { several.edit("Test patch", hello) }.message!!
        assertTrue(refusal, refusal.contains("found 2 (LX/One;->run, LX/Two;->run)"))
    }

    @Test
    fun `the parameters have to match before the strings count`() {
        val read = ModuleDex.read(module("classes.dex" to dex(owner("LX/One;", "hello", "there"))))!!
        fun found(vararg parameters: String) = read.find(ModuleMethod("x", parameters.toList(), listOf("hello"))).size
        assertEquals(1, found("Lapp/Moved;", "I"))
        assertEquals(1, found("L", "I"))
        assertEquals(0, found("L", "J"))
        assertEquals(0, found("I", "L"))
        assertEquals(0, found("L"))
    }

    @Test
    fun `a file that isn't a ZIP or holds no code is no module`() {
        assertNull(ModuleDex.read(folder.newFile().apply { writeBytes(byteArrayOf()) }))
        assertNull(ModuleDex.read(folder.newFile().apply { writeText("an ordinary library") }))
        assertNull(ModuleDex.read(module("readme.txt" to byteArrayOf(1))))
    }
}
