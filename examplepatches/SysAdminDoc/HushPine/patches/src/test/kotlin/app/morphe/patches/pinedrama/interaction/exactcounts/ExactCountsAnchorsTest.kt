package app.morphe.patches.pinedrama.interaction.exactcounts

import app.morphe.Fixtures
import app.morphe.takes
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The count formatters Show exact counts answers first in, held to every PineDrama build the
 * bundle declares: as many of each kind as the patch accepts, none matched by both
 * fingerprints, and each with the long in two registers a plain invoke-static can name and a
 * local below them for the answer.
 */
class ExactCountsAnchorsTest {
    @Test
    fun `the count formatters and the compact ones resolve on each declared build`() {
        Fixtures.forEachDeclared { apk ->
            val classes = HashMap<String, ClassDef>()
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            for (entry in container.dexEntryNames) {
                for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
            }
            val version = Fixtures.versionOf(apk)
            fun matches(fingerprint: app.morphe.patcher.Fingerprint) = classes.values.flatMap { classDef ->
                classDef.methods.filter { fingerprint.takes(it, classDef) }
            }

            val formatters = matches(CountFormatterFingerprint)
            val names = formatters.map { "${it.definingClass}->${it.name}" }
            assertTrue("$version: ${formatters.size} count formatters $names", formatters.size in COUNT_FORMATTERS)
            val compact = matches(CompactCountFormatterFingerprint)
            val compactNames = compact.map { "${it.definingClass}->${it.name}" }
            assertTrue("$version: ${compact.size} compact count formatters $compactNames", compact.size in COMPACT_COUNT_FORMATTERS)
            assertTrue("$version: no formatter is hooked twice", names.intersect(compactNames.toSet()).isEmpty())

            (formatters + compact).forEach { method ->
                val registers = method.implementation!!.registerCount
                assertTrue("$version: ${method.definingClass} keeps the long in v${registers - 2} and v${registers - 1}",
                    registers in 3..16)
            }
        }
    }

    @Test
    fun `the patch answers from the extension and registers its row`() {
        val root = File("src/main/kotlin").takeIf { it.isDirectory } ?: File("patches/src/main/kotlin")
        val source = File(root, "app/morphe/patches/pinedrama/interaction/exactcounts/ExactCountsPatch.kt").readText()
        listOf(
            "Lapp/morphe/extension/pinedrama/feed/ExactCounts;",
            "EXACT_COUNTS_DESCRIPTOR->format(J)Ljava/lang/String;",
            "SettingsStatus;->enableExactCounts()V",
        ).forEach { call -> assertTrue("ExactCountsPatch.kt calls $call", call in source) }
    }
}
