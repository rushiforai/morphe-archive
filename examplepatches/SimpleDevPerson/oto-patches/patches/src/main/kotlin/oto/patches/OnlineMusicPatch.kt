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
