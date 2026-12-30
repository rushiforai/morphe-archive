import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/**
 * What `validate = true` (applyPatches, and so every smoke test) proves about a fingerprint: that it matches one method of the
 * app and no second one. The final review relies on it instead of a second look at the same APK. It proves nothing for
 * matchAll, for a second place inside the method, for an ...OrNull that matches nothing, and outside the class for match(classDef).
 */
class FingerprintValidationTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `an ambiguous fingerprint fails the patch, however it is written`() {
        val apk = File(repoRoot(), "apks/nativecamera/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val classes = patchedApkClasses(apk)
        val shared = classes.flatMap { c -> c.methods.map { it to it.instructions().mapNotNull { i -> i.stringRef() }.toSet() } }
            .flatMap { it.second }.groupingBy { it }.eachCount().filter { it.value > 3 && it.key.length > 3 }.keys.first()
        val twice = classes.first { c -> c.methods.count { it.returnType == "V" && it.parameterTypes.isEmpty() && it.name != "<init>" && it.implementation != null } > 1 }
        val printable = classes.first { c -> c.methods.count { it.name == "toString" && it.parameterTypes.isEmpty() } == 1 }

        // Each use runs in a patch of its own; the answer is the failure or what the use gave.
        val uses = linkedMapOf<String, BytecodePatchContext.() -> Any?>(
            "name and shape" to { Fingerprint(name = "toString", parameters = listOf()).method },
            "strings" to { Fingerprint(strings = listOf(shared)).method },
            "filters" to { Fingerprint(filters = listOf(opcode(Opcode.RETURN_VOID))).method },
            "custom" to { Fingerprint(custom = { method, _ -> method.name == "toString" }).method },
            "ambiguous classFingerprint" to { Fingerprint(classFingerprint = Fingerprint(name = "toString"), name = "<init>").method },
            "classDef" to { Fingerprint(name = "toString").classDef },
            "originalMethod" to { Fingerprint(name = "toString").originalMethod },
            "instructionMatches" to { Fingerprint(filters = listOf(opcode(Opcode.RETURN_VOID))).instructionMatches },
            "methodOrNull" to { Fingerprint(name = "toString").methodOrNull },
            "matchOrNull" to { Fingerprint(name = "toString").matchOrNull() },
            "match in one class" to { Fingerprint(returnType = "V", parameters = listOf(), custom = { m, _ -> m.name != "<init>" }).match(twice) },
            "matchOrNull without a match" to { Fingerprint(name = "noSuchName").matchOrNull() },
            "methodOrNull without a match" to { Fingerprint(name = "noSuchName").methodOrNull },
            "method without a match" to { Fingerprint(name = "noSuchName").method },
            // Many classes have one; only this one is looked at.
            "match in one class, not unique in the app" to { Fingerprint(name = "toString", parameters = listOf()).match(printable).method.definingClass },
            "matchAll" to { Fingerprint(name = "toString").matchAll().size },
            "matchAllOrNull" to { Fingerprint(name = "toString").matchAllOrNull()?.size },
            // A second place in the one matching method is not a second match.
            "two places in one method" to {
                val method = classes.flatMap { it.methods }.first { m -> m.instructions().count { it.opcode == Opcode.RETURN_VOID } > 1 && m.name != "<init>" }
                Fingerprint(
                    definingClass = method.definingClass, name = method.name, returnType = "V", parameters = method.parameterTypes.map { it.toString() },
                    filters = listOf(opcode(Opcode.RETURN_VOID)),
                ).instructionMatches.size
            },
        )
        val answers = LinkedHashMap<String, String>()
        val patches = uses.map { (name, use) -> bytecodePatch(name = name) { execute { answers[name] = "accepted: ${use().toString().take(80)}" } } }.toSet()
        Patcher(PatcherConfig(apk, workDir, validate = true)).use { patcher ->
            patcher += patches
            for (result in runBlocking { patcher.invoke().toList() }) result.exception?.let {
                answers[result.patch.name!!] = "refused: " + generateSequence<Throwable>(it) { e -> e.cause }.joinToString(" <- ") { e -> e.message.orEmpty().take(200) }
            }
        }
        println(answers.entries.joinToString("\n") { "K2 ${it.key}: ${it.value}" })
        val accepted = answers.filterValues { it.startsWith("accepted") }.keys
        assertEquals(
            setOf(
                "matchOrNull without a match", "methodOrNull without a match", "match in one class, not unique in the app",
                "matchAll", "matchAllOrNull", "two places in one method",
            ),
            accepted, answers.toString(),
        )
        assertEquals("accepted: null", answers["matchOrNull without a match"])
        assertEquals("accepted: null", answers["methodOrNull without a match"])
        // Refused for the second match, not for something else that went wrong.
        val ambiguous = Regex("but found (\\d+) matches")
        for (name in uses.keys - accepted - "method without a match") {
            val found = ambiguous.find(answers.getValue(name))?.groupValues?.get(1)?.toInt() ?: 0
            assertTrue(found > 1, "$name: ${answers[name]}")
        }
        assertTrue(ambiguous !in answers.getValue("method without a match"), answers["method without a match"])
        assertTrue(answers.keys == uses.keys)
    }
}
