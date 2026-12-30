import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** What the other checks look at: every method the patches changed, and in it what they inserted. */
class ChangedMethodsTest {
    @TempDir
    lateinit var dir: File

    private val end = ImmutableInstruction10x(Opcode.RETURN_VOID)
    private fun number(value: Int) = ImmutableInstruction11n(Opcode.CONST_4, 0, value)

    private fun method(owner: String, code: List<ImmutableInstruction>) = ImmutableMethod(
        owner, "go", null, "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(1, code, null, null),
    )

    private fun dex(type: String, vararg code: ImmutableInstruction): ByteArray {
        val pool = DexPool(Opcodes.getDefault())
        pool.internClass(ImmutableClassDef(type, AccessFlags.PUBLIC.value, "Ljava/lang/Object;", null, null, null, null, listOf(method(type, code.toList()))))
        val store = MemoryDataStore()
        pool.writeTo(store)
        return store.data
    }

    private fun apk(name: String, vararg dexes: ByteArray) = File(dir, name).also { file ->
        ZipOutputStream(file.outputStream()).use { zip ->
            dexes.forEachIndexed { i, dex ->
                zip.putNextEntry(ZipEntry(if (i == 0) "classes.dex" else "classes${i + 1}.dex"))
                zip.write(dex)
            }
        }
    }

    /** Every class of the first stock dex file was opened: it is gone, and the changed class sits under the name of the second. */
    @Test
    fun `sees a change in a dex file with a stock name`() {
        val untouched = dex("Lprobe/B;", end)
        val stock = StockApk.read(apk("stock.apk", dex("Lprobe/A;", end), untouched))
        val patched = patchedApkClasses(apk("patched.apk", untouched, dex("Lprobe/A;", number(1), end)))
        assertEquals(listOf("Lprobe/A;->go()V"), changedMethods(stock, patched, allDexesWritten = true).map { it.name })
        // The patcher not saying so must not pass for "no code changed".
        val silent = assertThrows(AssertionError::class.java) { changedMethods(stock, patched) }
        assertTrue("Lprobe/A;->go()V" in silent.message!!, silent.message)
        assertEquals(emptyList<String>(), changedMethods(stock, stock).map { it.name })
    }

    @Test
    fun `finds what was inserted, in a very long method too`() {
        fun inserted(old: List<ImmutableInstruction>, new: List<ImmutableInstruction>) =
            ChangedMethod(method("Lprobe/A;", new), method("Lprobe/A;", old)).inserted
        val body = List(30_000) { number(it * it % 7) }
        val old = listOf(number(0)) + body + end
        // Its two ends differ, so nothing can be cut off before the comparison.
        assertEquals(listOf(0..0, 10_001..10_001, 30_002..30_003), inserted(old, listOf(number(-1)) + body.take(10_000) + number(-2) + body.drop(10_000) + number(-3) + ImmutableInstruction10x(Opcode.NOP)))
        assertEquals(listOf(1..1), inserted(listOf(number(1), number(2), end), listOf(number(1), number(3), number(2), end)))
    }
}
