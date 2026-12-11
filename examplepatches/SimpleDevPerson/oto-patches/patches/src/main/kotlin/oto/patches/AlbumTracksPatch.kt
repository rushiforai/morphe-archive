package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val ALBUM = "Lcom/piyush/music/fragments/detail/album/AlbumDetailFragment;"
private const val ADAPTER = "Lϲ⃬;"
private const val HOLDER = "Lо̸;"
private const val SECTION = "Lcom/piyush/music/models/DetailSection;"
private const val TYPE = "Lcom/piyush/music/models/SectionType;"
private const val PLAYER_SONGS = "$ALBUM->a̜:Ljava/util/List;"
private const val VIEW_TYPE = "$SECTION->getViewType()$TYPE"
private const val SUBMIT = "$ADAPTER->a̧(Ljava/util/List;Ljava/lang/Runnable;)V"
private const val DETAILS = "Lcom/piyush/music/models/Details;->getDetails()Ljava/util/List;"
private const val DRAW_NUMBER = "Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V"
private const val ARRAY_LIST = "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V"
private const val JSON_ADAPTER = "Lcom/piyush/music/rest/lastfm/models/LastFmAlbum_AlbumJsonAdapter;"
private const val JSON_ALBUM = "Lcom/piyush/music/rest/lastfm/models/LastFmAlbum\$Album;"
private const val READER = "Lі٘;"
private const val SKIP_NAME = "$READER->aͅ()V"
private const val SKIP_VALUE = "$READER->a͆()V"
private const val END_OBJECT = "$READER->a̖()V"
private const val METADATA = "Loto/album/AlbumMetadata;"
private const val RUNTIME = "Loto/album/AlbumRuntime;"
private const val MISSING = "Loto/album/AlbumRuntime\$Missing;"
private const val MISSING_TYPE = 100
private const val DOWNLOAD_METADATA = "Li҃;->ă:Z"
private const val IMAGE_SETTINGS = "Lօؔ;"
private const val SUB_SETTINGS = "Lօؑ;"
private const val SETTINGS_RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"

