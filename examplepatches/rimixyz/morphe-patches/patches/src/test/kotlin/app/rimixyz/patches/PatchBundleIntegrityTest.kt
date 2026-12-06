package app.rimixyz.patches

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromJar
import app.rimixyz.patches.shared.Constants
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import util.readBundleVersion
import util.resolvePatchBundle
import java.io.File
import java.lang.reflect.Modifier
import java.util.jar.JarFile

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PatchBundleIntegrityTest {

    private lateinit var bundleFile: File
    private lateinit var loadedPatches: Set<Patch>
    private lateinit var expectedVersion: String

    @BeforeAll
    fun loadBuiltBundle() {
        val libsDir = File(
            System.getProperty("morphe.patches.libsDir")
                ?: error("System property 'morphe.patches.libsDir' not set")
        )
        expectedVersion = System.getProperty("morphe.patches.version")
            ?.takeIf(String::isNotBlank)
            ?: error("System property 'morphe.patches.version' not set")

        bundleFile = resolvePatchBundle(libsDir, expectedVersion)
        loadedPatches = loadPatchesFromJar(setOf(bundleFile))
    }

    @Test
    fun `bundle manifest declares required Morphe metadata`() {
        assertEquals(expectedVersion, readBundleVersion(bundleFile))

        JarFile(bundleFile).use { jar ->
            val attrs = requireNotNull(jar.manifest?.mainAttributes) {
                "Bundle ${bundleFile.name} is missing META-INF/MANIFEST.MF"
            }
            val requiredAttributes = listOf(
                "Name",
                "Description",
                "Version",
                "Source",
                "Author",
                "License",
                "Patcher-Version",
            )
            for (attr in requiredAttributes) {
                val value = attrs.getValue(attr)
                assertFalse(value.isNullOrBlank(), "Manifest attribute '$attr' must not be blank")
            }
        }
    }

    @Test
    fun `all patches load with valid names descriptions and unique scoped identities`() {
        assertTrue(loadedPatches.isNotEmpty(), "Built .mpp bundle must expose at least one patch")

        val seenScopedNames = mutableSetOf<Pair<String, String>>()
        for (patch in loadedPatches) {
            val name = patch.name
            assertFalse(name.isNullOrBlank(), "Patch must declare a non-blank name: $patch")
            assertFalse(
                patch.description.isNullOrBlank(),
                "Patch '$name' must declare a non-blank description"
            )

            val compatList = patch.compatibility
            if (compatList == null) {
                assertFalse(
                    patch.default,
                    "Universal patch '$name' must default to false to avoid auto-applying to every app"
                )
                assertTrue(
                    seenScopedNames.add("<universal>" to name!!),
                    "Duplicate universal patch name: '$name'"
                )
            } else {
                assertTrue(
                    compatList.isNotEmpty(),
                    "Patch '$name' must not declare an empty compatibility list (omit compatibleWith for universal)"
                )
                for (compat in compatList) {
                    val pkg = requireNotNull(compat.packageName) {
                        "Patch '$name' has a Compatibility entry without packageName"
                    }
                    assertTrue(
                        seenScopedNames.add(pkg to name!!),
                        "Duplicate patch name '$name' for package '$pkg'"
                    )
                }
            }
        }
    }

    @Test
    fun `all patch options declare valid metadata and defaults`() {
        for (patch in loadedPatches) {
            for (option in patch.options.values) {
                assertFalse(
                    option.key.isBlank(),
                    "Patch '${patch.name}' has an option with blank key"
                )
                assertFalse(
                    option.title.isNullOrBlank(),
                    "Option '${option.key}' on patch '${patch.name}' must declare a non-blank title"
                )
                assertFalse(
                    option.description.isNullOrBlank(),
                    "Option '${option.key}' on patch '${patch.name}' must declare a non-blank description"
                )

                val presets = option.values
                if (presets != null && option.default != null) {
                    assertTrue(
                        option.default in presets.values,
                        "Option '${option.key}' default '${option.default}' should match one of its preset values ${presets.values}"
                    )
                }
            }
        }
    }

    @Test
    fun `all Compatibility entries declare valid Android package metadata targets and signatures`() {
        val packageRegex = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
        val sha256Regex = Regex("^[0-9a-fA-F]{64}$")

        val allCompatibilities = loadedPatches
            .flatMap { it.compatibility.orEmpty() }
            .distinct()

        assertTrue(allCompatibilities.isNotEmpty(), "Expected app-specific patches with Compatibility entries")

        for (compat in allCompatibilities) {
            val pkg = compat.packageName
            assertNotNull(pkg, "Compatibility '${compat.name}' must declare packageName")
            assertTrue(
                packageRegex.matches(pkg!!),
                "Compatibility '${compat.name}' has invalid Android packageName '$pkg'"
            )
            assertFalse(
                compat.name.isNullOrBlank(),
                "Compatibility for '$pkg' must declare a non-blank human-readable name"
            )
            assertNotNull(
                compat.apkFileType,
                "Compatibility '${compat.name}' must declare apkFileType"
            )

            val iconColor = compat.appIconColor
            assertNotNull(iconColor, "Compatibility '${compat.name}' must declare appIconColor")
            assertTrue(
                iconColor!! in 0x000000..0xFFFFFF,
                "Compatibility '${compat.name}' appIconColor ${Integer.toHexString(iconColor)} out of 24-bit RGB range"
            )

            compat.signatures?.let { sigs ->
                assertTrue(sigs.isNotEmpty(), "Compatibility '${compat.name}' must not declare an empty signatures set")
                for (sig in sigs) {
                    assertTrue(
                        sha256Regex.matches(sig),
                        "Compatibility '${compat.name}' has invalid SHA-256 signature '$sig'"
                    )
                }
            }

            assertTrue(
                compat.targets.isNotEmpty(),
                "Compatibility '${compat.name}' must declare at least one AppTarget"
            )
            for (target in compat.targets) {
                assertFalse(
                    target.version.isNullOrBlank(),
                    "Compatibility '${compat.name}' has an AppTarget with blank version"
                )
                target.versionCodes?.let { codes ->
                    assertTrue(
                        codes.isNotEmpty(),
                        "Compatibility '${compat.name}' target '${target.version}' has empty versionCodes map"
                    )
                    for ((abi, code) in codes) {
                        assertTrue(
                            code > 0,
                            "Compatibility '${compat.name}' target '${target.version}' has non-positive versionCode $code for $abi"
                        )
                    }
                }
                target.minSdk?.let { sdk ->
                    assertTrue(
                        sdk >= 21,
                        "Compatibility '${compat.name}' target '${target.version}' has suspicious minSdk $sdk"
                    )
                }
            }
        }

        // Multiple Compatibility definitions targeting the same package (e.g. stable + experimental)
        // must keep app identity and certificate pinning consistent.
        allCompatibilities.groupBy { it.packageName }.forEach { (pkg, entries) ->
            assertEquals(
                1,
                entries.map { it.name }.distinct().size,
                "Inconsistent app names for package '$pkg': ${entries.map { it.name }}"
            )
            assertEquals(
                1,
                entries.map { it.apkFileType }.distinct().size,
                "Inconsistent apkFileType for package '$pkg': ${entries.map { it.apkFileType }}"
            )
            assertEquals(
                1,
                entries.map { it.appIconColor }.distinct().size,
                "Inconsistent appIconColor for package '$pkg'"
            )
            assertEquals(
                1,
                entries.map { it.signatures }.distinct().size,
                "Inconsistent signatures for package '$pkg'"
            )
        }
    }

    @Test
    fun `every Compatibility constant in Constants is referenced by at least one loaded patch`() {
        val declaredConstants = Constants::class.java.declaredFields
            .filter { Modifier.isStatic(it.modifiers) && Compatibility::class.java.isAssignableFrom(it.type) }
            .associate { field ->
                field.isAccessible = true
                field.name to (field.get(null) as Compatibility)
            }

        assertTrue(declaredConstants.isNotEmpty(), "Expected Compatibility constants in Constants")

        val usedCompatibilities = loadedPatches
            .flatMap { it.compatibility.orEmpty() }
            .toSet()

        val orphaned = declaredConstants.filterValues { it !in usedCompatibilities }.keys
        assertTrue(
            orphaned.isEmpty(),
            "Orphaned Compatibility constants in Constants (unused by any loaded patch): $orphaned"
        )
    }

    @Test
    fun `patch dependency graph is acyclic`() {
        val visiting = mutableSetOf<Patch>()
        val visited = mutableSetOf<Patch>()

        fun dfs(patch: Patch, trail: List<String>) {
            if (patch in visited) return
            val label = patch.name ?: patch.toString()
            assertTrue(
                visiting.add(patch),
                "Cyclic patch dependency detected: ${(trail + label).joinToString(" -> ")}"
            )
            for (dep in patch.dependencies) {
                dfs(dep, trail + label)
            }
            visiting.remove(patch)
            visited.add(patch)
        }

        for (patch in loadedPatches) {
            dfs(patch, emptyList())
        }
    }

    @Test
    fun `bundled extensions and embedded DEX resources exist and have valid DEX headers`() {
        val dexMagic = byteArrayOf('d'.code.toByte(), 'e'.code.toByte(), 'x'.code.toByte(), '\n'.code.toByte())
        val requiredDexEntries = listOf(
            "extensions/extension.mpe",
            "extensions/poco-launcher.mpe",
            "app/rimixyz/patches/habitnow/pairip-extension.dex",
        )

        JarFile(bundleFile).use { jar ->
            val allExtensionEntries = jar.entries().asSequence()
                .filter { !it.isDirectory && (it.name.startsWith("extensions/") && it.name.endsWith(".mpe")) }
                .map { it.name }
                .toSet()

            for (entryName in requiredDexEntries + allExtensionEntries) {
                val entry = jar.getJarEntry(entryName)
                assertNotNull(entry, "Expected '$entryName' to be bundled inside ${bundleFile.name}")
                val header = jar.getInputStream(entry).use { it.readNBytes(8) }
                assertTrue(
                    header.size >= 4 && header.copyOfRange(0, 4).contentEquals(dexMagic),
                    "Entry '$entryName' in ${bundleFile.name} does not start with a valid DEX header"
                )
            }
        }
    }
}
