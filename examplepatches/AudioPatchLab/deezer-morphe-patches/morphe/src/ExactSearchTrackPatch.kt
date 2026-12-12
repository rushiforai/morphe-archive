package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SEARCH_REQUEST = "LIlIlIlIIIllIIIII;"

private fun searchMethod(name: String, parameter: String, registers: Int, body: String) =
    MutableMethod(ImmutableMethod(
        SEARCH_REQUEST, name, listOf(ImmutableMethodParameter(parameter, emptySet(), null)),
        "Ljava/lang/Object;", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
    )).apply { addInstructionsWithLabels(0, body.trimIndent()) }

internal val exactSearchTrackPatch = patch {
    compatibleWith(deezerCompatibility)
    execute {
        val request = mutableClassDefBy(SEARCH_REQUEST)
        check(request.interfaces.add("LIIlIlllIIIlllIlI;"))
        // The dispatcher can reuse an older equal in-flight action for A -> B -> A,
        // leaving B running. Search taps must dispatch anew and cancel the pending job.
        mutableClassDefBy("LIIllllllIIIIlIll;").methods.single {
            it.name == "lIIIIIlIllIIlIll" && it.parameterTypes == listOf("LlIIlllllIlIllll;")
        }.addInstructionsWithLabels(0, """
            iget-object v0, p1, LlIIlllllIlIllll;->lIIlllIllIll:LIIIIlIIIIllIllll;
            sget-object v1, LIIIIlIIIIllIllll;->IIlIIIlllIIlllI:LIIIIlIIIIllIllll;
            if-eq v0, v1, :fresh
            sget-object v1, LIIIIlIIIIllIllll;->llIIIlIIlIIIlI:LIIIIlIIIIllIllll;
            if-eq v0, v1, :fresh
            sget-object v1, LIIIIlIIIIllIllll;->lIlIIIIllllIIll:LIIIIlIIIIllIllll;
            if-ne v0, v1, :keep_pending
            :fresh
            iget-object v0, p0, LIIllllllIIIIlIll;->lIIIIIlIllIIlIll:Lcom/deezer/app/libraries/data/player/actions/jukebox/lIIIIIlIllIIlIll;
            const/4 v1, 0x0
            iput-object v1, v0, Lcom/deezer/app/libraries/data/player/actions/jukebox/lIIIIIlIllIIlIll;->IIllllIIIlIllll:LlIlIIIIlllI;
            :keep_pending
            nop
        """.trimIndent())
        // Keep the selected ID on the request instance, including across suspension.
        // A search tap must fetch that ID, rather than song.getSearchTrackMix.
        request.methods.add(searchMethod("morpheFetchSelectedTrack", "LllIIlIlIlIIIlI;", 9, """
            iget-object v0, p0, LIlIlIlIIIllIIIII;->IIlllllIIIII:LlIIlllllIlIllll;
            iget-object v0, v0, LlIIlllllIlIllll;->lIIIIIlIllIIlIll:Ljava/lang/String;
            filled-new-array {v0}, [Ljava/lang/String;
            move-result-object v0
            iget-object v1, p0, LIlIlIlIIIllIIIII;->lIlIIIIllllII:LIIlIlllIlIIlI;
            check-cast v1, LIllIIlllIlllIIl;
            iget-object v2, v1, LIllIIlllIlllIIl;->lIIlllIllIll:LIIIIIIIIllIllIIl;
            iget-object v2, v2, LllIlIIIIIIllIIl;->lIIIIIlIllIIlIll:LllIIIlllllllI;
            invoke-interface {v2, v0}, LllIIIlllllllI;->IlllllIIlIIIlIII([Ljava/lang/String;)LlIIlIIllIllll;
            move-result-object v0
            iget-object v1, v1, LIllIIlllIlllIIl;->lIIIIIlIllIIlIll:LIlllIllIIlIllIll;
            iget-object v2, v1, LIlllIllIIlIllIll;->lIIIIIlIllIIlIll:LllIIIIlIIllllll;
            iget-object v1, v1, LIlllIllIIlIllIll;->IIllIIllIlllIlII:LIllIllllIlIlIllI;
            const-class v3, LIllllIllIIIIIlII;
            new-instance v4, LIlIlIIlIIIIlIIl;
            const/4 v5, 0x1
            invoke-direct {v4, v3, v5}, LIlIlIIlIIIIlIIl;-><init>(Ljava/lang/Object;I)V
            new-instance v3, LIlIlIIlIIIIlIIl;
            const/4 v5, 0x0
            invoke-direct {v3, v4, v5}, LIlIlIIlIIIIlIIl;-><init>(Ljava/lang/Object;I)V
            iget-object v1, v1, LIllIllllIlIlIllI;->IlIIllllllIIIl:Ljava/lang/Object;
            check-cast v1, LIIIlIIlIIIlllIlI;
            invoke-static {v3, v1}, LIIlIIIlIlIIIIll;->IIIlllIIIlIlIlIl(LIlIIIIIIIIIIlllI;LIIIlIIlIIIlllIlI;)LIlIIIlIIlllIIII;
            move-result-object v1
            new-instance v3, LllIlllIlIIlllII;
            invoke-direct {v3, v1, v0}, LllIlllIlIIlllII;-><init>(LIlIIIIIIIIIIlllI;LlIIlIIllIllll;)V
            invoke-static {}, LlIlIIIllIIllII;->IIlllllIIIII()LlIlIIIllIIllII;
            move-result-object v0
            iput-object v0, v3, LllIlllIlIIlllII;->lIlIIIIllllII:LlIlIIIllIIllII;
            invoke-virtual {v3}, LllIlllIlIIlllII;->build()LIIIllIlIlIllIlII;
            move-result-object v0
            invoke-virtual {v2, v0}, LllIIIIlIIllllll;->lIIIIIlIllIIlIll(LIIIllIlIlIllIlII;)LlIllIIllIllllll;
            move-result-object v0
            new-instance v1, LIIIIIlllIIIlIIll;
            const/16 v2, 0xa
            invoke-direct {v1, v2}, LIIIIIlllIIIlIIll;-><init>(I)V
            invoke-virtual {v0, v1}, LIlIlIIlIIlIIIIll;->IlIIlIlllIlIlIl(LIlIIlllIlIIllI;)LIlIlIIlIIlIIIIll;
            move-result-object v0
            invoke-virtual {v0, p0}, LIlIlIIlIIlIIIIll;->IlllllllIIIIllI(LIIlIlllIIIlllIlI;)LlIllIIllIllllll;
            move-result-object v0
            sget-object v1, LIIIlIIlIllllIlIl;->IlIIllllllIIIl:LIIIlIIlIllllIlIl;
            invoke-static {v0, v1, p1}, LIIlIllIIIIlllIlI;->IllIIIlIllIllIl(LlIIIIIlllIlIIl;LIIIlIIlIllllIlIl;LllIIlIlIlIIIlI;)Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """))
        request.methods.add(searchMethod("apply", "Ljava/lang/Object;", 12, """
            instance-of v0, p1, LIlIIIIIIlIllIIlI;
            if-nez v0, :success
            return-object p1
            :success
            check-cast p1, LIlIIIIIIlIllIIlI;
            iget-object v0, p1, LIlIIIIIIlIllIIlI;->lIIlllIllIll:Ljava/lang/Object;
            check-cast v0, Ljava/lang/Iterable;
            invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
            move-result-object v0
            iget-object v1, p0, LIlIlIlIIIllIIIII;->IIlllllIIIII:LlIIlllllIlIllll;
            iget-object v1, v1, LlIIlllllIlIllll;->lIIIIIlIllIIlIll:Ljava/lang/String;
            :next
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :missing
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, LIllllIllIIIIIlII;
            iget-object v3, v2, LIIIlIlllIIllIlIl;->llllIIIIlIIIlI:Ljava/lang/String;
            invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v3
            if-eqz v3, :next
            iget-object v0, p0, LIlIlIlIIIllIIIII;->IIlIlIIIlIlIllIl:LIlIIIIlIllIIllII;
            iget-object v1, v0, LIlIIIIlIllIIllII;->lIIIIIlIllIIlIll:LIlllIIIIIIlIIIlI;
            invoke-virtual {v1, v2}, LIlllIIIIIIlIIIlI;->IIlllllIIIII(LIIIlIlllIIllIlIl;)LlIlllIlIlIIllI;
            move-result-object v1
            iget-object v0, v0, LIlIIIIlIllIIllII;->lIIlllIllIll:Landroid/content/Context;
            invoke-static {v0, v2, v1}, LIIlllIIlIllIlII;->IIllIlllIlIIlIIl(Landroid/content/Context;LIIIlIlllIIllIlIl;LIIllIIlllIIlIIlI;)V
            new-instance v0, LIllllIIllllllIIl;
            const/4 v3, 0x0
            invoke-direct {v0, v1, v3}, LIllllIIllllllIIl;-><init>(LIIllIIlllIIlIIlI;Lorg/json/JSONObject;)V
            iget-object v2, v2, LIllllIllIIIIIlII;->lIIIIllIIlIlIII:Ljava/lang/String;
            if-eqz v2, :mapped
            new-instance v1, Lorg/json/JSONObject;
            invoke-direct {v1, v2}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
            iput-object v1, v0, LIllllIIllllllIIl;->IlIIllllllIIIl:Lorg/json/JSONObject;
            :mapped
            invoke-static {v0}, LIIlIIIIlIIlllIII;->lIIIIIlIllIIlIll(LIIIlIlllIIIlll;)LIIlllllllllIIIll;
            move-result-object v0
            invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
            move-result-object v3
            new-instance v2, LlIllllllllll;
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x1
            const/4 v7, 0x0
            const/4 v8, 0x0
            invoke-direct/range {v2 .. v8}, LlIllllllllll;-><init>(Ljava/util/List;Ljava/util/List;ZZZI)V
            new-instance v0, LIlIIIIIIlIllIIlI;
            invoke-direct {v0, v2}, LIlIIIIIIlIllIIlI;-><init>(Ljava/lang/Object;)V
            return-object v0
            :missing
            new-instance v0, Ljava/util/NoSuchElementException;
            const-string v1, "Selected search track unavailable"
            invoke-direct {v0, v1}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V
            throw v0
        """))
        request.methods.single {
            it.name == "llIllIIlIlI" && it.parameterTypes == listOf("LIIIIIlllIlllIlI;")
        }.addInstructionsWithLabels(0, """
            iget-object v0, p0, LIlIlIlIIIllIIIII;->IIlllllIIIII:LlIIlllllIlIllll;
            iget-object v0, v0, LlIIlllllIlIllll;->lIIlllIllIll:LIIIIlIIIIllIllll;
            sget-object v1, LIIIIlIIIIllIllll;->IIlIIIlllIIlllI:LIIIIlIIIIllIllll;
            if-eq v0, v1, :exact
            sget-object v1, LIIIIlIIIIllIllll;->llIIIlIIlIIIlI:LIIIIlIIIIllIllll;
            if-eq v0, v1, :exact
            sget-object v1, LIIIIlIIIIllIllll;->lIlIIIIllllIIll:LIIIIlIIIIllIllll;
            if-ne v0, v1, :original
            :exact
            check-cast p1, LllIIlIlIlIIIlI;
            invoke-virtual {p0, p1}, $SEARCH_REQUEST->morpheFetchSelectedTrack(LllIIlIlIlIIIlI;)Ljava/lang/Object;
            move-result-object v0
            return-object v0
            :original
            nop
        """.trimIndent())
    }
}
