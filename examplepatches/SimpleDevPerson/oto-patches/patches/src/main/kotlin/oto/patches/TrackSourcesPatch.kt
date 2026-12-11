package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PLAYER_PAGER = "Lcom/piyush/music/widget/viewpager2/ViewPager2;"
private const val SET_ADAPTER = "setAdapter(Lо̝;)V"
private const val SOURCES = "Loto/sources/TrackSources;"
private const val SETTINGS_RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val COVER_IMAGE = "Laۗ;->a̛:Lcom/piyush/music/widget/player/SquareImageView;"

@Suppress("unused")
val trackSourcesPatch = patch(
    name = "Fonti dei brani e Canvas",
    description = "Mostra i Canvas di Spotify o le clip locali in In riproduzione.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(catalogExtension)
    dependsOn(coverSliding)
    extendWith("extensions/sources.mpe")
    execute {
        verifyTarget()
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").singleOrNull()
                ?: throw PatchException("Importazione Canvas: atteso un solo elemento application")
            application.appendChild("activity") {
                setAttribute("android:name", "oto.sources.CanvasPicker")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            }
        }
        val art = method("paginatore copertine In riproduzione", PLAYER_PAGER, SET_ADAPTER,
            "Landroidx/recyclerview/widget/RecyclerView;->$SET_ADAPTER", "$PLAYER_PAGER->á()V")
        val events = method("brano e stato del servizio", SERVICE, "a̒(Ljava/lang/String;)V",
            "com.piyush.music.metachanged", "com.piyush.music.playstatechanged")
        val stop = method("chiusura del servizio per Canvas", SERVICE, "onDestroy()V", "$SERVICE->a̛()V")
        method("brano attivo per le fonti", SERVICE, "a̋()$SONG", "$ROW->getSong()$SONG")
        method("riproduzione attiva per Canvas", SERVICE, "a̔()Z", "Lo̤;->ǎ()Z")
        method("posizione del file locale per Canvas", SONG, "getPath()Ljava/lang/String;", "$SONG->path:Ljava/lang/String;")
        method("album del file locale per Canvas", SONG, "getAlbumName()Ljava/lang/String;", "$SONG->albumName:Ljava/lang/String;")
        val bind = method("associazione del brano alla copertina", "Laۖ;", "ǎ(Lо̸;ILjava/util/List;)V",
            "$ROW->getSong()$SONG", COVER_IMAGE)
        val coverSong = bind.reference("brano della pagina copertina", "$ROW->getSong()$SONG")
        bind.addInstructions(coverSong + 2, """
            invoke-virtual {p1}, $SONG->getId()J
            move-result-wide v0
            move-object p2, p3
            check-cast p2, Laۗ;
            iget-object p2, p2, $COVER_IMAGE
            invoke-static {p2, v0, v1}, $SOURCES->bindCover(Landroid/view/View;J)V
        """)
        art.addInstruction(art.uniqueReturn("installazione del Canvas"),
            "invoke-static/range {p0 .. p0}, $SOURCES->install(Landroid/view/ViewGroup;)V")
        val player = method("radice di In riproduzione", "Lc͛;", "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V",
            "La̒;->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V", "$PLAYER_PAGER->$SET_ADAPTER",
            "Laۖ;-><init>(Lо֜;Landroid/content/Context;Lcom/piyush/music/models/NowPlayingTheme;)V")
        player.addInstruction(0,
            "invoke-static/range {p1 .. p1}, $SOURCES->installFromRoot(Landroid/view/View;)V")
        val settings = method("impostazioni In riproduzione per Canvas", "Lօؑ;",
            "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V", SETTINGS_RENDER, "highlightKey")
        val render = settings.reference("contenitore impostazioni per Canvas", SETTINGS_RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, $SOURCES->addSettings(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")
        events.addInstruction(0,
            "invoke-static/range {p0 .. p1}, $SOURCES->onEvent(Landroid/app/Service;Ljava/lang/String;)V")
        stop.addInstruction(0, "invoke-static {}, $SOURCES->onStop()V")
    }
}
