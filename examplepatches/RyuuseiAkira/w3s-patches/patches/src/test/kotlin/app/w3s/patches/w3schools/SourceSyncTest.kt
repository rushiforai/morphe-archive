// patches/src/test/kotlin/app/w3s/patches/w3schools/SourceSyncTest.kt
package app.w3s.patches.w3schools

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SourceSyncTest {
    @Test
    fun `patch files, AkiraRuntime keys, rule ownerPatch tags, and docs stay 1-to-1 in sync`() {
        val repoRoot = locateRepoRoot()
        assertNotNull(repoRoot, "Could not locate repository root from user.dir=${System.getProperty("user.dir")}")

        val srcRoot = File(repoRoot, "patches/src/main/kotlin/app/w3s/patches/w3schools")
        val ktFiles = srcRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.sortedBy { it.path }.toList()

        // 1. Every named user-facing patch on disk matches W3SchoolsPatchesTest.allPatches 1:1.
        val patchNameConstRegex = Regex("""private const val PATCH_NAME\s*=\s*"([^"]+)"""")
        val namedPatchRegex = Regex("""patch\(\s*name\s*=\s*(?:"([^"]+)"|(PATCH_NAME))""", RegexOption.DOT_MATCHES_ALL)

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
        val ownedRuleRegRegex = Regex("""JsChunkWorkspace\.registerRules\(\s*(?:"([^"]+)"|(PATCH_NAME))\s*,""", RegexOption.DOT_MATCHES_ALL)
        val allPostRegRegex = Regex("""JsChunkWorkspace\.registerPostProcessor\(""")
        val ownedPostRegRegex = Regex("""JsChunkWorkspace\.registerPostProcessor\(\s*(?:"([^"]+)"|(PATCH_NAME))\s*,""", RegexOption.DOT_MATCHES_ALL)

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

        // 4. Every user-facing patch appears in docs/README.md and every relative markdown link resolves on disk.
        val docsReadme = File(repoRoot, "docs/README.md")
        val docsReadmeText = docsReadme.readText()
        for (patchName in diskNamedPatchNames) {
            assertTrue(
                docsReadmeText.contains("**$patchName**"),
                "Patch '$patchName' is missing from docs/README.md Patch Matrix.",
            )
        }

        val markdownFiles = buildList {
            add(File(repoRoot, "README.md"))
            File(repoRoot, "docs").listFiles { f -> f.isFile && f.extension == "md" }
                ?.sortedBy { it.name }
                ?.let { addAll(it) }
        }
        val mdLinkRegex = Regex("""\[[^\]]+]\(([^)#]+)(?:#[^)]+)?\)""")
        for (md in markdownFiles) {
            val mdText = md.readText()
            for (m in mdLinkRegex.findAll(mdText)) {
                val rawLink = m.groupValues[1].trim()
                if (rawLink.isEmpty() ||
                    rawLink.startsWith("http://") ||
                    rawLink.startsWith("https://") ||
                    rawLink.startsWith("mailto:")
                ) {
                    continue
                }
                val resolved = File(md.parentFile, rawLink).canonicalFile
                assertTrue(
                    resolved.exists(),
                    "Broken relative markdown link in ${md.name}: '$rawLink' -> ${resolved.path}",
                )
            }
        }
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null &&
                File(dir, "patches/src/main/kotlin").isDirectory &&
                File(dir, "docs/README.md").isFile
            ) {
                return dir
            }
            dir = dir?.parentFile
        }
        return null
    }
}
