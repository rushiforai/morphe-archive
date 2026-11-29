package io.github.sabopura.violatv.tools

import io.github.sabopura.violatv.hooks.assemble
import kotlin.test.Test
import kotlin.test.assertEquals

class EntryContractTest {
    private val app = assemble(
        """
        .class public LApp;
        .super Ljava/lang/Object;
        .method public static run()V
            .registers 1
            invoke-static {}, Lio/github/sabopura/violatv/Ext;->guarded()Z
            invoke-static {}, Lio/github/sabopura/violatv/Ext;->bare()Z
            return-void
        .end method
        """,
    )

    private val ext = assemble(
        """
        .class public Lio/github/sabopura/violatv/Ext;
        .super Ljava/lang/Object;
        .method public static guarded()Z
            .registers 2
            const-string v0, "hoisted by R8"
            const/4 v1, 0x0
            :start
            invoke-static {}, Lio/github/sabopura/violatv/Ext;->inner()Z
            :end
            .catch Ljava/lang/Throwable; {:start .. :end} :handler
            const/4 v0, 0x0
            return v0
            :handler
            move-exception v1
            const/4 v0, 0x0
            return v0
        .end method
        .method public static bare()Z
            .registers 1
            invoke-static {}, Lio/github/sabopura/violatv/Ext;->inner()Z
            move-result v0
            return v0
        .end method
        .method public static inner()Z
            .registers 1
            const/4 v0, 0x0
            return v0
        .end method
        """,
    )

    @Test
    fun `only calls from Twitch's code are entries`() {
        assertEquals(
            setOf("Lio/github/sabopura/violatv/Ext;->guarded()Z", "Lio/github/sabopura/violatv/Ext;->bare()Z"),
            entries(listOf(app, ext)),
        )
    }

    @Test
    fun `an entry without a catch-all from its first instruction is reported`() {
        assertEquals(listOf("Lio/github/sabopura/violatv/Ext;->bare()Z"), entryProblems(listOf(app, ext)))
    }
}
