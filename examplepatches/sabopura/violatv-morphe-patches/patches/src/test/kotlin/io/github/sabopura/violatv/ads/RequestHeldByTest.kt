package io.github.sabopura.violatv.ads

import app.morphe.patcher.patch.PatchException
import io.github.sabopura.violatv.hooks.TestHost
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val STAFF = "LStaff;->isStaff()Z"

/**
 * The ad check, a lambda R8 merged with others: it reads its Object fields into registers and casts them by case.
 * The request is LRequest (its only method takes nothing); LLookalike is shaped the same, LOther is not.
 */
private val CHECK = """
    .class public final LCheck;
    .super Ljava/lang/Object;
    .field public final a:I
    .field public final b:Ljava/lang/Object;
    .field public final c:Ljava/lang/Object;

    .method public final twoLambdas()V
        .registers 5
        iget v0, p0, LCheck;->a:I
        iget-object v1, p0, LCheck;->b:Ljava/lang/Object;
        iget-object v2, p0, LCheck;->c:Ljava/lang/Object;
        packed-switch v0, :cases
        return-void
        :check
        check-cast v2, LRequest;
        invoke-static {}, $STAFF
        move-result v3
        return-void
        :other
        check-cast v1, LLookalike;
        invoke-virtual {v1}, LLookalike;->info()Ljava/lang/Object;
        return-void
        :cases
        .packed-switch 0x0
            :check
            :other
        .end packed-switch
    .end method

    .method public final readInCase()V
        .registers 4
        iget v0, p0, LCheck;->a:I
        iget-object v1, p0, LCheck;->b:Ljava/lang/Object;
        packed-switch v0, :cases
        return-void
        :check
        iget-object v1, p0, LCheck;->c:Ljava/lang/Object;
        check-cast v1, LRequest;
        invoke-static {}, $STAFF
        return-void
        :other
        check-cast v1, LOther;
        return-void
        :cases
        .packed-switch 0x0
            :check
            :other
        .end packed-switch
    .end method

    .method public final reused()V
        .registers 4
        iget v0, p0, LCheck;->a:I
        iget-object v1, p0, LCheck;->c:Ljava/lang/Object;
        packed-switch v0, :cases
        return-void
        :check
        invoke-static {}, LStaff;->make()Ljava/lang/Object;
        move-result-object v1
        check-cast v1, LRequest;
        invoke-static {}, $STAFF
        return-void
        :cases
        .packed-switch 0x0
            :check
        .end packed-switch
    .end method

    .method public final joined()V
        .registers 4
        iget v0, p0, LCheck;->a:I
        iget-object v1, p0, LCheck;->c:Ljava/lang/Object;
        if-eqz v0, :read
        move-object v2, v1
        goto :cast
        :read
        iget-object v2, p0, LCheck;->c:Ljava/lang/Object;
        :cast
        check-cast v2, LRequest;
        invoke-static {}, $STAFF
        return-void
    .end method
"""

private fun type(name: String, methods: Int) = """
    .class public $name
    .super Ljava/lang/Object;
""" + (1..methods).joinToString("") { """
    .method public info$it()Ljava/lang/Object;
        .registers 2
        const/4 v0, 0x0
        return-object v0
    .end method
""" }

class RequestHeldByTest {
    private val host = TestHost(CHECK, type("LRequest;", 1), type("LLookalike;", 1), type("LOther;", 2))

    private fun held(method: String) = requestHeldBy(host.method("LCheck;", method), STAFF, host::classDef)

    @Test
    fun `the request is the field cast in the staff check's case`() {
        // Another lambda's case casting its own field to a class of the same shape is not the check's.
        assertEquals("LCheck;->c:Ljava/lang/Object;", held("twoLambdas"))
    }

    @Test
    fun `a field read inside the case is the one the cast takes`() {
        // Before: the register as the first reads left it (b), though the case read c into it.
        assertEquals("LCheck;->c:Ljava/lang/Object;", held("readInCase"))
    }

    @Test
    fun `a register written with something else holds no field`() {
        val error = assertFailsWith<PatchException> { held("reused") }
        assertContains(error.message!!, "holds 0 ad requests")
    }

    @Test
    fun `a field that reaches the cast every way is followed through moves`() {
        assertEquals("LCheck;->c:Ljava/lang/Object;", held("joined"))
    }
}
