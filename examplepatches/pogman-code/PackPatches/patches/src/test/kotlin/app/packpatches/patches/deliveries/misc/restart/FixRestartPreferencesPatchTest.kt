package app.packpatches.patches.deliveries.misc.restart

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertTrue

class FixRestartPreferencesPatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(fixRestartPreferencesPatch) {
        val firstInstruction = RestartAppFingerprint.method.implementation!!.instructions.first()
        val reference = (firstInstruction as? ReferenceInstruction)?.reference.toString()
        assertTrue(reference.contains("->flushPreferences("), "First instruction is $reference")
    }
}
