package app.hushmessenger.patches.controls

import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import java.nio.ByteBuffer

/**
 * [cls] handing out the same methods each time, as the patcher does, and counting what is read of it: how often its
 * methods are listed ([listed]) and how often any method's code is read ([codeReads]). It's the class itself in every
 * other way, so a patch or a finder treats it like any other.
 */
internal class CountedClass(private val cls: ClassDef) : ClassDef by cls {
    private val direct = cls.directMethods.map(::CountedMethod)
    private val virtual = cls.virtualMethods.map(::CountedMethod)

    var listed = 0
        private set

    val codeReads: Int get() = (direct + virtual).sumOf { it.reads }

    /** Who read the code, for each read: the classes on the stack, innermost first, by simple name. */
    val codeReaders: List<List<String>> get() = (direct + virtual).flatMap { it.readers }

    override fun getDirectMethods(): List<Method> = direct.also { listed++ }

    override fun getVirtualMethods(): List<Method> = virtual.also { listed++ }

    override fun getMethods(): List<Method> = (direct + virtual).also { listed++ }

    /** Forgets what was read so far, such as what the patcher's own string index read. */
    fun reset() {
        listed = 0
        (direct + virtual).forEach { it.reads = 0; it.readers.clear() }
    }

    override fun equals(other: Any?): Boolean = cls == other

    override fun hashCode(): Int = cls.hashCode()

    override fun toString(): String = cls.toString()
}

/** A method that counts how often its code is read, and keeps who read it. */
internal class CountedMethod(private val method: Method) : Method by method {
    var reads = 0
    val readers = mutableListOf<List<String>>()

    override fun getImplementation(): MethodImplementation? = method.implementation.also {
        reads++
        readers.add(Throwable().stackTrace.map { it.className.substringAfterLast('.').substringBefore('$') })
    }

    override fun equals(other: Any?): Boolean = method == other

    override fun hashCode(): Int = method.hashCode()

    override fun toString(): String = method.toString()
}

/** [cls] written to a dex file and read back, as the patcher reads Messenger's classes. */
internal fun dexBacked(cls: ClassDef): ClassDef =
    DexBackedDexFile(Opcodes.forApi(28), ByteBuffer.wrap(lifecycleDex(listOf(cls)))).classes.single()
