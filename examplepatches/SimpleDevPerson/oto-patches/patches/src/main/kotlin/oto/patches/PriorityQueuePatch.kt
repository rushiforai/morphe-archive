package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXT = "Loto/queue/QueueRuntime;"
private const val SUB_SETTINGS = "Lօؑ;"
private const val SETTINGS_RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val HELPER = "Loؔ;"
private const val STATE = "Lo⳱;"
private const val SNAPSHOT = "Lo⳯;"
private const val COMMANDS = "Ljި;"
private const val HANDLER = "Lo̩;"
private const val RESTORER = "Lo⃮;"
private const val SYSTEM_PLAYER = "Lι͟;"
private const val QUEUE_ADAPTER = "Lo⃑;"
private const val QUEUE_HOLDER = "Lo⃐;"
private const val DRAG_CALLBACK = "Lіַ;"
private const val DRAG_START = "$DRAG_CALLBACK->ă:I"
private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val SECTIONS_VIEW = "Loto/queue/QueueSectionView;"
private const val SHEET = "Lo⃔;"
private const val SHEET_SLIDE = "$SHEET->a̖(F)V"
private const val SHEET_SCROLL_TO_CURRENT = "$SHEET->â(Z)V"
private const val SCROLL_TO_OFFSET = "Landroidx/recyclerview/widget/LinearLayoutManager;->a֔(II)V"
private const val INSETS_DIRTY = "Lо̧;->a̅:Z"
private const val SUPER_DRAW = "Landroid/view/View;->draw(Landroid/graphics/Canvas;)V"
private const val SET_NEXT_PLAYER = "Landroid/media/MediaPlayer;->setNextMediaPlayer(Landroid/media/MediaPlayer;)V"
private const val ARMED_SONG = "Lϲ͓;->a̅:$SONG"
private const val SHUFFLE = "$HELPER->a̛(ILjava/util/List;)V"
private const val START_SHUFFLE = "$COMMANDS->a̋(ILjava/lang/String;Ljava/util/List;)V"
private const val PLAY_LIBRARY_ROW = "$COMMANDS->a̎(Ljava/util/List;IZI)V"
private const val MAKE_ROWS = "$STATE->a̅(Ljava/util/List;)Ljava/util/ArrayList;"
private const val SHUFFLE_ROWS = "$STATE->ā()V"
private const val SELECT = "$SERVICE->a̜(Ljava/lang/Boolean;)Z"
private const val SELECT_INDEX = "$SERVICE->a̦(${SERVICE}IZI)V"
private const val CURRENT_SONG = "$SERVICE->a̋()$SONG"
private const val SELECTION_REASON = "$SERVICE->a̲:Lpͮ;"
private const val STATE_FIELD = "$STATE->a̅:I"
private const val REMOVE_ROW = "Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;"

