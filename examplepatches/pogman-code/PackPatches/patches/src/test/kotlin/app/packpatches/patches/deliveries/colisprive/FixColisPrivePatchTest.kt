package app.packpatches.patches.deliveries.colisprive

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

class FixColisPrivePatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(fixColisPrivePatch) {
        val first = ColisPriveParseFingerprint.method.implementation!!.instructions.first()
        assertEquals(
            "Lapp/packpatches/extension/deliveries/ColisPrivePatch;->detailPage(Ljava/lang/String;)Ljava/lang/String;",
            (first as ReferenceInstruction).reference.toString()
        )
    }
}
