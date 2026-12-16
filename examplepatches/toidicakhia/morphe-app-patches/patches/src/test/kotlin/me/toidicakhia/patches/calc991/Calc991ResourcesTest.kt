package me.toidicakhia.patches.calc991

import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.io.File
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class Calc991ResourcesTest {
    private val helperCandidates = listOf(
        File("../extensions/extension/src/main/java/me/toidicakhia/extension/calc991/Calc991Helper.java"),
        File("extensions/extension/src/main/java/me/toidicakhia/extension/calc991/Calc991Helper.java")
    )

    @Test
    fun `vm-strings tsv has valid rows, base64 payloads, and unique class-field keys`() {
        val stream = javaClass.getResourceAsStream("/calc991/vm-strings.tsv")
        assertNotNull(stream, "Missing /calc991/vm-strings.tsv resource")

        val decoder = Base64.getDecoder()
        val seenKeys = mutableSetOf<Pair<String, String>>()
        var rowCount = 0

        stream.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.forEachIndexed { index, rawLine ->
                if (rawLine.isBlank()) return@forEachIndexed
                rowCount++
                val parts = rawLine.split('\t')
                assertEquals(
                    3,
                    parts.size,
                    "Expected 3 tab-separated columns at line ${index + 1}: $rawLine"
                )
                val type = parts[0]
                val field = parts[1]
                val encoded = parts[2]
                assertTrue(type.isNotBlank(), "Blank class descriptor at line ${index + 1}")
                assertTrue(field.isNotBlank(), "Blank field name at line ${index + 1}")
                assertTrue(
                    seenKeys.add(type to field),
                    "Duplicate (class, field) key ($type, $field) at line ${index + 1}"
                )
                decoder.decode(encoded)
            }
        }

        assertTrue(rowCount > 0, "Expected non-empty /calc991/vm-strings.tsv")
    }

    @Test
    fun `vm-bridge dex loads cleanly and defines every bridge class from Calc991Helper`() {
        val helperFile = helperCandidates.firstOrNull { it.isFile }
        assertNotNull(
            helperFile,
            "Could not locate Calc991Helper.java from ${File(".").absolutePath}"
        )

        val helperSource = helperFile.readText(Charsets.UTF_8)
        val bindPattern = Regex("""bind\(\s*loader\s*,\s*[^,]+,\s*"[^"]+"\s*,\s*"([^"]+)"""")
        val referencedBridgeClasses = bindPattern.findAll(helperSource)
            .map { it.groupValues[1] }
            .toSet()

        assertEquals(
            16,
            referencedBridgeClasses.size,
            "Expected 16 bridge classes in Calc991Helper.java, found: $referencedBridgeClasses"
        )

        val dexStream = javaClass.getResourceAsStream("/calc991/vm-bridge.dex")
        assertNotNull(dexStream, "Missing /calc991/vm-bridge.dex resource")

        val dexFile = dexStream.buffered().use { buffered ->
            DexBackedDexFile.fromInputStream(null, buffered)
        }
        val definedTypes = dexFile.classes.mapTo(mutableSetOf()) { it.type }

        val missingClasses = referencedBridgeClasses.filter { binaryName ->
            val descriptor = "L${binaryName.replace('.', '/')};"
            descriptor !in definedTypes
        }
        assertTrue(
            missingClasses.isEmpty(),
            "Bridge classes referenced by Calc991Helper.java missing from /calc991/vm-bridge.dex: $missingClasses"
        )
    }
}
