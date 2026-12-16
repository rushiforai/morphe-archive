// patches/src/test/kotlin/me/toidicakhia/patches/w3schools/SourceSyncTest.kt
package me.toidicakhia.patches.w3schools

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SourceSyncTest {
    @Test
    fun `patch files, AkiraRuntime keys, rule ownerPatch tags, and copy stay 1-to-1 in sync`() {
        val repoRoot = locateRepoRoot()
        assertNotNull(repoRoot, "Could not locate repository root from user.dir=${System.getProperty("user.dir")}")

        val srcRoot = File(repoRoot, "patches/src/main/kotlin/me/toidicakhia/patches/w3schools")
        val ktFiles = srcRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.sortedBy { it.path }.toList()

        // 1. Every named user-facing patch on disk matches W3SchoolsPatchesTest.allPatches 1:1.
        val patchNameConstRegex = Regex("""private const val PATCH_NAME\s*=\s*"([^"]+)"""")
        val namedPatchRegex = Regex(
            """(?:bytecodePatch|resourcePatch|rawResourcePatch)\(\s*name\s*=\s*(?:"([^"]+)"|(PATCH_NAME))""",
            RegexOption.DOT_MATCHES_ALL,
        )

        val diskNamedPatchNames = mutableSetOf<String>()
        for (file in ktFiles) {
            val text = file.readText()
            val patchNameConst = patchNameConstRegex.find(text)?.groupValues?.get(1)
            for (m in namedPatchRegex.findAll(text)) {
                val literal = m.groupValues[1]
                val resolved = literal.ifEmpty {
                    requireNotNull(patchNameConst) { "File ${file.name} uses PATCH_NAME without private const val PATCH_NAME" }
                }
                assertTrue(diskNamedPatchNames.add(resolved), "Duplicate patch name '$resolved' in ${file.name}")
            }
        }

        val testedPatchNames = W3SchoolsPatchesTest.allPatches.mapNotNull { it.name }.toSet()
        assertEquals(
            diskNamedPatchNames,
            testedPatchNames,
            "Named user-facing patches on disk must match W3SchoolsPatchesTest.allPatches 1:1.",
        )

        // 2. AkiraRuntime KEY_* and SUBKEY_* constants match allToggleSpecs 1:1 with zero collisions.
        val runtimeSrc = File(srcRoot, "shared/AkiraRuntime.kt").readText()
        val runtimeKeys = Regex("""const val KEY_\w+\s*=\s*"([^"]+)"""")
            .findAll(runtimeSrc)
            .map { it.groupValues[1] }
            .toSet()
        val runtimeSubKeys = Regex("""const val SUBKEY_\w+\s*=\s*"([^"]+)"""")
            .findAll(runtimeSrc)
            .map { it.groupValues[1] }
            .toSet()

        val specKeys = W3SchoolsPatchesTest.allToggleSpecs.map { it.key }.toSet()
        val specSubKeys = W3SchoolsPatchesTest.allToggleSpecs.flatMap { it.subOptions }.map { it.key }.toSet()

        assertEquals(runtimeKeys, specKeys, "AkiraRuntime.KEY_* constants must match allToggleSpecs 1:1.")
        assertEquals(runtimeSubKeys, specSubKeys, "AkiraRuntime.SUBKEY_* constants must match subOptions 1:1.")
        assertTrue(
            (runtimeKeys intersect runtimeSubKeys).isEmpty(),
            "KEY_* and SUBKEY_* constants must not overlap.",
        )

        // 3. Every JsChunkWorkspace.registerRules / registerPostProcessor call provides a valid ownerPatch name.
        val allRuleRegRegex = Regex("""JsChunkWorkspace\.registerRules\(""")
        val ownedRuleRegRegex = Regex(
            """JsChunkWorkspace\.registerRules\(\s*(?:"([^"]+)"|(PATCH_NAME))\s*,""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val allPostRegRegex = Regex("""JsChunkWorkspace\.registerPostProcessor\(""")
        val ownedPostRegRegex = Regex(
            """JsChunkWorkspace\.registerPostProcessor\(\s*(?:"([^"]+)"|(PATCH_NAME))\s*,""",
            RegexOption.DOT_MATCHES_ALL,
        )

        for (file in ktFiles.filter { it.name != "JsChunkEngine.kt" }) {
            val text = file.readText()
            val patchNameConst = patchNameConstRegex.find(text)?.groupValues?.get(1)

            val ruleTotal = allRuleRegRegex.findAll(text).count()
            val ruleOwned = ownedRuleRegRegex.findAll(text).toList()
            assertEquals(ruleTotal, ruleOwned.size, "Every registerRules call in ${file.name} must pass ownerPatch.")
            for (m in ruleOwned) {
                val owner = m.groupValues[1].ifEmpty { requireNotNull(patchNameConst) }
                assertTrue(
                    owner in diskNamedPatchNames,
                    "registerRules ownerPatch '$owner' in ${file.name} does not match any declared user-facing patch.",
                )
            }

            val postTotal = allPostRegRegex.findAll(text).count()
            val postOwned = ownedPostRegRegex.findAll(text).toList()
            assertEquals(postTotal, postOwned.size, "Every registerPostProcessor call in ${file.name} must pass ownerPatch.")
            for (m in postOwned) {
                val owner = m.groupValues[1].ifEmpty { requireNotNull(patchNameConst) }
                assertTrue(
                    owner in diskNamedPatchNames,
                    "registerPostProcessor ownerPatch '$owner' in ${file.name} does not match any declared user-facing patch.",
                )
            }
        }

        // 4. Zero leftover "Akira patches" copy in user-facing patch names, descriptions, or options.
        for (patch in W3SchoolsPatchesTest.allPatches) {
            val patchName = patch.name.orEmpty()
            assertFalse(
                patchName.contains("akira patches", ignoreCase = true),
                "Patch name '$patchName' still mentions Akira patches.",
            )
            assertFalse(
                patch.description.orEmpty().contains("akira patches", ignoreCase = true),
                "Patch '$patchName' description still mentions Akira patches.",
            )
            for (opt in patch.options.values) {
                assertFalse(
                    opt.title.orEmpty().contains("akira patches", ignoreCase = true),
                    "Patch '$patchName' option '${opt.key}' title still mentions Akira patches.",
                )
                assertFalse(
                    opt.description.orEmpty().contains("akira patches", ignoreCase = true),
                    "Patch '$patchName' option '${opt.key}' description still mentions Akira patches.",
                )
            }
        }

        // 5. Repo metadata, app icon, and README anchor exist for W3Schools.
        assertTrue(
            File(repoRoot, ".github/assets/apps/com.w3schools.app.prod.png").isFile,
            "Missing W3Schools app icon under .github/assets/apps/",
        )
        assertTrue(
            File(repoRoot, ".github/scripts/generate_patches_md.py").readText().contains(".github/assets/apps/{pkg}.png"),
            "generate_patches_md.py must auto-discover app icons under .github/assets/apps/",
        )
        assertTrue(
            File(repoRoot, "README.md").readText().contains("docs/PATCHES.md#w3schools-comw3schoolsappprod"),
            "Missing W3Schools anchor in README.md",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null &&
                File(dir, "patches/src/main/kotlin/me/toidicakhia/patches/w3schools").isDirectory
            ) {
                return dir
            }
            dir = dir?.parentFile
        }
        return null
    }
}
