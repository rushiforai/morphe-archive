import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * FotMob and Truecaller each carry a copy of the floating glass bar (an extension merges into one app,
 * so they cannot share a class). A fix in one copy must reach the other: apart from the package name,
 * the header and the four files adapted to each app, the copies are the same.
 */
class GlassBarCopiesTest {
    private val adapted = setOf("BottomSpace.java", "FloatingNavigationBar.java", "GlassConfig.java", "LabelsSetting.java")

    private fun copies(app: String): Map<String, String> =
        File(repoRoot(), "extensions/$app/src/main/java/app/template/extension/$app/glass")
            .listFiles { file -> file.extension == "java" }!!
            .associate { file ->
                file.name to file.readText().replace(Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), "")
                    .replace("app.template.extension.$app", "app.template.extension.app")
                    .lines().map { it.substringBefore("//").trim() }
                    .filter { it.isNotEmpty() }.joinToString("\n")
            }

    @Test
    fun `the FotMob and Truecaller glass bars stay the same`() {
        val fotmob = copies("fotmob")
        val truecaller = copies("truecaller")
        assertEquals(fotmob.keys, truecaller.keys, "a glass file exists in one app only")
        assertTrue(fotmob.size > adapted.size && adapted.all { it in fotmob }, "glass sources not found")
        val different = (fotmob.keys - adapted).filter { fotmob[it] != truecaller[it] }
        assertTrue(different.isEmpty(), "changed in one app only: $different")
    }
}
