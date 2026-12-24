package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class SpecSelectionTest {
    private val portable = SpecRegistration(
        "portable", "dev.example.reader", "release", SpecMode.PORTABLE, setOf("1", "2"), "portable payload",
    )
    private val pinned = portable.copy(
        id = "pinned", mode = SpecMode.PINNED, knownVersions = setOf("1"), payload = "pinned payload",
    )

    @Test
    fun `known pinned takes precedence and remaining known portable versions are verified`() {
        for (registrations in listOf(listOf(pinned, portable), listOf(portable, pinned))) {
            val registry = SpecRegistry(registrations)
            assertEquals(SpecSelection(pinned, SelectionStatus.KNOWN_PINNED, true),
                registry.select("dev.example.reader", "release", "1"))
            assertEquals(SpecSelection(portable, SelectionStatus.KNOWN_PORTABLE, true),
                registry.select("dev.example.reader", "release", "2"))
        }
    }

    @Test
    fun `unknown portable version requires explicit opt in`() {
        for (spec in listOf(portable, portable.copy(knownVersions = emptySet()))) {
            val registry = SpecRegistry(listOf(spec))
            reject(DiagnosticCode.SELECTION_UNVERIFIED) { registry.select("dev.example.reader", "release", "3") }
            assertEquals(SpecSelection(spec, SelectionStatus.UNVERIFIED_PORTABLE, false),
                registry.select("dev.example.reader", "release", "3", allowUnverifiedVersion = true))
        }
    }

    @Test
    fun `selection does not cross identities or use a pinned spec for unknown versions`() {
        val registry = SpecRegistry(listOf(pinned))
        for ((packageName, policy, version) in listOf(
            Triple("dev.example.other", "release", "1"), Triple("dev.example.reader", "other", "1"),
            Triple("dev.example.reader", "release", "2"),
        )) {
            reject(DiagnosticCode.SELECTION_NONE) {
                registry.select(packageName, policy, version, allowUnverifiedVersion = true)
            }
        }
    }

    @Test
    fun `duplicate ownership and duplicate registration ids reject at construction`() {
        for (registrations in listOf(
            listOf(portable, portable.copy(id = "other", knownVersions = setOf("3"))),
            listOf(pinned, pinned.copy(id = "other", knownVersions = setOf("1", "3"))),
            listOf(portable, pinned.copy(id = "portable")),
        )) {
            for (order in listOf(registrations, registrations.reversed())) {
                reject(DiagnosticCode.SELECTION_DUPLICATE) { SpecRegistry(order) }
            }
        }
    }

    @Test
    fun `invalid registrations reject at construction`() {
        for (spec in listOf(
            portable.copy(id = " "), portable.copy(packageName = ""), portable.copy(signerPolicyId = " "),
            portable.copy(knownVersions = setOf(" ")), pinned.copy(knownVersions = emptySet()),
        )) {
            val diagnostic = reject(DiagnosticCode.INVALID_VALUE) { SpecRegistry(listOf(spec)) }
            assertEquals("spec registration", diagnostic.detail)
        }
    }

    @Test
    fun `field validation precedes duplicate checks regardless of registration order`() {
        val malformed = portable.copy(id = "other", packageName = " ")
        val duplicate = portable.copy()
        for (registrations in listOf(
            listOf(portable, duplicate, malformed),
            listOf(malformed, duplicate, portable),
        )) {
            val diagnostic = reject(DiagnosticCode.INVALID_VALUE) { SpecRegistry(registrations) }
            assertEquals("spec registration", diagnostic.detail)
        }
    }

    private fun reject(code: DiagnosticCode, action: () -> Unit): PatchDiagnostic {
        val diagnostic = assertThrows(PatchDiagnosticException::class.java) { action() }.diagnostic
        assertEquals(ValidationPhase.SELECTION, diagnostic.phase)
        assertEquals(code, diagnostic.code)
        return diagnostic
    }
}
