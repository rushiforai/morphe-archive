package app.ytvr.patches

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * Every supported `AppTarget` version must carry its per-version anchor branches and id sets.
 * The name-pinned anchors grow one branch per supported version -- the ad-slot accessor pair,
 * the SABR-decision fingerprint, and the seek-bar id set -- and the failure when one is
 * forgotten is a patch run, not a build: measured 2026-12-07, the 1.93.10 target was added and
 * `SponsorBlock` failed on the headset because its seek-bar id set had not been added with it
 * (`Fingerprint(returnType=V, custom)` matched no binder for the new build).
 *
 * The branch naming convention this test pins: a version `X.Y.Z` gets a branch spelled
 * `isXYZ` (digits concatenated, so `1.93.10` -> `is19310`) in each fingerprint that keeps
 * per-version branches, and a `// X.Y.Z (public.xml` comment over its `SeekbarIds` entry. A
 * rename of the convention fails this test, which is the point: fix the test and the map
 * together, never silently.
 */
class PerVersionAnchorsTest {

    private fun read(relative: String): String {
        val fromProject = File(relative)
        val fromRepo = File("patches/$relative")
        val file = when {
            fromProject.isFile -> fromProject
            fromRepo.isFile -> fromRepo
            else -> error("cannot read $relative from ${fromProject.absolutePath} or ${fromRepo.absolutePath}")
        }
        return file.readText()
    }

    /** The supported versions, read the same way `SupportedVersionsPolicyTest` reads them. */
    private fun supportedVersions(constantsKt: String): List<String> {
        val withoutComments = constantsKt.lines()
            .filter { !it.trim().startsWith("//") }
            .joinToString("\n")
        return Regex("""AppTarget\(\s*version\s*=\s*"(\d+\.\d+\.\d+)"""")
            .findAll(withoutComments)
            .map { it.groupValues[1] }
            .toList()
    }

    private fun branchName(version: String): String = "is" + version.replace(".", "")

    @Test
    fun `the supported list is not empty - otherwise the anchors below mean nothing`() {
        val versions = supportedVersions(read("src/main/kotlin/app/ytvr/patches/shared/Constants.kt"))
        assertTrue(versions.isNotEmpty(), "no AppTarget versions parsed from Constants.kt")
    }

    @Test
    fun `every supported version has an ad-slot accessor branch in both accessor fingerprints`() {
        val versions = supportedVersions(read("src/main/kotlin/app/ytvr/patches/shared/Constants.kt"))
        val source = read("src/main/kotlin/app/ytvr/patches/ads/Fingerprints.kt")
        for (version in versions) {
            val branch = branchName(version)
            for (fingerprint in listOf("AdSlotAccessorFingerprint", "AdSlotTypedAccessorFingerprint")) {
                val body = source.substringAfter("object $fingerprint").substringBefore("\nobject ")
                assertTrue(
                    body.contains(branch),
                    "$fingerprint has no $branch branch for supported version $version -- " +
                        "the patch fails loudly at patch time (or matches nothing) on that build; " +
                        "re-derive the accessor pair and add the branch with the target",
                )
            }
        }
    }

    @Test
    fun `the newest supported version has a SABR-decision branch`() {
        val versions = supportedVersions(read("src/main/kotlin/app/ytvr/patches/shared/Constants.kt"))
        val source = read("src/main/kotlin/app/ytvr/patches/shared/ExtensionPatch.kt")
        val body = source
            .substringAfter("platypusDecisionFingerprint = Fingerprint(")
            .substringBefore("\n)")

        // The decision went obfuscated at 1.93.10 (returning the top-level Lpyp;); before that,
        // ONE readable-class branch covers every build back to when R8 kept the class -- so only
        // the NEWEST supported version is guaranteed its own branch here (older versions share
        // their era's shape). When the anchor changes shape again, the new version's branch lands
        // in this fingerprint and this test holds it.
        fun newerThan(left: String, right: String): Boolean {
            val leftParts = left.split('.').map { it.toInt() }
            val rightParts = right.split('.').map { it.toInt() }
            for (index in 0 until maxOf(leftParts.size, rightParts.size)) {
                val a = leftParts.getOrElse(index) { 0 }
                val b = rightParts.getOrElse(index) { 0 }
                if (a != b) {
                    return a > b
                }
            }
            return false
        }
        val newest = versions.reduce { left, right -> if (newerThan(right, left)) right else left }
        val branch = branchName(checkNotNull(newest))
        assertTrue(
            body.contains(branch),
            "platypusDecisionFingerprint has no $branch branch for the newest supported version " +
                "$newest -- the Extension patch fails on that build; add the decision's shape " +
                "with the target",
        )
        // And the era guard, for the inverse risk (measured 2026-12-14: dropping the
        // readable-class branch while 1.92.11 was still supported left that build with no
        // platypus match at all, and the newest-branch assertion above could not see it):
        // while any supported version predates the 1.93.10 obfuscation, the readable-class
        // branch must remain.
        val preObfuscation = versions.filter { version -> newerThan("1.93.10", version) }
        if (preObfuscation.isNotEmpty()) {
            assertTrue(
                body.contains("PlatypusEnablingManager"),
                "supported versions $preObfuscation predate the 1.93.10 obfuscation and match " +
                    "the readable PlatypusEnablingManager class, but the fingerprint no longer " +
                    "names it -- their Extension patch would fail; keep the readable-class " +
                    "branch until the flip drops them",
            )
        }
    }

    @Test
    fun `every supported version has a seek-bar id set`() {
        val versions = supportedVersions(read("src/main/kotlin/app/ytvr/patches/shared/Constants.kt"))
        val source = read("src/main/kotlin/app/ytvr/patches/sponsorblock/SponsorBlockPatch.kt")
        val block = source
            .substringAfter("internal val SEEKBAR_SETS = listOf(")
            .substringBefore("\n)")
        for (version in versions) {
            assertTrue(
                block.contains("// $version (public.xml"),
                "SEEKBAR_SETS has no entry commented for supported version $version -- " +
                    "SponsorBlock fails on that build (measured 2026-12-07: the binder fingerprint " +
                    "matches no ctor without the version's id set); derive the set from the new " +
                    "APK's res/values/public.xml and add it with the target",
            )
        }
    }

    @Test
    fun `no stale seek-bar comment names an unsupported version`() {
        val versions = supportedVersions(read("src/main/kotlin/app/ytvr/patches/shared/Constants.kt"))
        val source = read("src/main/kotlin/app/ytvr/patches/sponsorblock/SponsorBlockPatch.kt")
        val block = source
            .substringAfter("internal val SEEKBAR_SETS = listOf(")
            .substringBefore("\n)")
        val named = Regex("""// (\d+\.\d+\.\d+) \(public\.xml""").findAll(block).map { it.groupValues[1] }.toList()
        for (version in named) {
            assertTrue(
                version in versions,
                "SEEKBAR_SETS carries an id set for $version, which is no longer a supported " +
                    "target -- drop the stale set with the flip (its ids can only ever collide)",
            )
        }
    }
}
