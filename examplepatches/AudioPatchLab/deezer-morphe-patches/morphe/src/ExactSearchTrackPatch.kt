package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val SEARCH_REQUEST = "LIlIlllllIIIllIll;"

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
        check(request.interfaces.add("LlIIIIllIIlIllIII;"))
        // The dispatcher can reuse an older equal in-flight action for A -> B -> A,
        // leaving B running. Search taps must dispatch anew and cancel the pending job.
        mutableClassDefBy("LIIIlIllIlIlIIIlI;").methods.single {
            it.name == "IllllIlIIlIllIll" && it.parameterTypes == listOf("LIIllIIlIIIIIlIlI;")
        }.addInstructionsWithLabels(0, """
            iget-object v0, p1, LIIllIIlIIIIIlIlI;->IlllIlIllIIIlIII:LIlIIIIllllIlIlI;
            sget-object v1, LIlIIIIllllIlIlI;->IllllIllIlIlIlll:LIlIIIIllllIlIlI;
            if-eq v0, v1, :fresh
            sget-object v1, LIlIIIIllllIlIlI;->IlllIlIIlIIlII:LIlIIIIllllIlIlI;
            if-eq v0, v1, :fresh
            sget-object v1, LIlIIIIllllIlIlI;->IIIlIlllllIIIIlI:LIlIIIIllllIlIlI;
            if-ne v0, v1, :keep_pending
            :fresh
            iget-object v0, p0, LIIIlIllIlIlIIIlI;->IllllIlIIlIllIll:Lcom/deezer/app/libraries/data/player/actions/jukebox/IllllIlIIlIllIll;
            const/4 v1, 0x0
            iput-object v1, v0, Lcom/deezer/app/libraries/data/player/actions/jukebox/IllllIlIIlIllIll;->lIIIIlIIIlIlIlII:LIIIlIlIIlIIIll;
            :keep_pending
            nop
        """.trimIndent())
        // Keep the selected ID on the request instance, including across suspension.
        // A search tap must fetch that ID, rather than song.getSearchTrackMix.
        request.methods.add(searchMethod("morpheFetchSelectedTrack", "LIIlIllIIIlIlllI;", 9, """
            iget-object v0, p0, LIlIlllllIIIllIll;->llIlllIlllllII:LIIllIIlIIIIIlIlI;
            iget-object v0, v0, LIIllIIlIIIIIlIlI;->IllllIlIIlIllIll:Ljava/lang/String;
            filled-new-array {v0}, [Ljava/lang/String;
            move-result-object v0
            iget-object v1, p0, LIlIlllllIIIllIll;->IlllllIlIllIIll:LIIlllIlllIIllll;
            check-cast v1, LIIllllIlIIlIlIlI;
            iget-object v2, v1, LIIllllIlIIlIlIlI;->IlllIlIllIIIlIII:LlIIIIlIIlllIIll;
            iget-object v2, v2, LIIllIIIIIlllIIl;->IllllIlIIlIllIll:LlIllllIIIIlllIl;
            invoke-interface {v2, v0}, LlIllllIIIIlllIl;->lllllIIIlIllllI([Ljava/lang/String;)LllIlIIllllllIlI;
            move-result-object v0
            iget-object v1, v1, LIIllllIlIIlIlIlI;->IllllIlIIlIllIll:LIllIIlIlIlIIIIII;
            iget-object v2, v1, LIllIIlIlIlIIIIII;->IllllIlIIlIllIll:LIIlllIIIIIllIII;
            iget-object v1, v1, LIllIIlIlIlIIIIII;->IIlIIllIllIlII:LIlllIlIIlIIlllI;
            const-class v3, LIIIIlllIllIIIII;
            new-instance v4, LIlIIlIIIIllllll;
            const/4 v5, 0x1
            invoke-direct {v4, v3, v5}, LIlIIlIIIIllllll;-><init>(Ljava/lang/Object;I)V
            new-instance v3, LIlIIlIIIIllllll;
            const/4 v5, 0x0
            invoke-direct {v3, v4, v5}, LIlIIlIIIIllllll;-><init>(Ljava/lang/Object;I)V
            iget-object v1, v1, LIlllIlIIlIIlllI;->IIlIIlllllllIIll:Ljava/lang/Object;
            check-cast v1, LIIllIIlIllIIIIll;
            invoke-static {v3, v1}, LlllIIlIlIIIIlIl;->IlIIIIIllIIllIlI(LIIlIllIllIlllIll;LIIllIIlIllIIIIll;)LIlIllllIlIIIllI;
            move-result-object v1
            new-instance v3, LIIlIIIIIlIlIIl;
            invoke-direct {v3, v1, v0}, LIIlIIIIIlIlIIl;-><init>(LIIlIllIllIlllIll;LllIlIIllllllIlI;)V
            invoke-static {}, LIIIIlIIlIlIIlll;->llIlllIlllllII()LIIIIlIIlIlIIlll;
            move-result-object v0
            iput-object v0, v3, LIIlIIIIIlIlIIl;->IlllllIlIllIIll:LIIIIlIIlIlIIlll;
            invoke-virtual {v3}, LIIlIIIIIlIlIIl;->build()LIIlllIlIlIIIll;
            move-result-object v0
            invoke-virtual {v2, v0}, LIIlllIIIIIllIII;->IllllIlIIlIllIll(LIIlllIlIlIIIll;)LIlIIIIIIllIIlIIl;
            move-result-object v0
            new-instance v1, LlIIIIllIIlIIllII;
            const/16 v2, 0xa
            invoke-direct {v1, v2}, LlIIIIllIIlIIllII;-><init>(I)V
            invoke-virtual {v0, v1}, LllIlIllllIIllIl;->IIIIlIlIllIllIlI(LllIIIlIllllIIIl;)LllIlIllllIIllIl;
            move-result-object v0
            invoke-virtual {v0, p0}, LllIlIllllIIllIl;->IIIIIIlIIlIIlIIl(LlIIIIllIIlIllIII;)LIlIIIIIIllIIlIIl;
            move-result-object v0
            sget-object v1, LIIIIlllllIIlIIl;->IIlIIlllllllIIll:LIIIIlllllIIlIIl;
            invoke-static {v0, v1, p1}, LIlIlIIllIlIIIIII;->IlIIIIIllIIllIlI(LllIIlIIIIIlIllI;LIIIIlllllIIlIIl;LIIlIllIIIlIlllI;)Ljava/lang/Object;
            move-result-object v0
            return-object v0
        """))
        request.methods.add(searchMethod("apply", "Ljava/lang/Object;", 12, """
            instance-of v0, p1, LIllIIlIllllllII;
            if-nez v0, :success
            return-object p1
            :success
            check-cast p1, LIllIIlIllllllII;
            iget-object v0, p1, LIllIIlIllllllII;->IlllIlIllIIIlIII:Ljava/lang/Object;
            check-cast v0, Ljava/lang/Iterable;
            invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
            move-result-object v0
            iget-object v1, p0, LIlIlllllIIIllIll;->llIlllIlllllII:LIIllIIlIIIIIlIlI;
            iget-object v1, v1, LIIllIIlIIIIIlIlI;->IllllIlIIlIllIll:Ljava/lang/String;
            :next
            invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :missing
            invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, LIIIIlllIllIIIII;
            iget-object v3, v2, LIIIlIIIIllllII;->IIIIIIllIlIlIlI:Ljava/lang/String;
            invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v3
            if-eqz v3, :next
            iget-object v0, p0, LIlIlllllIIIllIll;->IIlIlIIIIIlIl:LlIlIIIlIIlIllI;
            iget-object v1, v0, LlIlIIIlIIlIllI;->IllllIlIIlIllIll:LllIlIllIIlIlIlI;
            invoke-virtual {v1, v2}, LllIlIllIIlIlIlI;->llIlllIlllllII(LIIIlIIIIllllII;)LIIIlIIIIlIlIlIl;
            move-result-object v1
            iget-object v0, v0, LlIlIIIlIIlIllI;->IlllIlIllIIIlIII:Landroid/content/Context;
            invoke-static {v0, v2, v1}, LIIlIIIIIIIIlIlII;->IIIIIIlIIlIIlIIl(Landroid/content/Context;LIIIlIIIIllllII;LlIIIIlIlIlIllllI;)V
            new-instance v0, LlllIIIllIIIlll;
            const/4 v3, 0x0
            invoke-direct {v0, v1, v3}, LlllIIIllIIIlll;-><init>(LlIIIIlIlIlIllllI;Lorg/json/JSONObject;)V
            iget-object v2, v2, LIIIIlllIllIIIII;->IlllIIllIIIlIlI:Ljava/lang/String;
            if-eqz v2, :mapped
            new-instance v1, Lorg/json/JSONObject;
            invoke-direct {v1, v2}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V
            iput-object v1, v0, LlllIIIllIIIlll;->IIlIIlllllllIIll:Lorg/json/JSONObject;
            :mapped
            invoke-static {v0}, LIIIIIIIIIlIll;->IllllIlIIlIllIll(LlIllllllIIIIlll;)LlIlllIllIIIlIl;
            move-result-object v0
            invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
            move-result-object v3
            new-instance v2, LlIIIlIllIllIllI;
            const/4 v4, 0x0
            const/4 v5, 0x0
            const/4 v6, 0x1
            const/4 v7, 0x0
            const/4 v8, 0x0
            invoke-direct/range {v2 .. v8}, LlIIIlIllIllIllI;-><init>(Ljava/util/List;Ljava/util/List;ZZZI)V
            new-instance v0, LIllIIlIllllllII;
            invoke-direct {v0, v2}, LIllIIlIllllllII;-><init>(Ljava/lang/Object;)V
            return-object v0
            :missing
            new-instance v0, Ljava/util/NoSuchElementException;
            const-string v1, "Selected search track unavailable"
            invoke-direct {v0, v1}, Ljava/util/NoSuchElementException;-><init>(Ljava/lang/String;)V
            throw v0
        """))
        request.methods.single {
            it.name == "IIIlIIIIllIIlIl" && it.parameterTypes == listOf("LIlllIllIlIlIl;")
        }.addInstructionsWithLabels(0, """
            iget-object v0, p0, LIlIlllllIIIllIll;->llIlllIlllllII:LIIllIIlIIIIIlIlI;
            iget-object v0, v0, LIIllIIlIIIIIlIlI;->IlllIlIllIIIlIII:LIlIIIIllllIlIlI;
            sget-object v1, LIlIIIIllllIlIlI;->IllllIllIlIlIlll:LIlIIIIllllIlIlI;
            if-eq v0, v1, :exact
            sget-object v1, LIlIIIIllllIlIlI;->IlllIlIIlIIlII:LIlIIIIllllIlIlI;
            if-eq v0, v1, :exact
            sget-object v1, LIlIIIIllllIlIlI;->IIIlIlllllIIIIlI:LIlIIIIllllIlIlI;
            if-ne v0, v1, :original
            :exact
            check-cast p1, LIIlIllIIIlIlllI;
            invoke-virtual {p0, p1}, $SEARCH_REQUEST->morpheFetchSelectedTrack(LIIlIllIIIlIlllI;)Ljava/lang/Object;
            move-result-object v0
            return-object v0
            :original
            nop
        """.trimIndent())
    }
}
