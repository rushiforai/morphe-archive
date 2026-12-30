import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** "Skip ad consent form" on FotMob, applied alone. */
class FotMobConsentFormSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Skip ad consent form answers the start check at once and keeps the privacy row`() {
        val root = repoRoot()
        val apk = File(root, "apks/fotmob/base.apk")

        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.mobilefootie.wc2010",
            version = "246.18986.20261214",
            patchNames = setOf("Skip ad consent form"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // 1. UMP's loadAndShowConsentFormIfRequired closes at once.
        val show = classes.theMethod("loadAndShowConsentFormIfRequired") {
            it.isStatic() && it.returnType == "V" && it.strings().containsAll(listOf("is_pub_misconfigured", "consent_status"))
        }
        assertRequiredConsentFormSkipped(show)

        // 2. Its listener is FotMob's own: the one that logs the closed form and then reads the consent state.
        val listener = stockOf(show).instructions().mapNotNull { it.methodRef() }.single { it.definingClass == show.params()[1] }
        val closed = classes.single { it.type == listener.definingClass }.method(listener.name, listener.params())
        assertTrue("Consent form dismissed OK." in closed.strings(), "the listener is another one: ${closed.strings()}")
        assertEquals(stockOf(closed).code(), closed.code(), "the listener changed")

        // 3. One caller, the answer to the consent check, and it is stock: for the privacy row in the settings it loads the
        // form with another call.
        val caller = classes.theMethod("callers") { m ->
            m.instructions().any { it.methodRef()?.let { ref -> ref.definingClass == show.definingClass && ref.name == show.name && ref.params() == show.params() } == true }
        }
        assertTrue(caller.strings().any { it.startsWith("Skipping consent form load with only") }, "the caller is another one: ${caller.strings()}")
        assertEquals(stockOf(caller).code(), caller.code(), "the consent check's answer changed")
    }
}
