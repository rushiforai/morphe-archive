import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.template.patches.all.versioncode.changeVersionCodePatch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

// The universal "Change version code" patch on one held fixture (Action Launcher, small and
// already used by ActionLauncherSmokeTest): the decoded manifest's versionCode becomes
// Int.MAX_VALUE and versionName stays the stock one.
class ChangeVersionCodeSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Change version code is not offered for a mounted install and stays opt-in elsewhere`() {
        val availability = changeVersionCodePatch.availability ?: error("no availability rule")
        InstallerType.entries.forEach { installer ->
            ApkArchitecture.entries.forEach { architecture ->
                val expected = if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
                assertEquals(expected, availability.resolve(installer, architecture), "$installer / $architecture")
            }
        }
    }

    @Test
    fun `Change version code raises the manifest version code`() {
        val root = repoRoot()
        val apk = File(root, "apks/actionlauncher/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = "com.actionlauncher.playstore",
            version = "53.0",
            patchNames = setOf("Change version code"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            filterByCompatibility = false,
            expectDex = false, // a manifest-only patch changes no class
        )

        val manifestFile = workDir.walkTopDown()
            .filter { it.name == "AndroidManifest.xml" && it.readText().contains("com.actionlauncher.playstore") }
            .firstOrNull() ?: error("no decoded AndroidManifest.xml under $workDir")
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifestFile).documentElement
        check(manifest.getAttribute("android:versionCode") == Int.MAX_VALUE.toString()) {
            "versionCode is '${manifest.getAttribute("android:versionCode")}'"
        }
        check(manifest.getAttribute("android:versionName") == "53.0") {
            "versionName changed to '${manifest.getAttribute("android:versionName")}'"
        }
    }
}
