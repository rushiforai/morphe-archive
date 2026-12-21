/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Adapted for PDB's bundle layout and catalogue version format.
 */
package util

import app.morphe.patcher.patch.loadPatchesFromJar
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.jar.JarFile

/** Independent checks for an on-disk MPP. This never builds or repairs an artifact. */
object BundleVerifier {
    private val DEX_PAYLOADS = listOf("extensions/extension.mpe")
    private const val PATCH_CLASSES_MANIFEST = "META-INF/morphe/patch-classes"

    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size == 4) {
            "Expected: <bundle.mpp> <patches-list.json> <version> <expected-sha256>"
        }
        val bundle = File(args[0])
        val patchList = File(args[1])
        val expectedVersion = args[2]
        val expectedDigest = args[3].lowercase()

        require(bundle.isFile) { "Bundle not found: $bundle" }
        require(patchList.isFile) { "Patch list not found: $patchList" }
        require(expectedDigest.matches(Regex("[0-9a-f]{64}"))) {
            "Expected SHA-256 must be 64 lowercase hexadecimal characters"
        }

        JarFile(bundle).use { jar ->
            requireClassDexPayloads(jar)
            requireDexEntries(jar, DEX_PAYLOADS)
            requirePatchClasses(jar)
            require(jar.manifest.mainAttributes.getValue("Version") == expectedVersion) {
                "Bundle version does not match $expectedVersion"
            }
        }

        val actualDigest = MessageDigest.getInstance("SHA-256").digest(bundle.readBytes())
            .joinToString("") { "%02x".format(it) }
        require(actualDigest == expectedDigest) {
            "Bundle SHA-256 differs from the independently recorded build output"
        }

        val metadata = patchList.reader().use { JsonParser.parseReader(it).asJsonObject }
        val bundledNames = loadPatchesFromJar(setOf(bundle)).map {
            requireNotNull(it.name) { "A bundled patch has no name" }
        }
        requireCatalogue(metadata, bundledNames, expectedVersion)

        println("Verified ${bundle.name}: ${bundledNames.size} patches, payloads, catalogue and SHA-256")
    }

    /**
     * Morphe Manager imports the bundle through its root classes*.dex payload. The
     * extension DEX alone is not enough; a jar-only or incremental MPP without
     * classes.dex is rejected by the Manager even if the patch classes and extension
     * payload verify. Require at least one valid root classes*.dex entry.
     */
    fun requireClassDexPayloads(jar: JarFile): List<String> {
        val names = jar.entries().asSequence()
            .filter { !it.isDirectory && Regex("^classes[0-9]*\\.dex$").matches(it.name) }
            .map { it.name }
            .sorted()
            .toList()
        require(names.isNotEmpty()) { "Bundle is missing its root classes.dex patch payload" }
        requireDexEntries(jar, names)
        return names
    }

    /** Every required payload exists, starts with a DEX header and declares classes. */
    fun requireDexEntries(jar: JarFile, names: List<String>) {
        names.forEach { name ->
            val entry = requireNotNull(jar.getJarEntry(name)) { "Bundle is missing $name" }
            require(entry.size > 0) { "Bundle entry is empty: $name" }
            jar.getInputStream(entry).use { stream ->
                val header = stream.readNBytes(100)
                require(
                    header.size == 100 &&
                        header.copyOfRange(0, 4).contentEquals(byteArrayOf(100, 101, 120, 10)),
                ) { "Bundle entry is not a DEX file: $name" }
                val classDefinitions = ByteBuffer.wrap(header, 96, 4)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .int
                require(classDefinitions > 0) { "Bundle DEX has no classes: $name" }
            }
        }
    }

    /**
     * Patcher 2.9+ ships JVM classes plus a payload manifest; Desktop dexes them at apply time.
     * Require a versioned manifest and at least one actual class entry.
     */
    fun requirePatchClasses(jar: JarFile) {
        val entry = requireNotNull(jar.getJarEntry(PATCH_CLASSES_MANIFEST)) {
            "Bundle is missing $PATCH_CLASSES_MANIFEST"
        }
        require(entry.size > 0) { "Bundle entry is empty: $PATCH_CLASSES_MANIFEST" }
        val lines = jar.getInputStream(entry).bufferedReader().readLines()
        require(lines.firstOrNull() == "version=1") {
            "Unsupported patch-classes manifest: ${lines.firstOrNull()}"
        }
        val classNames = lines.drop(1).filter { it.isNotBlank() && !it.startsWith("max-class-file-version=") }
        require(classNames.isNotEmpty()) { "Patch-classes manifest lists no classes" }
        val hasClassEntry = jar.entries().asSequence().any {
            !it.isDirectory && it.name.endsWith(".class")
        }
        require(hasClassEntry) { "Bundle contains no patch class files" }
    }

    /** Metadata version and its patch-name multiset must match the actual bundle. */
    fun requireCatalogue(metadata: JsonObject, bundledNames: List<String>, expectedVersion: String) {
        require(metadata["version"].asString == expectedVersion) {
            "Patch list version is stale: expected $expectedVersion"
        }
        val listed = metadata.getAsJsonArray("patches").map { it.asJsonObject["name"].asString }
        require(listed.isNotEmpty()) { "Patch list is empty" }

        // PDB deliberately reuses names such as "Remove ads" for different host apps. Compare
        // patch instances by name count, not Hush's globally-unique-name rule.
        val expectedCounts = listed.groupingBy { it }.eachCount()
        val actualCounts = bundledNames.groupingBy { it }.eachCount()
        require(actualCounts == expectedCounts) {
            "Patch list mismatch: expected=$expectedCounts, actual=$actualCounts"
        }
    }
}
