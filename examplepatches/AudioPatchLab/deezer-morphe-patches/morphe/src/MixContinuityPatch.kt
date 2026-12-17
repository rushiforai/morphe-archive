package deezer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val MIX_DISPATCH = "LIIlllllIlIlIlII;"
private const val MIX_ARGUMENTS = "LIIIllIIllIIIIIlI;Ljava/util/List;LlIllllllIIIIlll;Ljava/util/List;LIlIIIIllIIII;"

internal val mixContinuityPatch = patch {
    compatibleWith(deezerCompatibility)
    execute {
        val owner = mutableClassDefBy(MIX_DISPATCH)
        val facadeType = "LlllllIIlIIIlIIl;"
        val facade = mutableClassDefBy(facadeType)
        // Read the facade's active delegate from a method owned by the facade itself.
        val activePlayer = MutableMethod(ImmutableMethod(
            facadeType, "morpheActiveMixPlayer", emptyList(), "LIIIllIIllIIIIIlI;", AccessFlags.PUBLIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList()),
        ))
        activePlayer.addInstructionsWithLabels(0, """
            iget-object v0, p0, LlllllIIlIIIlIIl;->IIIlIIIlIIIIIlll:LIIIllIIllIIIIIlI;
            return-object v0
        """.trimIndent())
        check(facade.methods.add(activePlayer))
        val persistOwner = mutableClassDefBy("LIIlIIllIIlllIIlI;")
        val persist = MutableMethod(ImmutableMethod(
            persistOwner.type, "morphePersistCurrentMix",
            listOf("LIIIIIlIlIllIllIl;", "LIIIlIlIIIIIllIl;").map { ImmutableMethodParameter(it, emptySet(), null) },
            "V", AccessFlags.PUBLIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(12, emptyList(), emptyList(), emptyList()),
        ))
        persist.addInstructionsWithLabels(0, """
            iget-object v0, p0, LIIlIIllIIlllIIlI;->IIlIlIlIIllllllI:LIlllIIIIIlIIII;
            iget-object v1, p0, LIIlIIllIIlllIIlI;->IIIIIIIlIIIllIlI:LIlllIllllIIlIlII;
            invoke-interface {v1}, LIlllIllllIIlIlII;->IIIIIIIlIllllllI()LllIIlllIlIlI;
            move-result-object v1
            invoke-virtual {v0, p1, v1}, LIlllIIIIIlIIII;->llIlllIlllllII(LIIIIIlIlIllIllIl;LllIIlllIlIlI;)J
            move-result-wide v1
            const-wide/16 v3, 0x0
            cmp-long v3, v1, v3
            if-ltz v3, :persist_done
            iput-wide v1, p2, LIIIlIlIIIIIllIl;->lIIlIllllIIIl:J
            invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
            move-result-object v2
            new-instance v6, Landroid/content/ContentValues;
            invoke-direct {v6}, Landroid/content/ContentValues;-><init>()V
            const-string v3, "AUDIO_CONTEXT_ID"
            invoke-virtual {v6, v3, v2}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V
            iget-object v4, v0, LIlllIIIIIlIIII;->IllllIlIIlIllIll:Landroid/content/ContentResolver;
            iget-object v5, v0, LIlllIIIIIlIIII;->IlllIlIllIIIlIII:LIllIlll;
            iget-object v5, v5, LIllIlll;->IlllIlIllIIIlIII:Landroid/net/Uri;
            const-string v3, "tracks"
            invoke-static {v5, v3}, Landroid/net/Uri;->withAppendedPath(Landroid/net/Uri;Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v5
            const-string v7, "POSITION=? AND ORIGIN_ID=?"
            iget v1, p2, LIIIlIlIIIIIllIl;->IlIlIIIllIIllIII:I
            invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;
            move-result-object v1
            invoke-virtual {p2}, LIIIlIlIIIIIllIl;->IlIIIIIllIIllIlI()Ljava/lang/String;
            move-result-object v2
            filled-new-array {v1, v2}, [Ljava/lang/String;
            move-result-object v8
            invoke-virtual/range {v4 .. v8}, Landroid/content/ContentResolver;->update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I
            :persist_done
            return-void
        """.trimIndent())
        check(persistOwner.methods.add(persist))
        val markMix = MutableMethod(ImmutableMethod(
            MIX_DISPATCH, "morpheMarkCurrentMix",
            listOf("LIIIllIIllIIIIIlI;", "LllllIIllIIllII;", "LIIIIIlIlIllIllIl;").map {
                ImmutableMethodParameter(it, emptySet(), null)
            }, "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList()),
        ))
        markMix.addInstructionsWithLabels(0, """
            move-object v2, p1
            :unwrap_track
            instance-of v0, v2, LlIIIIlIlIIlIllI;
            if-eqz v0, :check_track
            check-cast v2, LlIIIIlIlIIlIllI;
            iget-object v2, v2, LlIIIIlIlIIlIllI;->IIIIIIllIlIlIlI:LllllIIllIIllII;
            goto :unwrap_track
            :check_track
            instance-of v0, v2, LIIIlIlIIIIIllIl;
            if-eqz v0, :done
            instance-of v0, p0, LlllllIIlIIIlIIl;
            if-eqz v0, :check_player
            check-cast p0, LlllllIIlIIIlIIl;
            invoke-virtual {p0}, LlllllIIlIIIlIIl;->morpheActiveMixPlayer()LIIIllIIllIIIIIlI;
            move-result-object p0
            :check_player
            if-eqz p0, :done
            instance-of v0, p0, LlIIIlIIIlIlIIll;
            if-eqz v0, :done
            invoke-interface {p0}, LIIIllIIllIIIIIlI;->IIIIlllIllIlIIll()LllllIIllIIllII;
            move-result-object v0
            if-ne v0, p1, :done
            new-instance v0, LIllIIllllIllllII;
            invoke-direct {v0}, LIllIIllllIllllII;-><init>()V
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->IlIlllIllIIlIlI()LlIlIIlllIIllIII;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->lIlIIIIllIlIIll:LlIlIIlllIIllIII;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->IIllIIllIlIllIll()Ljava/lang/String;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->IIlIllIlllllIll:Ljava/lang/String;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->getContextId()Ljava/lang/String;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->IIlIIlllllllIIll:Ljava/lang/String;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->IIIIIIIlIllllllI()LllIIlIIlIllII;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->lIIllIllIIllll:LllIIlIIlIllII;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->lIIIIlIIIlIlIlII()Ljava/lang/String;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->IIlIllIIIlIllIlI:Ljava/lang/String;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->IIlIlIIIIIlIl()LIlIllIIIlllIIlI;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->lIllIIIIlIlllll:LIlIllIIIlllIIlI;
            invoke-interface {p2}, LIIIIIlIlIllIllIl;->IlllIllIIllllIll()Ljava/lang/String;
            move-result-object v1
            iput-object v1, v0, LIllIIllllIllllII;->IlllIlIIlIIIlIl:Ljava/lang/String;
            check-cast v2, LIIIlIlIIIIIllIl;
            iput-object v0, v2, LIIIlIlIIIIIllIl;->IIIlIIIlIIIIIlll:LIllIIllllIllllII;
            instance-of v1, p0, LIIlIIllIIlllIIlI;
            if-eqz v1, :context_updated
            move-object v1, p0
            check-cast v1, LIIlIIllIIlllIIlI;
            invoke-virtual {v1, v0, v2}, LIIlIIllIIlllIIlI;->morphePersistCurrentMix(LIIIIIlIlIllIllIl;LIIIlIlIIIIIllIl;)V
            :context_updated

            check-cast p0, LlIIIlIIIlIlIIll;
            invoke-virtual {p0, v0}, LlIIIlIIIlIlIIll;->IlIllIIlII(LIIIIIlIlIllIllIl;)V
            :done
            return-void
        """.trimIndent())
        check(owner.methods.add(markMix))
        val parameters = listOf("LIIIllIIllIIIIIlI;", "Ljava/util/List;", "LlIllllllIIIIlll;",
            "Ljava/util/List;", "LIlIIIIllIIII;")
        owner.methods.add(MutableMethod(ImmutableMethod(
            MIX_DISPATCH, "morpheContinueCurrentMix", parameters.map {
                ImmutableMethodParameter(it, emptySet(), null)
            }, "Z", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            emptySet(), emptySet(), ImmutableMethodImplementation(17, emptyList(), emptyList(), emptyList()),
        )).apply {
            addInstructionsWithLabels(0, """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                move-object/from16 v4, p4
                invoke-interface {v4}, LIIIlllllIIIlIlII;->IIlIlIIIIIlIl()LIlIIIIllllIlIlI;
                move-result-object v5
                sget-object v6, LIlIIIIllllIlIlI;->IIllIIIlIIIIlIll:LIlIIIIllllIlIlI;
                if-eq v5, v6, :mix
                sget-object v6, LIlIIIIllllIlIlI;->lIIllIIIIIlllII:LIlIIIIllllIlIlI;
                if-ne v5, v6, :native
                :mix
                invoke-interface {v4}, LIIIlllllIIIlIlII;->IIllllIIllIIlll()LIIlllIllIIIIIlIl;
                move-result-object v5
                iget-object v5, v5, LIIlllIllIIIIIlIl;->IllllIlIIlIllIll:Ljava/lang/String;
                invoke-interface {v0}, LIIIllIIllIIIIIlI;->IIIIlllIllIlIIll()LllllIIllIIllII;
                move-result-object v2
                if-eqz v2, :native
                invoke-interface {v2}, LlIllllllIIIIlll;->IlIIIIIllIIllIlI()Ljava/lang/String;
                move-result-object v6
                invoke-static {v5, v6}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
                move-result v6
                if-eqz v6, :native
                new-instance v7, Ljava/util/ArrayList;
                invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v8
                :next
                invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z
                move-result v9
                if-eqz v9, :update
                invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v9
                check-cast v9, LlIllllllIIIIlll;
                invoke-interface {v9}, LlIllllllIIIIlll;->IlIIIIIllIIllIlI()Ljava/lang/String;
                move-result-object v10
                invoke-static {v5, v10}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z
                move-result v10
                if-nez v10, :next
                invoke-virtual {v7, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :next
                :update
                invoke-static {v4}, LlIllIIlIIIIlIIl;->IllIIIlIlIlllIIl(LIlIIIIllIIII;)LIIllIlIlllllII;
                move-result-object v4
                invoke-static {v4}, LIlIlIIIIlIlIIlII;->IlIIllIIllIllIIl(LIIllIlIlllllII;)LIIIllllIIlllI;
                move-result-object v4
                # Edit only upcoming tracks. A replacement/play request resets the decoder,
                # and the shuffle replacement can select an entirely different track.
                invoke-virtual {v7}, Ljava/util/ArrayList;->isEmpty()Z
                move-result v3
                if-nez v3, :done
                invoke-static {}, LlllIllIIIII;->IllllIlIIlIllIll()LlllIllIIIII;
                move-result-object v3
                const/4 v6, -0x1
                iput v6, v3, LlllIllIIIII;->lIlllllIIIllII:I
                const/4 v6, -0x2
                iput v6, v3, LlllIllIIIII;->IIlIlIIIIIlIl:I
                invoke-interface {v0}, LIIIllIIllIIIIIlI;->isShuffle()Z
                move-result v6
                iput-boolean v6, v3, LlllIllIIIII;->IlllIlIllIIIlIII:Z
                # Queue edits reload the current track from the database. Persist its mix
                # context first so that the native header and checked footer survive that reload.
                invoke-static {v0, v2, v4}, $MIX_DISPATCH->morpheMarkCurrentMix(LIIIllIIllIIIIIlI;LllllIIllIIllII;LIIIIIlIlIllIllIl;)V
                invoke-interface {v0}, LIIIllIIllIIIIIlI;->IIlIIllIllIlII()V
                invoke-interface {v0, v7, v4, v3}, LIIIllIIllIIIIIlI;->IlllIlIIlIIIlIl(Ljava/util/List;LIIIllllIIlllI;LlllIllIIIII;)V
                move-object/from16 v3, p3
                if-eqz v3, :done
                invoke-interface {v0, v3}, LIIIllIIllIIIIIlI;->IlIIllIIllIllIIl(Ljava/util/List;)V
                :done
                const/4 v0, 0x1
                return v0
                :native
                const/4 v0, 0x0
                return v0
            """.trimIndent())
        })
        owner.methods.single {
            it.name == "IllllIllIIIllII" && it.parameterTypes == parameters
        }.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p4}, $MIX_DISPATCH->morpheContinueCurrentMix($MIX_ARGUMENTS)Z
            move-result v0
            if-eqz v0, :native
            return-void
            :native
            nop
        """.trimIndent())
        // Full-track mix requests must not be downgraded to a different recommendation action.
        mutableClassDefBy("LIIlllllIIIlIIIlI;").methods.single {
            it.name == "IIlIIllIllIlII" && it.parameterTypes == listOf("LIlllIllIlIlIl;")
        }.addInstructionsWithLabels(0, """
            iget-object v0, p0, LIIlllllIIIlIIIlI;->IIIlIIIIllIIlIl:LIlIlllllIIIllIll;
            iget-object v1, v0, LIlIlllllIIIllIll;->llIlllIlllllII:LIIllIIlIIIIIlIlI;
            iget-object v1, v1, LIIllIIlIIIIIlIlI;->IlllIlIllIIIlIII:LIlIIIIllllIlIlI;
            sget-object v2, LIlIIIIllllIlIlI;->IIllIIIlIIIIlIll:LIlIIIIllllIlIlI;
            if-eq v1, v2, :full
            sget-object v2, LIlIIIIllllIlIlI;->lIIllIIIIIlllII:LIlIIIIllllIlIlI;
            if-ne v1, v2, :native
            :full
            return-object v0
            :native
            nop
        """.trimIndent())
    }
}
