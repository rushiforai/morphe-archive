import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedClassDef
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethod
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import java.nio.ByteBuffer
import java.util.Collections

/**
 * A dex file for the smoke tests, which walk all classes of an app dozens of times. dexlib2 keeps nothing: every name,
 * type and string is decoded from the file again on every look, every walk reads the method lists again and creates
 * every instruction again (that was most of the time of the large tests, 2026-12-25). This one keeps what it has read.
 * The file is never written, so the answers are dexlib2's own; SmokeDexFileTest compares the two over a whole app.
 */
internal class SmokeDexFile(val bytes: ByteArray, val name: String = "classes.dex") : DexBackedDexFile(Opcodes.forApi(36), ByteBuffer.wrap(bytes)) {

    private class Remembered(private val source: OptionalIndexedSection<String>) : OptionalIndexedSection<String>() {
        // Two threads may both decode an entry: they store equal strings.
        private val known = arrayOfNulls<String>(source.size)
        override val size get() = known.size
        override fun get(index: Int): String =
            if (index in known.indices) known[index] ?: source[index].also { known[index] = it } else source[index]
        override fun getOptional(index: Int): String? = if (index == -1) null else get(index)
        override fun getOffset(index: Int): Int = source.getOffset(index)
    }

    private val strings = Remembered(super.getStringSection())
    private val types = Remembered(super.getTypeSection())
    // By code offset, which is a multiple of 4. Threads may both read a method; they keep equal lists.
    private val code = arrayOfNulls<InstructionList>(bytes.size / 4 + 1)

    // Null for a dex with hidden API data (the platform's, never an app's): dexlib2 reads that by itself.
    private val classDefs = if (mapItems.any { it.type == HIDDEN_API_DATA }) null else object : IndexedSection<DexBackedClassDef>() {
        private val source = superClassSection()
        override val size get() = source.size
        override fun getOffset(index: Int) = source.getOffset(index)
        override fun get(index: Int): DexBackedClassDef = SmokeClassDef(this@SmokeDexFile, getOffset(index))
    }

    private fun superClassSection() = super.getClassSection()

    override fun getStringSection(): OptionalIndexedSection<String> = strings
    override fun getTypeSection(): OptionalIndexedSection<String> = types
    override fun getClassSection(): IndexedSection<DexBackedClassDef> = classDefs ?: super.getClassSection()

    override fun createMethodImplementation(dexFile: DexBackedDexFile, method: DexBackedMethod, codeOffset: Int): DexBackedMethodImplementation =
        SmokeImplementation(this, method, codeOffset)

    /** Read-only: the methods in file order, as dexlib2 lists them. */
    private class SmokeClassDef(dexFile: DexBackedDexFile, offset: Int) : DexBackedClassDef(dexFile, offset, 0) {
        private val all by lazy(LazyThreadSafetyMode.PUBLICATION) { kept(super.getMethods()) }
        private val direct by lazy(LazyThreadSafetyMode.PUBLICATION) { kept(super.getDirectMethods()) }
        private val virtual by lazy(LazyThreadSafetyMode.PUBLICATION) { kept(super.getVirtualMethods()) }

        private fun kept(methods: Iterable<DexBackedMethod>): List<DexBackedMethod> = Collections.unmodifiableList(methods.toList())
        override fun getMethods(): Iterable<DexBackedMethod> = all
        override fun getDirectMethods(): Iterable<DexBackedMethod> = direct
        override fun getVirtualMethods(): Iterable<DexBackedMethod> = virtual
    }

    /** The instructions of one code item, read once. */
    class InstructionList(private val items: Array<Instruction>) : AbstractList<Instruction>(), RandomAccess {
        override val size get() = items.size
        override fun get(index: Int): Instruction = items[index]
    }

    private class SmokeImplementation(private val dex: SmokeDexFile, method: DexBackedMethod, private val offset: Int) :
        DexBackedMethodImplementation(dex, method, offset) {
        override fun getInstructions(): Iterable<Instruction> {
            if (offset % 4 != 0) return super.getInstructions()
            return dex.code[offset / 4] ?: InstructionList(super.getInstructions().toList().toTypedArray()).also { dex.code[offset / 4] = it }
        }
    }

    private companion object {
        const val HIDDEN_API_DATA = 0xF000
    }
}
