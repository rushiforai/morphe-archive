import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ExtensionAccessTest {
    private val hook = "Lapp/template/extension/demo/Hook;"
    private val public = AccessFlags.PUBLIC.value
    private val static = AccessFlags.STATIC.value

    private fun type(name: String, flags: Int, methodName: String, methodFlags: Int, calls: ImmutableMethodReference? = null, parent: String? = "Ljava/lang/Object;"): ClassDef {
        val code = listOfNotNull(
            calls?.let { ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, it) },
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        )
        val method = ImmutableMethod(name, methodName, null, "V", methodFlags, null, null, ImmutableMethodImplementation(1, code, null, null))
        return ImmutableClassDef(name, flags, parent, null, null, null, null, listOf(method))
    }

    private fun call(owner: String = hook, name: String = "run") = ImmutableMethodReference(owner, name, emptyList<String>(), "V")
    private fun app(calls: ImmutableMethodReference) = type("Lcom/demo/App;", public, "start", public or static, calls)

    @Test
    fun `a public hook is fine`() =
        assertEquals(emptyList<String>(), refusedExtensionUses(listOf(app(call()), type(hook, public, "run", public or static))))

    @Test
    fun `a hidden class, a hidden method and a missing method are refused`() {
        fun problem(calls: ImmutableMethodReference, target: ClassDef) = refusedExtensionUses(listOf(app(calls), target)).single().substringAfter("which ")
        assertEquals("is in a class that is not public", problem(call(), type(hook, 0, "run", public or static)))
        assertEquals("is not public", problem(call(), type(hook, public, "run", static)))
        // Without a parent outside the APK that could have it.
        assertEquals("does not exist", problem(call(name = "gone"), type(hook, public, "run", public or static, parent = null)))
    }

    @Test
    fun `an extension calling hidden app code is refused, a method of a system parent is not`() {
        val ours = type(hook, public, "run", public or static, call("Lcom/demo/Hidden;", "secret"))
        assertEquals(1, refusedExtensionUses(listOf(ours, type("Lcom/demo/Hidden;", 0, "secret", public or static))).size)
        assertEquals(0, refusedExtensionUses(listOf(ours, type("Lcom/demo/Hidden;", public, "other", public or static))).size)
    }

    @Test
    fun `calls inside one side are not checked`() =
        assertEquals(emptyList<String>(), refusedExtensionUses(listOf(app(call("Lcom/demo/Hidden;")), type("Lcom/demo/Hidden;", 0, "run", static))))
}
