package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import org.junit.Assert.assertEquals
import org.junit.Test

class RuntimeAbiVerifierTest {
    private val call = RuntimeCallId.RAMBLER_RUNTIME_ENTER_VOICE_SETTINGS_SCOPE

    @Test
    fun `reports a missing runtime method through the ABI verification seam`() {
        val mismatches = RuntimeAbiVerifier.verify(listOf(call), RuntimeArtifactInventory { _, _ -> emptyList() })
        assertEquals(
            listOf(RuntimeAbiMismatch.MissingMethod(RuntimeAbi("Ldev/jason/gboardpatches/extension/rambler/GboardRamblerOfficialSelectionRuntime;", "enterVoiceSettingsScope", emptyList(), "V", isStatic = true))),
            mismatches,
        )
    }

    @Test
    fun `reports a runtime method with the wrong descriptor`() {
        val inventory = RuntimeArtifactInventory { owner, name -> listOf(RuntimeArtifactMethod(owner, name, "()Z", isStatic = true)) }
        assertEquals(listOf(RuntimeAbiMismatch.WrongDescriptor(RuntimeAbiCatalog.abi(call), listOf("()Z"))), RuntimeAbiVerifier.verify(listOf(call), inventory))
    }

    @Test
    fun `reports a runtime method with the wrong static access`() {
        val expected = RuntimeAbiCatalog.abi(call)
        val inventory = RuntimeArtifactInventory { owner, name -> listOf(RuntimeArtifactMethod(owner, name, expected.descriptor, isStatic = false)) }
        assertEquals(listOf(RuntimeAbiMismatch.WrongStaticAccess(expected, actualIsStatic = false)), RuntimeAbiVerifier.verify(listOf(call), inventory))
    }
}
