package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel

private const val SEARCH = "Lcom/piyush/music/fragments/search/SearchFragment;"
private const val VIEW_CREATED = "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V"
private const val ONLINE = "Loto/online/OnlineSearch;"
private const val METADATA = "Loto/online/OnlineMetadata;"
private const val AUDIO = "Loto/online/OnlineAudio;"
private const val SYSTEM_PLAYER = "Lι͟;"
private const val FFMPEG_PLAYER = "Lе͜;"
private const val MEDIA_PLAYER = "Landroid/media/MediaPlayer;"
private const val DATA_SOURCE = "$MEDIA_PLAYER->setDataSource(Landroid/content/Context;Landroid/net/Uri;)V"
private const val PREPARE = "$MEDIA_PLAYER->prepare()V"
private const val ART = "Lаۧ;"
private const val LYRICS = "Lι֧;"
private const val PARSE_LYRICS = "Lι⃦;->a̞(Ljava/lang/String;Z)Lι֡;"
private const val DIFFER = "Le̋;"
private const val SUBMIT = "â(Ljava/util/List;Ljava/lang/Runnable;)V"
private const val NATIVE_PLAY = "Ljި;->a̎(Ljava/util/List;IZI)V"
private const val HEADER = "Lcom/piyush/music/models/SearchHeader;"
private const val HEADER_TEXT = "Landroid/content/res/Resources;->getString(I)Ljava/lang/String;"
private const val QUEUE_STATE = "Loto/online/OnlineQueueState;"
private const val ENCODE_QUEUE = "Lo⃜;->á(Ljava/util/List;)Ljava/lang/String;"
private const val RESTORE_ROWS = "Lo⃮;->à(Ljava/util/List;Ljava/util/Map;)Ljava/util/ArrayList;"
private const val TRACK_TITLE = "Lcom/piyush/music/widget/dynamic/TrackTitleView;"
private const val BADGE = "Loto/online/OnlineBadge;"