@Suppress("unused")
val priorityQueuePatch = patch(
    name = "Coda prioritaria",
    description = "Dà precedenza alla coda manuale e ordina la riproduzione automatica per genere quando scegli un brano dalla raccolta.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(coverSliding)
    dependsOn(catalogExtension)
    extendWith("extensions/queue.mpe")
    execute {
        verifyTarget()
        addUpcomingMenu()
        val occurrence = "$ROW->getUniqueId()J"
        for (adapter in listOf("Laۖ;", "Lc̑;")) {
            val artworkId = method("identificatore stabile della pagina del player", adapter, "a̅(I)J", occurrence)
            artworkId.addInstructions(artworkId.reference("posizione dell'identificatore della pagina", occurrence) + 2, """
                invoke-static {v0, v1}, Loto/queue/QueueOrder;->coverOccurrenceId(J)J
                move-result-wide v0
            """)
        }
        method("opzioni Audio per la riproduzione automatica", "Lօֹ;", "a̧()Ljava/util/List;",
            "title_audio", "eyebrow_replay_gain", "pref_fade_in_fade_out_duration")
        val settings = method("pagina Audio per la riproduzione automatica", SUB_SETTINGS,
            "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V",
            "$SUB_SETTINGS->a̧()Ljava/util/List;", "highlightKey", SETTINGS_RENDER)
        val render = settings.reference("gruppi di Audio", SETTINGS_RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, Loto/queue/QueueSettings;->addSection(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")
        resourceXml("res/a3/c5.xml").use { layout ->
            val sheet = layout.root
            if (sheet.tag != "com.piyush.music.fragments.player.QueueSheet" ||
                sheet.attribute("android:tag") != "layout/fragment_queue_0"
            ) throw PatchException("Layout coda: atteso fragment_queue_0 in res/a3/c5.xml")
            val header = sheet.children("FrameLayout").singleOrNull()
                ?: throw PatchException("Layout coda: atteso un solo contenitore per il titolo")
            val title = header.children("TextView").singleOrNull()
                ?: throw PatchException("Layout coda: atteso un solo titolo nativo")
            val divider = header.children("com.google.android.material.divider.MaterialDivider").singleOrNull()
                ?: throw PatchException("Layout coda: atteso un solo separatore nativo")
            val list = sheet.children("com.piyush.music.widget.FadingEdgeRecyclerView").singleOrNull()
                ?: throw PatchException("Layout coda: attesa una sola lista dei brani")
            title.setAttribute("android:visibility", "gone")
            divider.setAttribute("android:visibility", "gone")
            // Leave room for the original 4 dp drag handle and its 10 dp top margin.
            header.setAttribute("android:layout_height", "24dp")
            list.setAttribute("android:layout_marginTop", "24dp")
        }
        val create = method("avvio coda", SERVICE, "onCreate()V", "queueState", "PlaybackHandler")
        val destroy = method("arresto coda", SERVICE, "onDestroy()V", "$SERVICE->a̛()V")
        val explicit = method("comando casuale", COMMANDS, "a̋(ILjava/lang/String;Ljava/util/List;)V",
            SHUFFLE, "Ljava/util/Random;->nextInt(I)I")
        val libraryTap = method("tocco brano nella raccolta", "Lοⷣ;", "à(Ljava/util/ArrayList;ILо̸;)V", PLAY_LIBRARY_ROW)
        val searchPlay = method("avvio lista dal player", COMMANDS, "a̍(Ljava/util/List;IZLjava/lang/String;)V",
            "$HELPER->a̙(Lcom/piyush/music/models/ShuffleMode;)V", "Lo⃒;->à(Lo⃒;I)V")
        searchPlay.addInstructions(0, """
            invoke-static {p0, p1, p2}, $EXT->playOnline(Ljava/util/List;IZ)Z
            move-result v0
            if-eqz v0, :native
            return-void
        """, ExternalLabel("native", searchPlay.implementation!!.instructions.first()))
        method("generi del brano", SONG, "getGenres()Ljava/util/List;", "$SONG->genres:Ljava/util/List;")
        method("genere del brano", SONG, "getGenre()Ljava/lang/String;", "$SONG->genre:Ljava/lang/String;")
        val launch = method("scorciatoia casuale", SERVICE, "a̅(${SERVICE}Landroid/content/Intent;)V",
            "com.piyush.musicintentextra.playlisttype", "Lаޫ;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V")
        val shortcut = method("esecuzione scorciatoia", "Lаޫ;", "run()V", SHUFFLE)
        val shuffle = method("inizializzazione casuale", HELPER, "a̛(ILjava/util/List;)V",
            MAKE_ROWS, SHUFFLE_ROWS, "$STATE->à()$SNAPSHOT", "com.piyush.music.queuechanged")
        val add = method("aggiunta manuale", HELPER, "à(ILjava/util/List;)V",
            "$STATE->a̅(Ljava/util/List;)Ljava/util/ArrayList;", "Ljava/util/ArrayList;->addAll(ILjava/util/Collection;)Z",
            "com.piyush.music.queuechanged")
        val next = method("selezione successivo", HELPER, "a̖(Z)I", STATE_FIELD, "$STATE->á()Z")
        val terminal = method("fine sequenza", STATE, "á()Z", STATE_FIELD, "$STATE->ã:Ljava/util/ArrayList;")
        val post = method("comandi in attesa", SERVICE, "ḁ(IZLpͮ;)V",
            "Landroid/os/Handler;->removeMessages(I)V", "Landroid/os/Handler;->obtainMessage(IIILjava/lang/Object;)Landroid/os/Message;")
        val transition = method("transizioni player", HANDLER, "handleMessage(Landroid/os/Message;)V",
            "Landroid/os/Message;->arg1:I", "$SERVICE->a̓:I", "Lpͮ;->AUTOPLAY:Lpͮ;", "com.piyush.music.metachanged",
            "Lpͮ;->USER_PICK:Lpͮ;", SELECTION_REASON, SELECT_INDEX)
        method("selezione differita del player", "Lϲⷤ;", "run()V", SELECTION_REASON, SELECT_INDEX)
        val select = method("impostazione sorgente", SERVICE, "a̦(${SERVICE}IZI)V", STATE_FIELD, SELECT,
            "com.piyush.music.metachanged")
        val prepareSelection = method("preparazione del brano scelto", SERVICE, "a̜(Ljava/lang/Boolean;)Z",
            CURRENT_SONG, "Lo̤;->a̚(Lo̤;${SONG}Ljava/lang/Boolean;I)Z")
        val preload = method("precaricamento", SERVICE, "ą()V",
            "$HELPER->a̖(Z)I", "Lo̤;->å($SONG)V", "$SERVICE->a̓:I")
        val crossfade = method("inizio crossfade", "Lϲ͓;", "à(J)V", ARMED_SONG, "Lс֫;->a̝()V")
        val armSystem = method("precaricamento MediaPlayer", SYSTEM_PLAYER, "å($SONG)V",
            SET_NEXT_PLAYER, "$SYSTEM_PLAYER->ã(Landroid/media/MediaPlayer;$SONG)Z")
        val playSystem = method("passaggio MediaPlayer", SYSTEM_PLAYER, "onCompletion(Landroid/media/MediaPlayer;)V",
            "$SYSTEM_PLAYER->à(Landroid/media/MediaPlayer;)V", "Leܵ;->á:Leܵ;")
        val playFfmpeg = method("passaggio gapless FFmpeg", "Lе͛;", "a̐(Lj̉;I)V", ARMED_SONG, "Lϲ͑;->ARMED_PLAYLIST:Lϲ͑;")
        val move = method("riordino coda", COMMANDS, "å(II)V", STATE_FIELD, REMOVE_ROW, "com.piyush.music.queuechanged")
        val drag = method("destinazione trascinamento coda", DRAG_CALLBACK, "ǎ(Lо̸;Lо̸;)Z",
            DRAG_START, "Lо̸;->a̅()I", "Lіֺ;->á(II)V")
        val remove = method("rimozione manuale", COMMANDS, "ȁ(I)V", "$STATE->ã(I)V", "com.piyush.music.queuechanged")
        val toggle = method("cambio modalità casuale", SERVICE, "a̴()V", "$STATE->ā()V", "com.piyush.music.queuechanged")
        val encode = method("serializzazione coda", "Lo⃜;", "á(Ljava/util/List;)Ljava/lang/String;",
            "$ROW->getSong()$SONG", "$SONG->getId()J")
        val restoreRows = method("ricostruzione coda", RESTORER, "à(Ljava/util/List;Ljava/util/Map;)Ljava/util/ArrayList;",
            "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;", "$ROW-><init>(${SONG}J)V",
            "Lpֿ;->à:Ljava/util/concurrent/atomic/AtomicLong;")
        val restore = method("ripristino coda", RESTORER, "â(Lϲ̍;)Ljava/lang/Object;",
            "$STATE->ã:Ljava/util/ArrayList;", "$STATE->ā:Ljava/util/ArrayList;", STATE_FIELD)
        val row = method("riga coda", QUEUE_ADAPTER, "a̕(Lо̸;Ljava/lang/Object;ILjava/util/List;)V",
            "$QUEUE_HOLDER->a̞(${ROW}Lо֜;)V", "$QUEUE_HOLDER->a̟()Landroid/widget/TextView;")
        val queueList = method("lista coda", QUEUE_ADAPTER, "<init>(Ljܼ;Lo߽;${RECYCLER}Lјܱ;Lо֜;)V",
            "Lіֵ;->ä(${RECYCLER})V", "$QUEUE_ADAPTER->a̝:Lіֵ;")
        val snapshot = method("sezioni dello stato coda", STATE, "à()$SNAPSHOT",
            "$STATE->ã:Ljava/util/ArrayList;", STATE_FIELD)
        val offset = method("spazio intestazioni coda", RECYCLER, "a̫(Landroid/view/View;)Landroid/graphics/Rect;",
            "Lо̤;->a̅(Landroid/graphics/Rect;Landroid/view/View;${RECYCLER})V", INSETS_DIRTY)
        val draw = method("disegno intestazioni coda", RECYCLER, "draw(Landroid/graphics/Canvas;)V",
            SUPER_DRAW, "Lо̤;->ȧ(Landroid/graphics/Canvas;${RECYCLER})V")
        method("invalidazione spazio intestazioni", RECYCLER, "a̰()V", INSETS_DIRTY)
        val expandSheet = method("apertura pannello coda", SHEET, "ǎ(Landroid/view/View;I)V",
            SHEET_SLIDE, SHEET_SCROLL_TO_CURRENT, "Lј֤;->ā()V")
        val scrollSheet = method("posizione iniziale pannello coda", SHEET, "â(Z)V",
            SCROLL_TO_OFFSET, "Ljި;->a̅()I")

        create.addInstruction(create.uniqueReturn("avvio coda"), "invoke-static/range {p0 .. p0}, $EXT->attach(Landroid/app/Service;)V")
        destroy.addInstruction(0, "invoke-static/range {p0 .. p0}, $EXT->detach(Landroid/app/Service;)V")
        val random = explicit.reference("indice casuale", "Ljava/util/Random;->nextInt(I)I")
        explicit.addInstruction(random, "invoke-static {}, $EXT->explicitShuffle()V")
        val libraryCommand = libraryTap.reference("comando di riproduzione dalla raccolta", PLAY_LIBRARY_ROW)
        libraryTap.replaceInstruction(libraryCommand - 2,
            "invoke-static {p1, p2}, $EXT->genreSource(Ljava/util/ArrayList;I)Ljava/util/List;")
        libraryTap.replaceInstruction(libraryCommand - 1, "move-result-object v0")
        libraryTap.replaceInstruction(libraryCommand, "invoke-static {p2, p3, v0}, $START_SHUFFLE")
        libraryTap.addInstruction(libraryCommand, "const/4 p3, 0x0")
        val collection = launch.reference("sorgente scorciatoia Shuffle all", "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V")
        launch.addInstructions(collection + 1, """
            invoke-static {v3}, $EXT->tagShortcut(Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object v3
        """)
        shortcut.addInstruction(shortcut.reference("scorciatoia Shuffle all", SHUFFLE),
            "invoke-static {v0}, $EXT->shortcutShuffle(Ljava/util/List;)V")
        shuffle.addInstruction(shuffle.reference("snapshot casuale", "$STATE->à()$SNAPSHOT"),
            "invoke-static {p1}, $EXT->start(Ljava/lang/Object;)V")
        val shuffleRows = shuffle.reference("ordine della riproduzione automatica", SHUFFLE_ROWS)
        shuffle.addInstructions(shuffleRows, """
            invoke-static {p1}, $EXT->orderInitialQueue(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :ordered
        """, ExternalLabel("ordered", shuffle.implementation!!.instructions[shuffleRows + 1]))
        shuffle.addInstruction(shuffle.reference("sorgente dei brani", MAKE_ROWS),
            "invoke-static {p2}, $EXT->beginInitialShuffle(Ljava/util/List;)V")
        val newRows = add.reference("creazione nuove occorrenze", "$STATE->a̅(Ljava/util/List;)Ljava/util/ArrayList;")
        add.addInstructions(newRows + 2, """
            invoke-static {v1, p2, p1}, $EXT->insert(Ljava/lang/Object;Ljava/util/List;I)I
            move-result p1
        """)
        next.addInstructions(0, """
            invoke-static {p0, p1}, $EXT->next(Ljava/lang/Object;Z)I
            move-result v0
            if-ltz v0, :original
            return v0
        """, ExternalLabel("original", next.implementation!!.instructions.first()))
        terminal.addInstructions(0, """
            invoke-static {p0}, $EXT->terminal(Ljava/lang/Object;)I
            move-result v0
            if-ltz v0, :original
            return v0
        """, ExternalLabel("original", terminal.implementation!!.instructions.first()))
        post.replaceInstruction(post.reference("doppio successivo", "Landroid/os/Handler;->removeMessages(I)V", 2, 3),
            "invoke-static {v0, v1, p0, p3}, $EXT->removePendingNext(Landroid/os/Handler;ILandroid/app/Service;Ljava/lang/Object;)V")
        val handoff = transition.reference("indice precaricato", "$SERVICE->a̓:I")
        // The native branch targets this read. Replacing it keeps the label on the first new instruction.
        transition.replaceInstruction(handoff, "invoke-static {v0}, $EXT->recoverStalePreload(Landroid/app/Service;)Z")
        transition.addInstructions(handoff + 1, """
            move-result p1
            if-eqz p1, :original
            return-void
            :original
            iget p1, v0, $SERVICE->a̓:I
        """)
        val requested = transition.reference("indice comando playback", "Landroid/os/Message;->arg1:I", 2, 3)
        transition.addInstructions(requested + 1, """
            invoke-static {v0, v1, v9}, $EXT->resolveNext(Landroid/app/Service;ILjava/lang/Object;)I
            move-result v1
        """)
        val handoffCursor = transition.reference("commit di un precaricamento", STATE_FIELD, 3, 4)
        transition.addInstruction(handoffCursor + 1, "invoke-static {v3}, $EXT->consume(Ljava/lang/Object;)Z")
        transition.addInstruction(handoffCursor, "invoke-static {v3, p1}, $EXT->beforeHandoff(Ljava/lang/Object;I)V")
        select.addInstructions(select.reference("scrittura cursore", STATE_FIELD), """
            invoke-static {p0, v3, p1}, $EXT->beginSelection(Landroid/app/Service;Ljava/lang/Object;I)I
            move-result p1
        """)
        prepareSelection.addInstructions(prepareSelection.reference("brano da preparare", CURRENT_SONG) + 2, """
            invoke-static {v2}, $EXT->selectionSong(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $SONG
        """)
        val preparedSelection = select.reference("risultato nuovo brano", SELECT)
        select.addInstruction(preparedSelection + 2,
            "invoke-static {p0, p1}, $EXT->settleSelection(Landroid/app/Service;Z)V")
        preload.addInstruction(preload.reference("sorgente da precaricare", "Lo̤;->å($SONG)V", 1, 2),
            "invoke-static {p0, v0, v2}, $EXT->recordPreload(Landroid/app/Service;ILjava/lang/Object;)V")
        armSystem.addInstruction(armSystem.reference("MediaPlayer già preparato", SET_NEXT_PLAYER, 1, 2),
            "invoke-static {v1}, $EXT->systemPrepared(Landroid/media/MediaPlayer;)V")
        playSystem.addInstruction(playSystem.reference("MediaPlayer subentrato", "$SYSTEM_PLAYER->à(Landroid/media/MediaPlayer;)V"),
            "invoke-static {p1}, $EXT->systemHandoff(Landroid/media/MediaPlayer;)V")
        val nextFfmpeg = playFfmpeg.reference("brano gapless subentrato", ARMED_SONG)
        playFfmpeg.addInstructions(nextFfmpeg - 1, """
            iget-object v0, p2, $ARMED_SONG
            invoke-static {v0}, $EXT->nativeHandoff(Ljava/lang/Object;)V
        """)
        crossfade.addInstructions(0, """
            iget-object v0, p0, $ARMED_SONG
            invoke-static {v0}, $EXT->allowCrossfade(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :original
            return-void
        """, ExternalLabel("original", crossfade.implementation!!.instructions.first()))
        drag.addInstructions(drag.reference("origine trascinamento", DRAG_START, 0, 2), """
            instance-of v2, p1, $QUEUE_HOLDER
            if-eqz v2, :continue_drag
            invoke-static {v0, v1}, $EXT->canReorder(II)Z
            move-result v2
            if-nez v2, :continue_drag
            return v2
            :continue_drag
            nop
        """)
        val cancelMove = move.implementation!!.instructions.size
        move.addInstructions(cancelMove, """
            monitor-exit v1
            return-void
        """)
        move.addInstructions(move.reference("spostamento nella coda in riproduzione", REMOVE_ROW, 0, 2), """
            invoke-static {v2, p0, p1}, $EXT->prepareReorder(Ljava/lang/Object;II)Z
            move-result v5
            if-eqz v5, :cancel_move
        """, ExternalLabel("cancel_move", move.implementation!!.instructions[cancelMove]))
        remove.addInstruction(remove.reference("rimozione nella coda in riproduzione", "$STATE->ã(I)V"),
            "invoke-static {v2, p0}, $EXT->prepareRemoval(Ljava/lang/Object;I)V")
        toggle.addInstruction(0, "invoke-static/range {p0 .. p0}, $EXT->leaveScope(Landroid/app/Service;)V")
        val songId = encode.reference("id persistito", "$SONG->getId()J")
        encode.removeInstruction(songId)
        encode.removeInstruction(songId - 1)
        encode.replaceInstruction(songId - 2, "invoke-static {v3}, $EXT->storeId(Ljava/lang/Object;)J")
        restoreRows.addInstructions(0, """
            iget-object v0, p0, $RESTORER->ã:Lpֿ;
            iget-object v0, v0, Lpֿ;->à:Ljava/util/concurrent/atomic/AtomicLong;
            invoke-static {p1, p2, v0}, $EXT->restore(Ljava/util/List;Ljava/util/Map;Ljava/util/concurrent/atomic/AtomicLong;)Ljava/util/ArrayList;
            move-result-object v0
            return-object v0
        """)
        val restoredIndex = restore.reference("cursore ripristinato", STATE_FIELD)
        restore.addInstruction(restoredIndex + 1, "invoke-static {v3}, $EXT->relink(Ljava/lang/Object;)V")
        row.addInstructions(row.reference("numero riga coda", "$QUEUE_HOLDER->a̟()Landroid/widget/TextView;"), """
            iget-object v0, p1, Lо̸;->à:Landroid/view/View;
            invoke-static {p1, v0}, $EXT->bindRow(Ljava/lang/Object;Landroid/view/View;)V
        """)
        snapshot.addInstruction(0, "invoke-static {p0}, $EXT->updateSections(Ljava/lang/Object;)V")
        queueList.addInstruction(queueList.uniqueReturn("lista coda"),
            "invoke-static {p3}, $SECTIONS_VIEW->register(Landroid/view/ViewGroup;)V")
        val calculateInsets = offset.reference("scrittura cache intestazioni", INSETS_DIRTY, 1, 2)
        // The end-of-loop branch targets the cache write. Keep that target on the call adding our insets.
        offset.replaceInstruction(calculateInsets,
            "invoke-static {p0, p1, v2}, $SECTIONS_VIEW->offset(Landroid/view/ViewGroup;Landroid/view/View;Landroid/graphics/Rect;)V")
        offset.addInstruction(calculateInsets + 1, "iput-boolean v1, v0, $INSETS_DIRTY")
        draw.addInstruction(draw.reference("disegno lista coda", SUPER_DRAW) + 1,
            "invoke-static {p0, p1}, $SECTIONS_VIEW->draw(Landroid/view/ViewGroup;Landroid/graphics/Canvas;)V")
        scrollSheet.addInstructions(scrollSheet.reference("inizio della lista senza animazione", SCROLL_TO_OFFSET), """
            invoke-static {v0}, $SECTIONS_VIEW->openingPosition(I)I
            move-result v0
        """)
        val expanded = expandSheet.reference("pannello coda espanso", SHEET_SLIDE, 1, 2)
        expandSheet.addInstructions(expanded + 1, """
            invoke-static {}, $SECTIONS_VIEW->hasSections()Z
            move-result p2
            if-eqz p2, :continue_expanding
            invoke-virtual {p0, p1}, $SHEET_SCROLL_TO_CURRENT
            :continue_expanding
            nop
        """)
    }
}
