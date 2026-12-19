package app.packpatches.patches.deliveries.category

import app.packpatches.patches.deliveries.applyPatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals

class SortCategoriesPatchTest {
    @Test
    fun `patch applies to the supported app version`() = applyPatch(sortCategoriesPatch) {
        val references = CategoryCompareFingerprint.method.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
        assertEquals(0, references.count { it.contains("compareToIgnoreCase") })
        assertEquals(1, references.count { it.contains("CategorySortPatch;->compare") })
    }
}