@Suppress("unused")
val onlineMusicPatch = patch(
    name = "Ricerca e streaming online",
    description = "Aggiunge una sezione YouTube Music in fondo alla ricerca di Oto e riproduce i risultati nel player nativo.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(catalogExtension)
    extendWith("extensions/online.mpe")
    execute {
        verifyTarget()
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.root.children("application").singleOrNull()
                ?: throw PatchException("Ricerca online: atteso un solo elemento application")
            app.appendChild("provider") {
                setAttribute("android:name", "oto.online.YouTubeAudioProvider")
                setAttribute("android:authorities", "com.piyush.music.oto.online.audio")
                setAttribute("android:exported", "false")
            }
        }
        val search = method("filtri della ricerca nella raccolta", SEARCH, VIEW_CREATED, "La̒;->$VIEW_CREATED",
            "$SEARCH->a̎:Lо⃦;")
        method("campo di ricerca della raccolta", SEARCH, "a̢()Landroid/widget/EditText;")
        search.addInstruction(search.uniqueReturn("aggancio alla ricerca di Oto"),
            "invoke-static/range {p0 .. p1}, $ONLINE->install(Ljava/lang/Object;Landroid/view/View;)V")
        method("risultati locali della ricerca", "Lо⃬;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            "$DIFFER->$SUBMIT", "$SEARCH->a̎:Lо⃦;")
        val submit = method("lista dei risultati della ricerca", DIFFER, SUBMIT,
            "Lаٔ;->ā:Ljava/util/List;", "Lаٔ;->ă:I")
        submit.addInstructions(0, """
            invoke-static {p0, p1}, $ONLINE->decorate(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """)
        val header = method("intestazioni della ricerca", "Lо⃡;", "a̗($HEADER)V",
            "$HEADER->getStringId()I", HEADER_TEXT)
        val headerText = header.reference("testo dell’intestazione della ricerca", HEADER_TEXT)
        val headerRegisters = header.implementation!!.instructions[headerText]
            as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        header.replaceInstruction(headerText,
            "invoke-static {v${headerRegisters.registerC}, v${headerRegisters.registerD}}, $ONLINE->header(Landroid/content/res/Resources;I)Ljava/lang/String;")
        val play = method("riproduzione dalla ricerca", "Laׂ;", "invoke()Ljava/lang/Object;",
            NATIVE_PLAY, "Lо⃦;->a̖()Ljava/util/List;")
        play.replaceInstruction(play.reference("coda dalla ricerca", NATIVE_PLAY),
            "invoke-static {v2, v5, v9, v8}, $ONLINE->play(Ljava/util/List;IZI)V")
        val saveQueue = method("salvataggio metadati della coda online", "Laٔ;", "a̎(Ljava/lang/Object;)Ljava/lang/Object;",
            ENCODE_QUEUE, "Lo⳯;->à:Ljava/util/List;", "Lo⳯;->á:Ljava/util/List;")
        val encodePlaying = saveQueue.reference("salvataggio coda in riproduzione", ENCODE_QUEUE, 0, 2)
        saveQueue.replaceInstruction(encodePlaying,
            "invoke-static {v1, p1}, $QUEUE_STATE->capture(Ljava/util/List;Ljava/util/List;)V")
        saveQueue.addInstruction(encodePlaying + 1, "invoke-static {v1}, $ENCODE_QUEUE")
        val restoreQueue = method("ripristino metadati della coda online", "Lo⃮;", "â(Lϲ̍;)Ljava/lang/Object;",
            RESTORE_ROWS, "Lo⳱;->ã:Ljava/util/ArrayList;", "Lo⳱;->ā:Ljava/util/ArrayList;")
        val restorePlaying = restoreQueue.reference("ripristino coda in riproduzione", RESTORE_ROWS, 0, 2)
        restoreQueue.replaceInstruction(restorePlaying,
            "invoke-static {v0, v2, p1}, $QUEUE_STATE->restore(Ljava/util/List;Ljava/util/List;Ljava/util/Map;)Ljava/util/Map;")
        restoreQueue.addInstructions(restorePlaying + 1, """
            move-result-object p1
            invoke-virtual {p0, v0, p1}, $RESTORE_ROWS
        """)

        val holderBind = "Lοⷡ;->a̙(${SONG}Lо֜;)V"
        val holder = method("tag della sorgente nella riga della coda", "Lo⃐;", "a̞(${ROW}Lо֜;)V",
            "$ROW->getSong()$SONG", holderBind)
        holder.addInstructions(holder.reference("binding del brano in coda", holderBind), """
            iget-object t0, p0, Lοّ;->a̔:Lpܼ;
            check-cast t0, Lp͒;
            iget-object t0, t0, Lp͒;->a̡:$TRACK_TITLE
            invoke-virtual {p1}, $SONG->getPath()Ljava/lang/String;
            move-result-object t1
            invoke-static {t0, t1}, $BADGE->bind(Landroid/view/View;Ljava/lang/String;)V
        """)
        val title = method("sottotitolo della riga del brano", TRACK_TITLE,
            "a̒(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/String;)V",
            "$TRACK_TITLE->a̋:Ljava/lang/CharSequence;", "$TRACK_TITLE->ȃ()V")
        title.addInstructions(0, """
            invoke-static {p0, p2}, $BADGE->subtitle(Landroid/view/View;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
            move-result-object p2
        """)
        val playerInfo = method("riga formato e bitrate del player", "Lp̬;",
            "invoke(Ljava/lang/Object;)Ljava/lang/Object;", "$SONG->getPath()Ljava/lang/String;",
            "Lcom/piyush/music/models/AudioProperties;->getBitrate()Ljava/lang/String;",
            "Lcom/piyush/music/models/AudioProperties;->getSampleRate()Ljava/lang/String;",
            " kb/s  ·  ")
        val format = playerInfo.reference("inizio della riga formato del player", "Lj⃓;->à:Landroid/net/Uri;")
        playerInfo.addInstructions(format, """
            invoke-virtual {p1}, $SONG->getPath()Ljava/lang/String;
            move-result-object v4
            invoke-static {v0, v4}, Loto/online/OnlineAudioInfo;->bind(Landroid/widget/TextView;Ljava/lang/String;)Z
            move-result v4
            if-eqz v4, :local
            return-object v1
        """, ExternalLabel("local", playerInfo.implementation!!.instructions[format]))
        val uri = method("sorgente audio di Song", SONG, "getSongUri()Landroid/net/Uri;",
            "Landroid/provider/MediaStore\$Audio\$Media;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;")
        uri.addInstructions(0, """
            invoke-virtual {p0}, $SONG->getPath()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $ONLINE->streamUri(Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v0
            if-eqz v0, :local
            return-object v0
        """, ExternalLabel("local", uri.implementation!!.instructions.first()))
        val systemPreload = method("precaricamento Android", SYSTEM_PLAYER, "å($SONG)V",
            "$MEDIA_PLAYER->setNextMediaPlayer($MEDIA_PLAYER)V",
            "$SYSTEM_PLAYER->ã($MEDIA_PLAYER$SONG)Z")
        val ffmpegPreload = method("precaricamento FFmpeg", FFMPEG_PLAYER, "å($SONG)V",
            "$FFMPEG_PLAYER->a̅:Landroid/os/Handler;", "Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z")
        for (preload in listOf(systemPreload, ffmpegPreload)) {
            preload.addInstructions(0, """
                if-eqz p1, :original
                invoke-virtual {p1}, $SONG->getPath()Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, $AUDIO->warmIfOnline(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :original
                const/4 p1, 0x0
            """, ExternalLabel("original", preload.implementation!!.instructions.first()))
        }
        val system = method("buffer del player Android per lo streaming", SYSTEM_PLAYER,
            "ã($MEDIA_PLAYER$SONG)Z", DATA_SOURCE, PREPARE,
            "$SYSTEM_PLAYER->a̋:Lօܳ;", "Lօܳ;->getValue()Ljava/lang/Object;")
        val dataSource = system.reference("sorgente audio del player Android", DATA_SOURCE)
        val prepare = system.reference("preparazione del player Android", PREPARE)
        system.addInstructions(dataSource, """
            invoke-static {v1}, $AUDIO->isOnline(Landroid/net/Uri;)Z
            move-result t0
            if-eqz t0, :local
            iget-object t0, p0, $SYSTEM_PLAYER->a̋:Lօܳ;
            invoke-virtual {t0}, Lօܳ;->getValue()Ljava/lang/Object;
            move-result-object t0
            check-cast t0, Landroid/media/AudioAttributes;
            invoke-static {p1, v0, v1, t0}, $AUDIO->prepare(${MEDIA_PLAYER}Landroid/content/Context;Landroid/net/Uri;Landroid/media/AudioAttributes;)V
            goto :ready
        """, ExternalLabel("local", system.implementation!!.instructions[dataSource]),
            ExternalLabel("ready", system.implementation!!.instructions[prepare + 1]))
        val art = method("caricamento copertine dei brani", ART, "loadData(Loۣ;Lϲ֥;)V",
            "$ART->ă:$SONG", "$ART->ā:Ljava/io/InputStream;", "Lϲ֥;->onDataReady(Ljava/lang/Object;)V")
        val artInstructions = art.implementation!!.instructions
        art.addInstructions(0, """
            iget-object v0, p0, $ART->ă:$SONG
            invoke-virtual {v0}, $SONG->getPath()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $ONLINE->streamUri(Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v1
            if-eqz v1, :local
            iget-boolean v1, p0, $ART->a̅:Z
            if-nez v1, :done
            invoke-static {v0}, $METADATA->artwork(Ljava/lang/String;)Ljava/io/InputStream;
            move-result-object v0
            iput-object v0, p0, $ART->ā:Ljava/io/InputStream;
            iget-boolean v1, p0, $ART->a̅:Z
            if-nez v1, :done
            invoke-interface {p2, v0}, Lϲ֥;->onDataReady(Ljava/lang/Object;)V
            :done
            return-void
        """, ExternalLabel("local", artInstructions.first()))
        val rawLyrics = method("sorgente dei testi", LYRICS, "à(${SONG}Li̓;)Ljava/lang/String;",
            "$SONG->getPath()Ljava/lang/String;", PARSE_LYRICS)
        rawLyrics.addInstructions(0, """
            invoke-virtual {p0}, $SONG->getPath()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $ONLINE->streamUri(Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v1
            if-eqz v1, :local
            invoke-static {v0}, $METADATA->lyrics(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            return-object v0
        """, ExternalLabel("local", rawLyrics.implementation!!.instructions.first()))
        val lyrics = method("testo sincronizzato del player", LYRICS, "á(${SONG}Li̓;)Lι֡;",
            "$LYRICS->à(${SONG}Li̓;)Ljava/lang/String;", PARSE_LYRICS)
        lyrics.addInstructions(0, """
            invoke-virtual {p0}, $SONG->getPath()Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, $ONLINE->streamUri(Ljava/lang/String;)Landroid/net/Uri;
            move-result-object v1
            if-eqz v1, :local
            invoke-static {p0, p1}, $LYRICS->à(${SONG}Li̓;)Ljava/lang/String;
            move-result-object v0
            const/4 v1, 0x0
            invoke-static {v0, v1}, $PARSE_LYRICS
            move-result-object v0
            return-object v0
        """, ExternalLabel("local", lyrics.implementation!!.instructions.first()))
    }
}
