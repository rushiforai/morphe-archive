package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PLAYER_PAGER = "Lcom/piyush/music/widget/viewpager2/ViewPager2;"
private const val SET_ADAPTER = "setAdapter(Lо̝;)V"
private const val SOURCES = "Loto/sources/TrackSources;"
private const val SETTINGS_RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val COVER_IMAGE = "Laۗ;->a̛:Lcom/piyush/music/widget/player/SquareImageView;"

@Suppress("unused")
val trackSourcesPatch = patch(
    name = "Fonti dei brani e Canvas",
    description = "Mostra i Canvas in In riproduzione usando Aura Music, un provider personalizzato o clip locali.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(catalogExtension)
    dependsOn(coverSliding)
    dependsOn(settingsDialogs)
    extendWith("extensions/sources.mpe")
    execute {
        verifyTarget()
        val icon = resourceFile("res/drawable/oto_canvas_film.xml", false)
        icon.parentFile.mkdirs()
        icon.writeText("""
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="17dp" android:height="17dp"
                android:viewportWidth="512" android:viewportHeight="512">
                <path android:fillColor="#FFFFFFFF" android:pathData="$CANVAS_FILM"/>
            </vector>
        """.trimIndent())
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
        method("brano corrente nelle impostazioni Canvas", "Ljި;", "ã()$SONG",
            "Lo͒;->ã:Lo͕;", "Lo͕;->getValue()Ljava/lang/Object;")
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
        method("navigazione di Configura Canvas", "Lo͝;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            "Lі⃪;-><init>(Lcom/piyush/music/models/Feature;)V", "Lі⃪;->ā(Ljava/lang/String;)V",
            "Ljⷵ;->ǎ(Ljⷾ;Lј̇;)V")
        val render = settings.reference("contenitore impostazioni per Canvas", SETTINGS_RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, $SOURCES->addSettings(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")
        settings.addInstructions(render, """
            invoke-virtual {p0}, Landroidx/fragment/app/ǎ;->getArguments()Landroid/os/Bundle;
            move-result-object t0
            invoke-static {v$container, t0}, Loto/sources/CanvasSettingsPage;->show(Landroid/widget/LinearLayout;Landroid/os/Bundle;)Z
            move-result t0
            if-eqz t0, :native
            return-void
        """, ExternalLabel("native", settings.implementation!!.instructions[render]))
        events.addInstruction(0,
            "invoke-static/range {p0 .. p1}, $SOURCES->onEvent(Landroid/app/Service;Ljava/lang/String;)V")
        stop.addInstruction(0, "invoke-static {}, $SOURCES->onStop()V")
    }
}

// Film, Font Awesome Free 6.7.2 by Fonticons, Inc. (CC BY 4.0).
private const val CANVAS_FILM =
    "M0 96C0 60.7 28.7 32 64 32l384 0c35.3 0 64 28.7 64 64l0 320c0 35.3-28.7 64-64 64L64 480c-35.3 0-64-28.7-64-64L0 96z" +
    "M48 368l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16l-32 0c-8.8 0-16 7.2-16 16z" +
    "m368-16c-8.8 0-16 7.2-16 16l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16l-32 0z" +
    "M48 240l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16l-32 0c-8.8 0-16 7.2-16 16z" +
    "m368-16c-8.8 0-16 7.2-16 16l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16l-32 0z" +
    "M48 112l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16L64 96c-8.8 0-16 7.2-16 16z" +
    "M416 96c-8.8 0-16 7.2-16 16l0 32c0 8.8 7.2 16 16 16l32 0c8.8 0 16-7.2 16-16l0-32c0-8.8-7.2-16-16-16l-32 0z" +
    "M160 128l0 64c0 17.7 14.3 32 32 32l128 0c17.7 0 32-14.3 32-32l0-64c0-17.7-14.3-32-32-32L192 96c-17.7 0-32 14.3-32 32z" +
    "m32 160c-17.7 0-32 14.3-32 32l0 64c0 17.7 14.3 32 32 32l128 0c17.7 0 32-14.3 32-32l0-64c0-17.7-14.3-32-32-32l-128 0z"
