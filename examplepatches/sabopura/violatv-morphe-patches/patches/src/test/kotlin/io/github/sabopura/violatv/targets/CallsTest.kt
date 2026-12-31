package io.github.sabopura.violatv.targets

import io.github.sabopura.violatv.hooks.assemble
import app.morphe.patcher.patch.PatchException
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.Test
import kotlin.test.assertEquals

class CallsTest {
    /** 32.1.0's chat sender: its toString hands two labels, then the user's id and name, to a helper that appends them interleaved. */
    private val user = assemble(
        """
        .class public final Lba6;
        .super Ljava/lang/Object;
        .field public final a:Ltv/twitch/android/models/Tuid;
        .field public final b:Ljava/lang/String;
        .field public final c:Ljava/lang/String;
        .method public final toString()Ljava/lang/String;
            .registers 6
            const-string v0, "ChatMessageUser(userId="
            const-string v1, ", username="
            iget-object v2, p0, Lba6;->a:Ltv/twitch/android/models/Tuid;
            iget-object v3, p0, Lba6;->b:Ljava/lang/String;
            const-string v4, ", displayName="
            invoke-static {v0, v1, v2, v3, v4}, Lmjs;->q(Ljava/lang/String;Ljava/lang/String;Ltv/twitch/android/models/Tuid;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/StringBuilder;
            move-result-object v0
            iget-object v1, p0, Lba6;->c:Ljava/lang/String;
            const-string v2, ")"
            invoke-static {v0, v1, v2}, Lb1d;->s(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        .end method
        """,
    )

    /** R8's outlined helpers: [order] is the parameters q appends after the first, which starts the builder. */
    private fun helpers(vararg order: String) = mapOf(
        "Lmjs;" to assemble(
            """
            .class public final Lmjs;
            .super Ljava/lang/Object;
            .method public static q(Ljava/lang/String;Ljava/lang/String;Ltv/twitch/android/models/Tuid;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/StringBuilder;
                .registers 6
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
            ${order.joinToString("\n") { "invoke-virtual {v0, $it}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;" }}
                return-object v0
            .end method
            """,
        ),
        "Lb1d;" to assemble(
            """
            .class public final Lb1d;
            .super Ljava/lang/Object;
            .method public static s(Ljava/lang/StringBuilder;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                .registers 3
                invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object p0
                return-object p0
            .end method
            """,
        ),
    )

    private fun fieldAfter(label: String, classes: Map<String, com.android.tools.smali.dexlib2.iface.ClassDef>): String {
        return fieldAfter(user.methods.single { it.name == "toString" }, label) { classes[it] }
    }

    @Test
    fun `a field is the one a helper appends after its label, whatever order the helper takes them in`() {
        val helpers = helpers("p2", "p1", "p3", "p4")
        assertEquals("Lba6;->a:Ltv/twitch/android/models/Tuid;", fieldAfter("ChatMessageUser(userId=", helpers))
        assertEquals("Lba6;->b:Ljava/lang/String;", fieldAfter(", username=", helpers))
        assertEquals("Lba6;->c:Ljava/lang/String;", fieldAfter(", displayName=", helpers))
    }

    @Test
    fun `a parameter the helper moves to another register before appending it is still followed`() {
        val helpers = helpers("p2", "p1", "p3", "p4").toMutableMap()
        helpers["Lmjs;"] = assemble(
            """
            .class public final Lmjs;
            .super Ljava/lang/Object;
            .method public static q(Ljava/lang/String;Ljava/lang/String;Ltv/twitch/android/models/Tuid;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/StringBuilder;
                .registers 7
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
                move-object v1, p2
                invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;
                return-object v0
            .end method
            """,
        )
        assertEquals("Lba6;->a:Ltv/twitch/android/models/Tuid;", fieldAfter("ChatMessageUser(userId=", helpers))
        assertEquals("Lba6;->b:Ljava/lang/String;", fieldAfter(", username=", helpers))
    }

    @Test
    fun `an int that only sizes the helper's builder prints nothing`() {
        // The helper takes (value, label, capacity) and prints the label, then the value.
        val toString = assemble(
            """
            .class public final Lcap;
            .super Ljava/lang/Object;
            .field public final a:Ljava/lang/String;
            .method public final toString()Ljava/lang/String;
                .registers 4
                iget-object v0, p0, Lcap;->a:Ljava/lang/String;
                const-string v1, "Cap(name="
                const/16 v2, 0x20
                invoke-static {v0, v1, v2}, Lhlp;->r(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;
                move-result-object v0
                return-object v0
            .end method
            """,
        ).methods.single { it.name == "toString" }
        val helper = assemble(
            """
            .class public final Lhlp;
            .super Ljava/lang/Object;
            .method public static r(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;
                .registers 4
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0, p2}, Ljava/lang/StringBuilder;-><init>(I)V
                invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v0
                return-object v0
            .end method
            """,
        )
        assertEquals("Lcap;->a:Ljava/lang/String;", fieldAfter(toString, "Cap(name=") { if (it == "Lhlp;") helper else null })
    }

