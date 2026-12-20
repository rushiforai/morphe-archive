package dev.jason.gboardpatches.patches.gboard.shared

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class VerifiedBytecodeTransformationTest {
    @Test
    fun `stock target is mutated exactly once and verified as patched`() {
        val target = FakeTarget(Shape.STOCK)
        assertSame(target, target.applyVerified(fakePlan()))
        assertEquals(Shape.PATCHED, target.shape)
        assertEquals(1, target.mutations)
    }

    @Test
    fun `already patched target is returned without mutation`() {
        val target = FakeTarget(Shape.PATCHED)
        assertSame(target, target.applyVerified(fakePlan()))
        assertEquals(0, target.mutations)
    }

    @Test
    fun `replacement target is post-verified and returned`() {
        val stock = FakeTarget(Shape.STOCK)
        val replacement = FakeTarget(Shape.PATCHED)
        val plan = VerifiedTransformationPlan("fake target", ::classifyFakeTarget) { t -> t.mutations += 1; replacement }
        assertSame(replacement, stock.applyVerified(plan))
        assertEquals(1, stock.mutations)
        assertEquals(Shape.STOCK, stock.shape)
    }

    @Test
    fun `malformed target fails before mutation`() {
        val target = FakeTarget(Shape.PARTIAL)
        assertFailure(target, fakePlan(), 0, null, "fake target", "MALFORMED")
    }

    @Test
    fun `mutation output must classify as patched`() {
        val target = FakeTarget(Shape.STOCK)
        assertFailure(target, fakePlan(output = Shape.PARTIAL), 1, null, "post-mutation", "MALFORMED")
    }

    @Test
    fun `mutation exception includes target and phase context`() {
        val target = FakeTarget(Shape.STOCK)
        val cause = UnsupportedOperationException("boom")
        assertFailure(target, fakePlan(failure = cause), 1, cause, "fake target", "mutation")
    }

    @Test
    fun `initial classification exception retains validator cause and phase`() {
        val target = FakeTarget(Shape.STOCK)
        val cause = IllegalArgumentException("stock fingerprint drift")
        val plan = VerifiedTransformationPlan<FakeTarget>("fake target", { throw cause }, ::patchFakeTarget)
        assertFailure(target, plan, 0, cause, "fake target", "initial classification")
    }

    @Test
    fun `post classification exception retains validator cause and phase`() {
        val target = FakeTarget(Shape.STOCK)
        val cause = IllegalArgumentException("patched fingerprint drift")
        var n = 0
        val plan = VerifiedTransformationPlan(
            "fake target",
            { c -> if (++n == 1) VerifiedTransformationState.STOCK else { assertSame(target, c); throw cause } },
            ::patchFakeTarget,
        )
        assertFailure(target, plan, 1, cause, "fake target", "post-mutation classification")
    }

    private fun assertFailure(
        target: FakeTarget,
        plan: VerifiedTransformationPlan<FakeTarget>,
        expectedMutations: Int,
        expectedCause: Throwable?,
        vararg msgParts: String,
    ) {
        val failure = assertThrows(IllegalStateException::class.java) { target.applyVerified(plan) }
        assertEquals(expectedMutations, target.mutations)
        expectedCause?.let { assertSame(it, failure.cause) }
        msgParts.forEach { assertTrue(failure.message.orEmpty().contains(it)) }
    }

    private fun fakePlan(output: Shape = Shape.PATCHED, failure: RuntimeException? = null) =
        VerifiedTransformationPlan("fake target", ::classifyFakeTarget) { t ->
            t.mutations += 1
            failure?.let { throw it }
            t.shape = output
            t
        }

    private data class FakeTarget(var shape: Shape, var mutations: Int = 0)
    private enum class Shape { STOCK, PATCHED, PARTIAL }

    private fun classifyFakeTarget(t: FakeTarget) = when (t.shape) {
        Shape.STOCK -> VerifiedTransformationState.STOCK
        Shape.PATCHED -> VerifiedTransformationState.PATCHED
        Shape.PARTIAL -> VerifiedTransformationState.MALFORMED
    }

    private fun patchFakeTarget(t: FakeTarget) = t.apply { mutations += 1; shape = Shape.PATCHED }
}
