package app.variablenine.patches.archive

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import okhttp3.OkHttpClient
import java.io.File
import java.lang.reflect.Modifier
import java.util.zip.ZipFile

/**
 * OkHttp for the stand-in app: every public class of the real library with every
 * method and field it has, and no code inside. What a method does is of no interest
 * to the patch. What exists is, and that is read from the real jar, so this cannot
 * drift from the OkHttp the extension is compiled against.
 */
internal object OkHttpStub {

    /** Decides about one method: keep it as it is (return the flags), change its flags, or drop it (null). */
    fun interface Edit {
        fun flags(owner: String, name: String, flags: Int): Int?
    }

    fun classes(edit: Edit = Edit { _, _, flags -> flags }): Set<ClassDef> {
        val jar = File(OkHttpClient::class.java.protectionDomain.codeSource.location.toURI())
        val names = ZipFile(jar).use { zip ->
            zip.entries().asSequence().map { it.name }
                .filter { it.startsWith("okhttp3/") && it.endsWith(".class") && it.count { c -> c == '/' } == 1 }
                .map { it.removeSuffix(".class").replace('/', '.') }
                .toList()
        }
        val loader = OkHttpClient::class.java.classLoader
        return names.mapNotNull { name ->
            runCatching { classDef(Class.forName(name, false, loader), edit) }.getOrNull()
        }.toSet()
    }

    private fun classDef(c: Class<*>, edit: Edit): ClassDef {
        val type = descriptor(c)
        val methods = ArrayList<Method>()
        c.declaredConstructors.forEach { constructor ->
            val flags = (constructor.modifiers and VISIBILITY) or AccessFlags.CONSTRUCTOR.value
            edit.flags(type, "<init>", flags)?.let {
                methods += method(type, "<init>", constructor.parameterTypes, Void.TYPE, it)
            }
        }
        c.declaredMethods.forEach { m ->
            edit.flags(type, m.name, m.modifiers and METHOD_FLAGS)?.let {
                methods += method(type, m.name, m.parameterTypes, m.returnType, it)
            }
        }
        val fields = c.declaredFields.map { field ->
            ImmutableField(type, field.name, descriptor(field.type), field.modifiers and FIELD_FLAGS, null, null, null)
        }
        return ImmutableClassDef(
            type,
            c.modifiers and CLASS_FLAGS,
            c.superclass?.let(::descriptor) ?: "Ljava/lang/Object;",
            c.interfaces.map(::descriptor),
            null,
            null,
            fields,
            methods,
        )
    }

    private fun method(owner: String, name: String, parameters: Array<Class<*>>, returns: Class<*>, flags: Int): Method {
        val static = flags and Modifier.STATIC != 0
        val abstract = flags and Modifier.ABSTRACT != 0
        // Registers the parameters take up, plus one to work with.
        val registers = (if (static) 0 else 1) +
            parameters.sumOf { if (it == java.lang.Long.TYPE || it == java.lang.Double.TYPE) 2L else 1L }.toInt() + 1
        val body = if (abstract) {
            null
        } else {
            // "throw null": the shortest code that is valid whatever the method returns.
            ImmutableMethodImplementation(
                registers,
                listOf(ImmutableInstruction11n(Opcode.CONST_4, 0, 0), ImmutableInstruction11x(Opcode.THROW, 0)),
                null,
                null,
            )
        }
        return ImmutableMethod(
            owner,
            name,
            parameters.map { ImmutableMethodParameter(descriptor(it), null, null) },
            descriptor(returns),
            flags,
            null,
            null,
            body,
        )
    }

    private fun descriptor(c: Class<*>): String = when {
        c.isArray -> "[" + descriptor(c.componentType)
        c == Void.TYPE -> "V"
        c == java.lang.Boolean.TYPE -> "Z"
        c == java.lang.Byte.TYPE -> "B"
        c == java.lang.Short.TYPE -> "S"
        c == Character.TYPE -> "C"
        c == Integer.TYPE -> "I"
        c == java.lang.Long.TYPE -> "J"
        c == java.lang.Float.TYPE -> "F"
        c == java.lang.Double.TYPE -> "D"
        else -> "L" + c.name.replace('.', '/') + ";"
    }

    private const val VISIBILITY = Modifier.PUBLIC or Modifier.PRIVATE or Modifier.PROTECTED
    // Bridge and varargs share their bits with volatile and transient, which is what java.lang.reflect names them.
    private const val METHOD_FLAGS = VISIBILITY or Modifier.STATIC or Modifier.FINAL or Modifier.ABSTRACT or
        0x1000 or Modifier.VOLATILE or Modifier.TRANSIENT
    private const val FIELD_FLAGS = VISIBILITY or Modifier.STATIC or Modifier.FINAL or 0x1000 or
        Modifier.VOLATILE or Modifier.TRANSIENT
    private const val CLASS_FLAGS = Modifier.PUBLIC or Modifier.FINAL or Modifier.INTERFACE or Modifier.ABSTRACT or
        0x1000 or 0x2000 or 0x4000
}
