package app.ch4s3r.patches.beeper

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UnlockMergedChatsTest {
    @Test
    fun `selects the MergedChatsQuotaState(maximum, used) constructor`() {
        assertTrue(isMergedChatsQuotaStateConstructor("<init>", listOf("I", "I")))
    }

    @Test
    fun `ignores the no-arg constructor and the data-class accessors`() {
        assertFalse(isMergedChatsQuotaStateConstructor("<init>", emptyList()))
        assertFalse(isMergedChatsQuotaStateConstructor("toString", emptyList()))
        assertFalse(isMergedChatsQuotaStateConstructor("equals", listOf("Ljava/lang/Object;")))
    }

    @Test
    fun `ignores a constructor whose parameters are not both ints`() {
        assertFalse(isMergedChatsQuotaStateConstructor("<init>", listOf("I")))
        assertFalse(isMergedChatsQuotaStateConstructor("<init>", listOf("I", "I", "I")))
        assertFalse(isMergedChatsQuotaStateConstructor("<init>", listOf("I", "Ljava/lang/String;")))
    }
}
