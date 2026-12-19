import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "ie.rte.news"
private const val COMPOSER = "Landroidx/compose/runtime/q;"
private const val AD_BLOCK_PARAM = "adContainer"
private const val AD_LOAD_LOG = "Ad request targeting: "
private const val RAYGUN_CLIENT = "Lcom/raygun/raygun4android/RaygunClient;"
private const val RAYGUN_CRASH_REPORTING = "Lcom/raygun/raygun4android/CrashReporting;"

class RteNewsSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    private fun Method.strings() = implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }.orEmpty()

    // Opcode and reference of every instruction: equal lists mean the stock code.
    private fun Method.code(): List<String> = instructions().map { insn ->
        "${insn.opcode} ${(insn as? ReferenceInstruction)?.reference}"
    }

    // return-void first, and behind it the stock body.
    private fun assertEarlyReturnOverStock(method: Method, diagnostics: String) {
        assertReturnsEarlyVoid(method, method.label(), diagnostics)
        val stockMethod = StockMethods.find(method) ?: error("stock ${method.label()} not found")
        assertEquals(stockMethod.code(), method.code().drop(1), "${method.label()}: the stock body behind the return changed")
    }

    @Test
    fun `Disable ads removes the article ad block and its load request, Disable telemetry stops Raygun`() {
        val root = repoRoot()
        val apk = File(root, "apks/rtenews/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "10.0.5",
            patchNames = setOf("Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"
        val methods = classes.flatMap { it.methods }

        // The ad block composable ("adContainer" parameter) returns before emitting anything.
        val blocks = methods.filter {
            it.returnType == "V" && AD_BLOCK_PARAM in it.strings() &&
                COMPOSER in it.parameterTypes.map(CharSequence::toString)
        }
        assertEquals(1, blocks.size, "ad block composables: ${blocks.map { it.label() }}")
        assertReturnsEarlyVoid(blocks.single(), "article ad block ${blocks.single().label()}", diagnostics)

        // The loader no longer calls AdView.loadAd: stock had the call right before building the
        // container, the patched method drops exactly it and keeps everything else.
        val loaders = methods.filter { AD_LOAD_LOG in it.strings() }
        assertEquals(1, loaders.size, "ad loaders: ${loaders.map { it.label() }}")
        val loader = loaders.single()
        val stockLoader = patchedApkClasses(apk).flatMap { it.methods }.single { AD_LOAD_LOG in it.strings() }
        val stock = stockLoader.implementation!!.instructions.toList()
        val patched = loader.implementation!!.instructions.toList()

        val containerIndex = stock.indexOfFirst { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type == stockLoader.returnType
        }
        assertTrue(containerIndex > 0, "stock loader does not build its container\n$diagnostics")
        val removed = stock[containerIndex - 1]
        val removedRef = (removed as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            removed.opcode == Opcode.INVOKE_VIRTUAL && removedRef?.returnType == "V" &&
                removedRef.parameterTypes.size == 1,
            "stock load is not a one-argument invoke-virtual: ${removed.opcode} $removedRef",
        )

        assertEquals(stock.size - 1, patched.size, "loader instruction count\n$diagnostics")
        assertEquals(
            stock.map { it.opcode }.filterIndexed { index, _ -> index != containerIndex - 1 },
            patched.map { it.opcode },
            "loader changed beyond the removed loadAd call",
        )

        // Disable telemetry 1. Every RaygunClient enableCrashReporting, send and enableRUM overload
        // returns at once.
        fun cls(type: String) = classes.firstOrNull { it.type == type } ?: error("$type not found in emitted dexes")
        val client = cls(RAYGUN_CLIENT)
        for ((name, count) in mapOf("enableCrashReporting" to 2, "send" to 4, "enableRUM" to 2)) {
            val overloads = client.methods.filter { it.name == name && it.returnType == "V" && it.implementation != null }
            assertEquals(count, overloads.size, "$RAYGUN_CLIENT->$name overloads")
            overloads.forEach { assertEarlyReturnOverStock(it, diagnostics) }
        }

        // 2. The stored-report flush returns at once.
        assertEarlyReturnOverStock(cls(RAYGUN_CRASH_REPORTING).method("postCachedMessages", emptyList()), diagnostics)

        // init, sharedSetup, setVersion and the $default bridges MainActivity calls stay stock.
        for (method in client.methods.filter {
            it.implementation != null && (it.name == "init" || it.name == "sharedSetup" || it.name == "setVersion" || it.name.endsWith("\$default"))
        }) {
            val stockMethod = StockMethods.find(method) ?: error("stock ${method.label()} not found")
            assertEquals(stockMethod.code(), method.code(), "${method.label()} changed")
        }
        // The flush is still init's last call, so it is the hook that keeps stored reports unsent.
        val sharedSetup = client.method("sharedSetup").instructions()
        val lastCall = sharedSetup.last { it.opcode == Opcode.INVOKE_STATIC }
        assertEquals(
            "$RAYGUN_CRASH_REPORTING->postCachedMessages",
            ((lastCall as ReferenceInstruction).reference as MethodReference).let { "${it.definingClass}->${it.name}" },
            "sharedSetup's last call",
        )
    }
}
