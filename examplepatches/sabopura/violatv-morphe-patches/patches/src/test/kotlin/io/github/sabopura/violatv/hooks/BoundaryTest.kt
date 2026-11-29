package io.github.sabopura.violatv.hooks

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Gate G1: only the hook layer changes the app's code. Everything else describes hooks and lets the
 * layer inject them, so every injection passes the same checks and lands in the ledger.
 */
class BoundaryTest {
    private val forbidden = listOf(
        "InstructionExtensions", "addInstruction", "replaceInstruction", "removeInstruction",
        "addFreeRegisters", "cloneMutable", "addInstructionsAtControlFlowLabel", "MutableMethodImplementation",
    )

    @Test
    fun `no code outside the hook layer edits instructions`() {
        val sources = File("src/main/kotlin")
        val layer = File(sources, "io/github/sabopura/violatv/hooks")
        assertTrue(layer.isDirectory, "run from the patches project")
        val offenders = sources.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.startsWith(layer) }
            .flatMap { file ->
                file.readLines().withIndex().flatMap { (n, line) ->
                    forbidden.filter { it in line }.map { "${file.relativeTo(sources)}:${n + 1} uses $it" }
                }
            }
            .toList()
        assertEquals(emptyList(), offenders)
    }
}
