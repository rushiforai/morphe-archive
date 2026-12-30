import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** Mistakes in the extensions' Java that compile, pass on our own phones and fail on some users'. */
class ExtensionSourcesTest {
    /**
     * Android keeps these two kinds of listeners as weak references only. One that is made in the call itself is collected
     * soon after and never heard from again, without an error (FotMob's animation scale listener until 2026-12-25). Keep it
     * in a field.
     */
    private val madeInTheCall = Regex(
        """\bregister(DurationScale|OnSharedPreference)ChangeListener\(\s*(new\b|\(?[\w\s,]*\)?\s*->|[\w.]+::)""",
    )

    /** On a Turkish phone "FINLAND".toLowerCase() has a dotless i (Flashscore's country names until 2026-12-25): name the locale. */
    private val phoneLocale = Regex("""\.to(Upper|Lower)Case\(\s*\)|String\.format\(\s*"""")

    private fun sourcesWith(mistake: Regex): List<String> {
        val sources = File(repoRoot(), "extensions").walkTopDown().onEnter { it.name != "build" }
            .filter { it.extension == "java" && "/src/main/" in it.invariantSeparatorsPath }.toList()
        assertTrue(sources.size > 100, "extension sources not found")
        return sources.filter { mistake.containsMatchIn(it.readText()) }.map { it.name }
    }

    @Test
    fun `no extension registers a weakly held listener it does not keep`() =
        assertEquals(emptyList<String>(), sourcesWith(madeInTheCall))

    @Test
    fun `no extension changes case or formats in the phone's language by accident`() {
        assertEquals(emptyList<String>(), sourcesWith(phoneLocale))
        for (wrong in listOf("text.toUpperCase()", "text.toLowerCase().trim()", "String.format(\"%d\", n)")) assertTrue(phoneLocale.containsMatchIn(wrong), wrong)
        for (right in listOf("text.toUpperCase(Locale.ROOT)", "Character.toUpperCase(c)", "String.format(Locale.ROOT, \"%d\", n)")) assertTrue(!phoneLocale.containsMatchIn(right), right)
    }

    @Test
    fun `the rule sees the forms that get lost`() {
        val name = "ValueAnimator.registerDurationScaleChangeListener"
        for (lost in listOf("$name(new ValueAnimator.DurationScaleChangeListener() {", "$name(scale -> enforce());", "$name((s) -> x());", "$name(Foo::bar);")) {
            assertTrue(madeInTheCall.containsMatchIn(lost), lost)
        }
        for (kept in listOf("$name(listener);", "preferences.registerOnSharedPreferenceChangeListener(this);")) {
            assertTrue(!madeInTheCall.containsMatchIn(kept), kept)
        }
    }
}
