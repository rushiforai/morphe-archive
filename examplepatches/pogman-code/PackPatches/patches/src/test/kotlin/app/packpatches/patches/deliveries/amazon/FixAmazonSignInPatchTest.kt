package app.packpatches.patches.deliveries.amazon

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

class FixAmazonSignInPatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(fixAmazonSignInPatch) {
        val instructions = AmazonCheckLoginFingerprint.method.implementation!!.instructions.toList()
        val extensionCalls = instructions.mapNotNull {
            (it as? ReferenceInstruction)?.reference?.toString()
                ?.takeIf { reference -> "AmazonSignInPatch;->" in reference }
                ?.substringAfter("->")?.substringBefore("(")
        }
        assertEquals(listOf("reset", "rememberSignInBody", "nextSignInBody"), extensionCalls)
    }
}
