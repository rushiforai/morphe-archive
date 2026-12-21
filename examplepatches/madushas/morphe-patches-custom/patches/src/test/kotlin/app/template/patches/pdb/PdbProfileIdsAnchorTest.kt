package app.template.patches.pdb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Pins the "Show profile IDs on names" anchors against the decoded 2.143.0 dex.
 *
 * <p>The patch resolves interfaces declaring abstract no-arg `String name()` and
 * `String getId()`, then wraps each concrete direct implementor's `name()`.
 * A re-anchor that changes the interface shape or drops an implementor must
 * fail here instead of silently shipping an inert decoration hook.
 */
class PdbProfileIdsAnchorTest {

    @Test
    fun `2_143_0 profile contracts resolve to nqg and vn1`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val contracts = smali.filter { file ->
            val text = file.readText()
            INTERFACE_CLASS.containsMatchIn(text) &&
                ABSTRACT_NAME.containsMatchIn(text) &&
                ABSTRACT_GET_ID.containsMatchIn(text)
        }.map { file ->
            CLASS_DESC.find(file.readText())!!.groupValues[1]
        }.toSet()
        assertEquals(setOf("Lnqg;", "Lvn1;"), contracts)
    }

    @Test
    fun `2_143_0 concrete profile implementors are all concrete names`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val implementors = smali.filter { file ->
            val text = file.readText()
            !text.contains(".class public interface") &&
                (text.contains(".implements Lnqg;") || text.contains(".implements Lvn1;"))
        }
        val concrete = implementors.filter { file ->
            val text = file.readText()
            CONCRETE_NAME.containsMatchIn(text) && CONCRETE_GET_ID.containsMatchIn(text)
        }
        assertEquals(implementors.size, concrete.size)
        val types = concrete.map { CLASS_DESC.find(it.readText())!!.groupValues[1] }.toSet()
        assertTrue(
            "BasicUser (Soul feed model) must be wrapped, got $types",
            types.contains("Lpdb/app/repo/user/BasicUser;"),
        )
        assertEquals(10, types.size)
    }

    @Test
    fun `2_143_0 visible name call sites target the patched getters`() {
        val smali = pdbSmaliTree() ?: return assumeTrue("decoded 2.143.0 fixture not present", false)
        val usernameView = smali.firstOrNull {
            it.path.endsWith("/pdb/app/common/billing/UsernameView.smali")
        } ?: throw AssertionError("UsernameView.smali missing from decoded fixture")
        val text = usernameView.readText()
        assertTrue(text.contains("Lr;->name()Ljava/lang/String;"))
        assertTrue(text.contains("Lnqg;->name()Ljava/lang/String;"))
    }

    private fun pdbSmaliTree(): List<File>? {
        val roots = listOf(
            File("/tmp/opencode/pdb143"),
            File("/tmp/opencode/pdb_143/decoded"),
            File("build/pdb-fixture/decoded"),
        ).filter { it.isDirectory }
        if (roots.isEmpty()) return null
        return roots.flatMap { root ->
            root.walkTopDown().filter {
                it.isFile && it.extension == "smali" && "/original/" !in it.path
            }.toList()
        }
    }

    private companion object {
        val INTERFACE_CLASS = Regex("""^\.class public interface abstract L[^;]+;$""", RegexOption.MULTILINE)
        val CLASS_DESC = Regex("""^\.class .*?(L[^;]+;)$""", RegexOption.MULTILINE)
        val ABSTRACT_NAME = Regex("""^\.method public abstract name\(\)Ljava/lang/String;$""", RegexOption.MULTILINE)
        val ABSTRACT_GET_ID = Regex("""^\.method public abstract getId\(\)Ljava/lang/String;$""", RegexOption.MULTILINE)
        val CONCRETE_NAME = Regex("""^\.method public (final )?name\(\)Ljava/lang/String;$""", RegexOption.MULTILINE)
        val CONCRETE_GET_ID = Regex("""^\.method public (final )?getId\(\)Ljava/lang/String;$""", RegexOption.MULTILINE)
    }
}