    @Test
    fun `a builder's capacity is not taken for the value after a label`() {
        // The label starts the builder; a helper sized by an int prints the value. Read as printed, the capacity would
        // sit between the label and the value, and the field would not be found (S4 review, 2026-11-30).
        val toString = assemble(
            """
            .class public final Lcap;
            .super Ljava/lang/Object;
            .field public final a:Ljava/lang/String;
            .method public final toString()Ljava/lang/String;
                .registers 5
                iget-object v0, p0, Lcap;->a:Ljava/lang/String;
                const-string v1, "Cap(name="
                new-instance v2, Ljava/lang/StringBuilder;
                invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
                const/16 v3, 0x20
                invoke-static {v0, v3}, Lhlp;->s(Ljava/lang/String;I)Ljava/lang/String;
                move-result-object v0
                invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v0
                return-object v0
            .end method
            """,
        ).methods.single { it.name == "toString" }
        val helper = assemble(
            """
            .class public final Lhlp;
            .super Ljava/lang/Object;
            .method public static s(Ljava/lang/String;I)Ljava/lang/String;
                .registers 3
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0, p1}, Ljava/lang/StringBuilder;-><init>(I)V
                invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
                invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
                move-result-object v0
                return-object v0
            .end method
            """,
        )
        assertEquals("Lcap;->a:Ljava/lang/String;", fieldAfter(toString, "Cap(name=") { if (it == "Lhlp;") helper else null })
    }

    @Test
    fun `a helper that does more than append its parameters prints them in the order it takes them`() {
        // q reading its id another way (here, asking for its hash) is no string helper: its arguments print as given.
        val helpers = helpers("p2", "p1", "p3", "p4").toMutableMap()
        helpers["Lmjs;"] = assemble(
            """
            .class public final Lmjs;
            .super Ljava/lang/Object;
            .method public static q(Ljava/lang/String;Ljava/lang/String;Ltv/twitch/android/models/Tuid;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/StringBuilder;
                .registers 6
                invoke-virtual {p2}, Ljava/lang/Object;->hashCode()I
                new-instance v0, Ljava/lang/StringBuilder;
                invoke-direct {v0, p0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V
                return-object v0
            .end method
            """,
        )
        assertEquals("Lba6;->a:Ltv/twitch/android/models/Tuid;", fieldAfter(", username=", helpers))
        // Nor is a method the patch can't read.
        assertEquals("Lba6;->a:Ltv/twitch/android/models/Tuid;", fieldAfter(", username=", emptyMap()))
    }

    @Test
    fun `routing never takes the next callback arm for a continuation`() {
        val route = assemble(
            """
            .class public LStart;
            .super Ljava/lang/Object;
            .method public route()V
                .registers 1
                return-void
            .end method
            """,
        ).methods.single()
        fun callback(tail: String, owner: String = "LCallback;", marker: String = "page_loaded_landing") = assemble(
            """
            .class public $owner
            .super Ljava/lang/Object;
            .method public invoke(LStart;)Ljava/lang/Object;
                .registers 6
                const-string v2, "$marker"
                invoke-virtual {p1}, LStart;->route()V
                $tail
                invoke-virtual {p1}, LStart;->route()V
                $tail
            .end method
            """,
        ).methods.single()
        fun sites(tail: String) = callback(tail).implementation!!.instructions.toList()
        val inline = """
            invoke-virtual {p1}, LStart;->stats()LStats;
            move-result-object v0
            iget-object v1, v0, LStats;->tracker:LTracker;
            sget-object v3, LTracker;->key:Ljava/lang/Object;
            new-instance v3, LFields;
            invoke-direct {v3, v2}, LFields;-><init>(I)V
            invoke-virtual {v1, v2, v3}, LTracker;->log(Ljava/lang/String;LFields;)V
            iput-boolean v2, v0, LStats;->cold:Z
            sget-object v3, LTrace;->a:LTrace;
            invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            return-object v0
        """
        val split = "invoke-virtual {p1}, LStart;->finishRoute()V\nreturn-object v0"
        assertTrue(callsRoute(callback(inline), route))
        assertFalse(callsRoute(route, route))
        assertFalse(callsRoute(callback(split, "Lio/github/sabopura/violatv/Callback;"), route))
        assertNull(routingContinuation(route, listOf(sites(inline))))
        assertEquals("finishRoute", routingContinuation(route, listOf(sites(split)))!!.name)
        for (bad in listOf(
            emptyList(), listOf(sites(split), sites(inline)),
            listOf(callback(inline, marker = "unrelated").implementation!!.instructions.toList()),
            listOf(sites(inline.replace("iput-boolean", "iput"))),
            listOf(sites(split.replace("finishRoute", "route"))),
            listOf(sites(split.replace("invoke-virtual", "invoke-direct"))),
            listOf(sites(split.replace("LStart;", "LOther;"))),
            listOf(sites(split.replace("()V", "(I)V"))),
            listOf(sites(split.replace("{p1}", "{v0}"))),
            listOf(sites("return-object v0")),
        )) assertFailsWith<PatchException> { routingContinuation(route, bad) }
    }
}
