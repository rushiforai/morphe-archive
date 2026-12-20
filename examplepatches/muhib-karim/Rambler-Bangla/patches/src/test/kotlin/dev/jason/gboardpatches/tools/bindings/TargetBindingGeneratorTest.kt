package dev.jason.gboardpatches.tools.bindings

import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.stream.Collectors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TargetBindingGeneratorTest {
    @Test
    fun `failure while backing up second output preserves both originals`() = assertOriginalPairSurvives(failOnMove = 2)

    @Test
    fun `failure while installing second output restores both originals`() = assertOriginalPairSurvives(failOnMove = 4)

    @Test
    fun `failure while restoring original retains identifiable recovery backup`() {
        val (dir, bindings, admission) = setupPair()
        val failure = assertThrows(IOException::class.java) {
            TargetBindingGenerator.writePairAtomically(listOf(bindings to NEW_BINDINGS, admission to NEW_ADMISSION), failingMove { it == 4 || it == 5 })
        }
        assertEquals("Injected move failure #4", failure.message)
        assertEquals(listOf("Injected move failure #5"), failure.suppressed.map { it.message })
        assertEquals(OLD_ADMISSION, Files.readString(admission, StandardCharsets.UTF_8))
        val backups = regularFiles(dir).filter { it.fileName.toString().let { n -> n.startsWith(bindings.fileName.toString()) && n.endsWith(".backup") } }
        assertEquals(1, backups.size)
        assertEquals(OLD_BINDINGS, Files.readString(backups.single(), StandardCharsets.UTF_8))
    }

    private fun assertOriginalPairSurvives(failOnMove: Int) {
        val (dir, bindings, admission) = setupPair()
        assertThrows(IOException::class.java) {
            TargetBindingGenerator.writePairAtomically(listOf(bindings to NEW_BINDINGS, admission to NEW_ADMISSION), failingMove { it == failOnMove })
        }
        assertEquals(OLD_BINDINGS, Files.readString(bindings, StandardCharsets.UTF_8))
        assertEquals(OLD_ADMISSION, Files.readString(admission, StandardCharsets.UTF_8))
        assertEquals(setOf(bindings, admission), regularFiles(dir))
    }

    private fun setupPair(): Triple<Path, Path, Path> = Files.createTempDirectory("gboard-binding-pair").let { dir ->
        Triple(
            dir,
            dir.resolve("GboardVersionBindings.kt").also { Files.writeString(it, OLD_BINDINGS, StandardCharsets.UTF_8) },
            dir.resolve("GboardTargetAdmission.kt").also { Files.writeString(it, OLD_ADMISSION, StandardCharsets.UTF_8) },
        )
    }

    private fun failingMove(shouldFail: (Int) -> Boolean): TargetBindingGenerator.AtomicMove {
        var moves = 0
        return TargetBindingGenerator.AtomicMove { src, dst, opts ->
            if (shouldFail(++moves)) throw IOException("Injected move failure #$moves")
            Files.move(src, dst, *opts)
        }
    }

    private fun regularFiles(dir: Path): Set<Path> = Files.list(dir).use { it.filter(Files::isRegularFile).collect(Collectors.toSet()) }

    private companion object {
        const val OLD_BINDINGS = "old bindings"
        const val OLD_ADMISSION = "old admission"
        const val NEW_BINDINGS = "new bindings"
        const val NEW_ADMISSION = "new admission"
    }
}