@Suppress("unused")
val albumTracksPatch = patch(
    name = "Brani mancanti negli album",
    description = "Completa gli album con la tracklist online e consente di cercare i brani non disponibili in un servizio esterno.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(catalogExtension)
    extendWith("extensions/album.mpe")
    execute {
        verifyTarget()
        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.root.children("queries").singleOrNull()
                ?: throw PatchException("Visibilità di SpotiFLAC: atteso un solo elemento queries nel manifest di Oto")
            for (name in listOf("com.zarz.spotiflac", "com.zarz.mornye")) {
                if (queries.children("package").none { it.attribute("android:name") == name }) {
                    queries.appendChild("package") { setAttribute("android:name", name) }
                }
            }
        }
        method("opzioni Immagini", IMAGE_SETTINGS, "a̧()Ljava/util/List;", "title_images", "pref_auto_download_metadata")
        val settings = method("pagina Immagini", SUB_SETTINGS, "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V",
            "$SUB_SETTINGS->a̧()Ljava/util/List;", "highlightKey", SETTINGS_RENDER)
        val render = settings.reference("gruppi di Immagini", SETTINGS_RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, Loto/album/MissingTrackLinks;->addSettings(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")

        val response = method("tracklist nella risposta Last.fm", JSON_ADAPTER,
            "fromJson($READER)Ljava/lang/Object;", "$READER->a̓(Lіٖ;)I", SKIP_NAME, SKIP_VALUE, END_OBJECT,
            "$JSON_ALBUM->setName(Ljava/lang/String;)V")
        val skipName = response.reference("campo Last.fm ignorato", SKIP_NAME)
        val skipValue = response.reference("valore Last.fm ignorato", SKIP_VALUE)
        val end = response.reference("fine risposta Last.fm", END_OBJECT)
        val afterSkip = response.implementation!!.instructions[skipValue + 1]
        response.addInstruction(end + 1, "invoke-static {v3}, $METADATA->finish(Ljava/lang/String;)V")
        response.replaceInstruction(skipName, "invoke-static {p1}, $METADATA->readField(Ljava/lang/Object;)Z")
        response.addInstructions(skipName + 1, """
            move-result v9
            if-nez v9, :next_field
            invoke-virtual {p1}, $SKIP_NAME
        """, ExternalLabel("next_field", afterSkip))
        response.addInstruction(0, "invoke-static {}, $METADATA->begin()V")

        val update = method("lista osservata dall'album", "Laۢ;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            PLAYER_SONGS, DETAILS, SUBMIT, DOWNLOAD_METADATA)
        val submit = update.reference("consegna lista album", SUBMIT)
        val args = update.implementation!!.instructions[submit] as FiveRegisterInstruction
        update.addInstructions(submit + 1, """
            sget-boolean v2, $DOWNLOAD_METADATA
            invoke-static {v6, v${args.registerC}, v${args.registerD}, v2}, $RUNTIME->attach(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;Z)V
            const/4 v2, 0x0
        """)
        val destroy = method("chiusura schermata album", ALBUM, "onDestroyView()V", "Lc̷;->onDestroyView()V")
        destroy.addInstruction(0, "invoke-static {p0}, $RUNTIME->detach(Ljava/lang/Object;)V")

        val overflow = method("azioni sull'album locale", ALBUM, "onMenuItemClick(Landroid/view/MenuItem;)Z",
            PLAYER_SONGS, ARRAY_LIST, "Lcom/piyush/music/models/Album;-><init>(Ljava/util/ArrayList;)V")
        val arrayList = overflow.reference("copia locale per azioni album", ARRAY_LIST)
        val source = (overflow.implementation!!.instructions[arrayList] as FiveRegisterInstruction).registerD
        overflow.addInstructions(arrayList - 1, """
            invoke-static {p0, v$source, p1}, $RUNTIME->albumMenuSongs(Ljava/lang/Object;Ljava/util/List;Landroid/view/MenuItem;)Ljava/util/List;
            move-result-object v$source
        """)

        val type = method("tipo riga album", ADAPTER, "a̘(I)I", VIEW_TYPE, "$TYPE->getViewType()I")
        val nativeType = type.reference("tipo riga nativo", VIEW_TYPE)
        val nativeTypeInstruction = type.implementation!!.instructions[nativeType]
        type.addInstructions(nativeType, """
            instance-of v0, p1, $MISSING
            if-eqz v0, :native_type
            const/16 v0, $MISSING_TYPE
            return v0
        """, ExternalLabel("native_type", nativeTypeInstruction))

        val create = method("creazione riga album", ADAPTER, "a̤(Landroid/view/ViewGroup;I)$HOLDER",
            "$TYPE->DiscSeparator:$TYPE", "$HOLDER-><init>(Landroid/view/View;)V")
        val nativeCreate = create.implementation!!.instructions.first()
        create.addInstructions(0, """
            const/16 v0, $MISSING_TYPE
            if-ne p2, v0, :native_row
            invoke-static {p1}, $RUNTIME->missingView(Landroid/view/ViewGroup;)Landroid/view/View;
            move-result-object v1
            new-instance v0, Le̗;
            invoke-direct {v0, v1}, $HOLDER-><init>(Landroid/view/View;)V
            return-object v0
        """, ExternalLabel("native_row", nativeCreate))

        val bind = method("riga brano e numero nell'album", ADAPTER, "a̕($HOLDER" + "Ljava/lang/Object;ILjava/util/List;)V",
            "$SONG->getTrackNumber()I", DRAW_NUMBER, "$HOLDER->à:Landroid/view/View;")
        val draw = bind.reference("numero traccia su riga", DRAW_NUMBER, 0, 3)
        val number = (bind.implementation!!.instructions[draw] as FiveRegisterInstruction).registerD
        bind.addInstructions(draw, """
            invoke-static {p0, p2, v$number}, $RUNTIME->trackNumber(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$number
        """)
        val nativeBind = bind.implementation!!.instructions.first()
        bind.addInstructions(0, """
            instance-of v0, p2, $MISSING
            if-eqz v0, :native_bind
            iget-object v0, p1, $HOLDER->à:Landroid/view/View;
            invoke-static {v0, p2}, $RUNTIME->bindMissing(Landroid/view/View;Ljava/lang/Object;)V
            return-void
        """, ExternalLabel("native_bind", nativeBind))
    }
}
