package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val AUDIO = "Lօֹ;"
private const val AUDIO_TOOLS_SETTINGS = "Lօؑ;"
private const val RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val ROWS = "Loto/audiotools/ToolPage;"

private val audioToolsExtension = patch {
    dependsOn(settingsDialogs)
    extendWith("extensions/audiotools.mpe")
    execute {
        verifyTarget()
        val repo = "Lj߬;"
        val songs = "$repo->ä:Lj⃛;"
        val singleton = "$repo->a̍:$repo"
        val snapshot = "Lι͍;->a̖()Ljava/lang/Object;"
        method("repository della libreria attiva", "Liٟ;", "ǎ(Landroid/content/Context;)$repo", singleton)
        method("pubblicazione dei brani di Oto", repo, "á(Ljava/util/List;Lϲ̍;)Ljava/lang/Object;",
            songs, "Lι͍;->a̧(Ljava/lang/Object;)V", "$SONG->getPath()Ljava/lang/String;")
        method("libreria usata dalla ricerca nativa", "Lоⷳ;", "ȁ(Ljava/lang/String;)V", songs, snapshot)
        method("URI locale del brano", SONG, "getSongUri()Landroid/net/Uri;",
            "Landroid/provider/MediaStore\$Audio\$Media;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;")
        val bridge = method("collegamento alla libreria attiva", "Loto/audiotools/OtoLibrary;", "current()Ljava/util/List;")
        val stub = bridge.implementation!!.instructions.size
        bridge.addInstructions(0, """
            sget-object t0, $singleton
            if-eqz t0, :empty
            iget-object t0, t0, $songs
            invoke-virtual {t0}, $snapshot
            move-result-object t0
            check-cast t0, Ljava/util/List;
            :empty
            return-object t0
        """)
        bridge.removeInstructions(bridge.implementation!!.instructions.size - stub, stub)
    }
}

@Suppress("unused")
val replayGainTools = audioTool(
    "Tag ReplayGain", "Legge i tag ReplayGain e li aggiunge ai file audio selezionati, anche in gruppo.",
    "ReplayGainPage", "addReplayGain",
)

@Suppress("unused")
val abxTools = audioTool(
    "Test ABX e compressione", "Confronta alla cieca un brano con una copia AAC e consente di esportare la copia.",
    "AbxPage", "addAbx",
)

private fun audioTool(title: String, summary: String, activity: String, hook: String) = patch(
    name = title,
    description = summary,
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(audioToolsExtension)
    execute {
        verifyTarget()
        method("sezione ReplayGain della scheda Audio", AUDIO, "a̧()Ljava/util/List;",
            "title_audio", "eyebrow_replay_gain")
        val settings = method("render scheda Audio per $title", AUDIO_TOOLS_SETTINGS,
            "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V", "highlightKey", RENDER)
        val render = settings.reference("contenitore scheda Audio per $title", RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        val resume = settings.implementation!!.instructions[render + 1]
        settings.addInstructions(render + 1, """
            instance-of t0, p0, $AUDIO
            if-eqz t0, :done
            invoke-static/range {v$container .. v$container}, $ROWS->$hook(Landroid/widget/LinearLayout;)V
        """, ExternalLabel("done", resume))
        val tagLib = "Lcom/piyush/taglib/TagLib;"
        val metadata = "Lcom/piyush/taglib/Metadata;"
        val io = "Lcom/piyush/music/models/tag/TagLibIO;"
        val picture = "Lcom/piyush/taglib/Picture;"
        method("lettura dei tag nativi", io,
            "readMetadata(Landroid/content/Context;Landroid/net/Uri;Z)$metadata", "$tagLib->getMetadata(IZZ)$metadata")
        method("scrittura dei tag nativi", io, "writeFields(Ljava/io/File;Ljava/util/Map;[BZ)Z",
            "$tagLib->savePropertyMap(ILjava/util/HashMap;)Z", "$tagLib->savePictures(I[$picture)Z")
        method("copertine dei tag nativi", metadata, "getPictures()[$picture")
        for (getter in listOf("getPropertyMap", "getId3v2", "getMp4", "getXiph")) {
            method("mappa $getter dei tag nativi", metadata, "$getter()Ljava/util/HashMap;")
        }
        if (activity == "AbxPage") {
            val image = "Landroid/widget/ImageView;"
            val glide = "Lcom/bumptech/glide/à;"
            val request = "Lо֜;"
            val withView = "$glide->ā(Landroid/view/View;)$request"
            val bind = "Lpֲ;->a̤($image$SONG$request)V"
            method("gestore delle copertine di Oto", glide, "ā(Landroid/view/View;)$request")
            method("caricamento copertina del brano", "Lpֲ;", "a̤($image$SONG$request)V",
                "Li҃;->a̅($request${SONG}Ljava/lang/Integer;I)Lо֒;")
            val cover = method("copertina nel selettore ABX", "Loto/audiotools/LibraryPicker;",
                "bindCover(${image}Ljava/lang/Object;)V")
            val stub = cover.implementation!!.instructions.size
            cover.addInstructions(0, """
                check-cast p1, $SONG
                invoke-static {p0}, $withView
                move-result-object t0
                invoke-static {p0, p1, t0}, $bind
                return-void
            """)
            cover.removeInstructions(cover.implementation!!.instructions.size - stub, stub)
        }
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.root.children("application").singleOrNull()
                ?: throw PatchException("$title: atteso un solo elemento application")
            app.appendChild("activity") {
                setAttribute("android:name", "oto.audiotools.$activity")
                setAttribute("android:exported", "false")
                setAttribute("android:configChanges", "orientation|screenSize|keyboardHidden")
            }
        }
    }
}
