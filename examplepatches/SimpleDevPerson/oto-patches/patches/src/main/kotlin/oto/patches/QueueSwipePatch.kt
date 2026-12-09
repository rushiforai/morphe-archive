package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val SWIPE = "Loto/swipe/QueueSwipe;"
private const val SONG_HOLDER = "Lοⷡ;"
private const val SWIPE_QUEUE_HOLDER = "Lo⃐;"
private const val ITEM_VIEW = "Lо̸;->à:Landroid/view/View;"
private const val HOLDER = "Lо̸;"
private const val PLAYLIST = "Lcom/piyush/music/fragments/detail/playlist/PlaylistDetailFragment;"
private const val PLAYLIST_ADAPTER = "Lo͠;"
private const val PICK_PLAYLIST = "Liͧ;->ȧ(La̎;Ljava/util/ArrayList;)V"
private const val SORT_INDICES = "Lсۘ;->a͞(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;"
private const val COMMANDS = "Ljި;"
private const val HELPER = "Loؔ;"
private const val APPEND = "$HELPER->à(ILjava/util/List;)V"
private const val OPEN_QUEUE = "$COMMANDS->a̎(Ljava/util/List;IZI)V"

@Suppress("unused")
val queueSwipePatch = patch(
    name = "Gesti per la coda",
    description = "Scorri a sinistra per accodare un brano e a destra per aggiungerlo a una playlist o rimuoverlo da quella aperta.",
    default = false,
) {
    compatibleWith(otoTarget)
    extendWith("extensions/swipe.mpe")
    execute {
        verifyTarget()
        method("azione nativa aggiungi alla coda e alla playlist", "Lјܰ;", "â(Ljava/util/List;ILa̎;Lј̥;)Z", APPEND, OPEN_QUEUE, PICK_PLAYLIST)
        method("aggiunta alla coda", HELPER, "à(ILjava/util/List;)V",
            "Ljava/util/ArrayList;->addAll(ILjava/util/Collection;)Z", "com.piyush.music.queuechanged")
        method("prima aggiunta alla coda", COMMANDS, "a̎(Ljava/util/List;IZI)V",
            "$COMMANDS->a̍(Ljava/util/List;IZLjava/lang/String;)V")
        method("stato del servizio di playback", SERVICE, "a̎()$HELPER", "$SERVICE->a̡:$HELPER", "queueHelper")
        method("accesso alla lista della coda", COMMANDS, "ā()Ljava/util/List;", "Lo͒;->á:Lo͕;")
        method("selettore nativo playlist", "Liͧ;", "ȧ(La̎;Ljava/util/ArrayList;)V",
            "songsKey", "add_songs_to_playlist")
        method("posizione corrente del brano", HOLDER, "a̅()I", "$HOLDER->a̒:Lо̝;")
        method("numero di intestazioni della playlist", PLAYLIST_ADAPTER, "a̛()I")
        method("brani della playlist", PLAYLIST, "a̢()Ljava/util/List;",
            "$PLAYLIST->a̜:$PLAYLIST_ADAPTER", "Lϲ͙;->a̒:Ljava/util/ArrayList;")
        method("playlist modificabile", PLAYLIST, "a̭()Z", "$PLAYLIST->a̝:Z", "Lο̷;->a̅()Z")
        method("proprietario dell’adapter playlist", PLAYLIST_ADAPTER,
            "<init>(Lіֵ;Lо֜;${PLAYLIST}Lјܱ;Lο̷;Lo͢;Lo͢;Lo͡;)V", "$PLAYLIST_ADAPTER->a̚:$PLAYLIST")
        val remove = method("rimozione nativa dalla playlist", PLAYLIST, "a̍(Landroid/view/MenuItem;)Z",
            SORT_INDICES, "Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;", "Lϲ͙;->a̡(I)V")
        val sort = remove.reference("indici da rimuovere dalla playlist", SORT_INDICES)
        remove.addInstructions(sort, """
            invoke-static {p0, v5}, Loto/swipe/PlaylistActions;->removalIndices(Ljava/lang/Object;Ljava/util/ArrayList;)Ljava/util/ArrayList;
            move-result-object v5
        """)
        val bind = method("riga locale del brano", SONG_HOLDER, "a̙(${SONG}Lо֜;)V",
            "Lp͒;->ä́($SONG)V", "Lpެ;->a̳()V")
        val end = bind.uniqueReturn("riga locale del brano")
        bind.addInstructions(end, """
            instance-of v0, p0, $SWIPE_QUEUE_HOLDER
            if-nez v0, :done
            iget-object v0, p0, $ITEM_VIEW
            invoke-static {v0, p1, p0}, $SWIPE->bind(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;)V
        """, ExternalLabel("done", bind.implementation!!.instructions[end]))
    }
}
