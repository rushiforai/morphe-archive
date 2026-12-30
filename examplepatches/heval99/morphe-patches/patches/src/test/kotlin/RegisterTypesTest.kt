import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableExceptionHandler
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.ImmutableTryBlock
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File

/** The register check itself: silent on apps Android runs, and not on the mistakes it is for. */
class RegisterTypesTest {

    @Test
    fun `reports nothing in stock apps`() {
        val store = File(repoRoot(), "apks")
        // One small app is enough on every run; -Dsmoke.compare names others (comma separated slugs).
        val apks = System.getProperty("smoke.compare")?.split(',')?.map { File(store, "$it/base.apk") }
            ?: listOfNotNull(store.listFiles().orEmpty().map { File(it, "base.apk") }.filter { it.isFile }.minByOrNull { it.length() })
        assumeTrue(apks.isNotEmpty(), "skipping: no APK held")
        for (apk in apks) {
            val classes = patchedApkClasses(apk)
            val types = RegisterTypes(classes.associateBy { it.type })
            val problems = classes.flatMap { it.methods }.filter { it.implementation != null }.flatMap(types::problems)
            assertTrue(problems.isEmpty(), "${apk.path}: ${problems.size}\n${problems.take(20).joinToString("\n")}")
        }
    }

    // Static in(View v5, String v6, int v7) with v0..v4 free.
    private fun method(smali: String, returns: String = "V"): Method = MutableMethod(
        ImmutableMethod(
            "Lprobe/App;", "in", listOf("Landroid/view/View;", "Ljava/lang/String;", "I").map { ImmutableMethodParameter(it, null, null) }, returns,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, ImmutableMethodImplementation(8, emptyList(), null, null),
        ),
    ).apply { addInstructionsWithLabels(0, smali.trimIndent()) }

    private fun type(name: String, parent: String) =
        ImmutableClassDef(name, AccessFlags.PUBLIC.value, parent, null, null, null, null, null)

    private val types = RegisterTypes(
        listOf(type("Lprobe/App;", "Ljava/lang/Object;"), type("Lprobe/Row;", "Landroid/view/View;"), type("Lprobe/Wide;", "Lprobe/Row;")).associateBy { it.type },
    )

    private fun assertProblem(expected: String, smali: String, returns: String = "V") {
        val found = types.problems(method(smali, returns))
        assertTrue(found.any { expected in it }, "expected '$expected', found $found")
    }

    @Test
    fun `accepts a register that holds the same kind on every path`() = assertEquals(
        emptyList<String>(),
        types.problems(
            method(
                """
                if-eqz p2, :none
                invoke-static {p1}, Lprobe/App;->rows(Ljava/lang/String;)Lprobe/Wide;
                move-result-object v0
                goto :use
                :none
                const/4 v0, 0x0
                :use
                invoke-static {v0}, Lprobe/App;->show(Landroid/view/View;)V
                const-wide/16 v1, 0x5
                invoke-static {v1, v2}, Lprobe/App;->at(J)V
                return-void
                """,
            ),
        ),
    )

    @Test
    fun `finds a register that is overwritten with another kind of value`() {
        assertProblem("v5 is a number", "const/4 p0, 0x1\ninvoke-static {p0}, Lprobe/App;->show(Landroid/view/View;)V\nreturn-void")
        assertProblem("v7 is a Ljava/lang/String;, not a number", "move-object p2, p1\nadd-int/lit8 v0, p2, 0x1\nreturn-void")
        assertProblem("not a wide value", "const-wide/16 v1, 0x5\nconst/4 v2, 0x0\ninvoke-static {v1, v2}, Lprobe/App;->at(J)V\nreturn-void")
        assertProblem("not a number", "const-string v0, \"x\"\nreturn v0", returns = "I")
    }

    @Test
    fun `finds a register that is set on one path only`() =
        assertProblem("not set on every path", "if-eqz p2, :use\nconst/4 v0, 0x1\n:use\ninvoke-static {v0}, Lprobe/App;->count(I)V\nreturn-void")

    @Test
    fun `finds the wrong object`() {
        assertProblem("v6 is a Ljava/lang/String;, not a Landroid/view/View;", "invoke-static {p1}, Lprobe/App;->show(Landroid/view/View;)V\nreturn-void")
        assertProblem("not a Lprobe/Wide;", "new-instance v0, Lprobe/Row;\ninvoke-direct {v0}, Lprobe/Row;-><init>()V\ninvoke-static {v0}, Lprobe/App;->wide(Lprobe/Wide;)V\nreturn-void")
        assertProblem("not a Ljava/lang/String;", "return-object p0", returns = "Ljava/lang/String;")
    }

    @Test
    fun `finds a field or an array asked with the wrong instruction`() {
        assertProblem("iget: asks a Z field", "iget v0, p0, Landroid/view/View;->on:Z\nreturn-void")
        assertProblem("iget-object: asks a I field", "iget-object v0, p0, Landroid/view/View;->n:I\nreturn-void")
        assertProblem("iget-wide: asks a I field", "iget-wide v0, p0, Landroid/view/View;->n:I\nreturn-void")
        assertProblem("sget-boolean: asks a I field", "sget-boolean v0, Lprobe/App;->n:I\nreturn-void")
        // A null constant is a number too: only the instruction itself is wrong.
        assertProblem("iput-object: asks a I field", "const/4 v0, 0x0\niput-object v0, p0, Landroid/view/View;->n:I\nreturn-void")
        val array = "const/4 v0, 0x1\nnew-array v1, v0, [I\n"
        assertProblem("aget-boolean: asks a [I", "${array}aget-boolean v2, v1, v0\nreturn-void")
        assertProblem("aget-object: asks a [I", "${array}aget-object v2, v1, v0\nreturn-void")
        assertProblem("aput-byte: asks a [I", "${array}aput-byte v0, v1, v0\nreturn-void")
        val fine = "${array}aget v2, v1, v0\niget-boolean v2, p0, Landroid/view/View;->on:Z\nsget v2, Lprobe/App;->x:F\n" +
            "sget-wide v2, Lprobe/App;->d:D\nsget-object v2, Lprobe/App;->a:[Z\naget-boolean v2, v2, v0\nreturn-void"
        assertEquals(emptyList<String>(), types.problems(method(fine)))
    }

    @Test
    fun `finds a jump onto the result of a call and a move-exception outside a handler`() {
        val call = "invoke-static {p1}, Lprobe/App;->rows(Ljava/lang/String;)Lprobe/Wide;\n:result\nmove-result-object v0\n"
        assertProblem("if-nez: jumps onto a move-result", "${call}if-nez p2, :result\nreturn-void")
        assertProblem("runs into a move-exception", "nop\nmove-exception v0\nreturn-void")
        // The call is at 0, its result at 3, return-void at 4 and move-exception at 5.
        val code = method("${call}return-void\nmove-exception v1\nthrow v1")
        fun caughtAt(address: Int) = types.problems(
            ImmutableMethod(
                code.definingClass, code.name, code.parameters, code.returnType, code.accessFlags, null, null,
                ImmutableMethodImplementation(8, code.implementation!!.instructions, listOf(ImmutableTryBlock(0, 3, listOf(ImmutableExceptionHandler("Ljava/lang/Exception;", address)))), null),
            ),
        )
        assertEquals(emptyList<String>(), caughtAt(5))
        assertTrue(caughtAt(3).any { "a handler that starts with a move-result" in it })
    }

    @Test
    fun `finds an object used before its constructor ran`() {
        assertProblem("whose constructor has not run", "new-instance v0, Lprobe/Row;\ninvoke-static {v0}, Lprobe/App;->show(Landroid/view/View;)V\nreturn-void")
        val built = "new-instance v0, Lprobe/Row;\nmove-object v1, v0\ninvoke-direct {v0}, Lprobe/Row;-><init>()V\ninvoke-static {v1}, Lprobe/App;->show(Landroid/view/View;)V\nreturn-void"
        assertEquals(emptyList<String>(), types.problems(method(built)))
    }

    @Test
    fun `finds a constructor that hands itself on before super`() {
        fun constructor(smali: String) = types.problems(
            MutableMethod(
                ImmutableMethod(
                    "Lprobe/Row;", "<init>", emptyList(), "V", AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, null, null,
                    ImmutableMethodImplementation(2, emptyList(), null, null),
                ),
            ).apply { addInstructionsWithLabels(0, smali.trimIndent()) },
        )
        val parent = "invoke-direct {p0}, Landroid/view/View;-><init>()V"
        val show = "invoke-static {p0}, Lprobe/App;->show(Landroid/view/View;)V"
        assertTrue(constructor("$show\n$parent\nreturn-void").any { "whose constructor has not run" in it })
        assertTrue(constructor("return-void\n$parent\nreturn-void").any { "leaves a constructor before super()" in it })
        assertEquals(emptyList<String>(), constructor("const/4 v0, 0x1\niput v0, p0, Lprobe/Row;->count:I\n$parent\n$show\nreturn-void"))
    }

    @Test
    fun `finds code between a call and its result`() = assertProblem(
        "does not follow a call",
        "invoke-static {p1}, Lprobe/App;->rows(Ljava/lang/String;)Lprobe/Wide;\nconst/4 v1, 0x0\nmove-result-object v0\nreturn-void",
    )
}
