package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val PLAYBACK = "Loto/lastfm/Playback;"
private const val UI = "Loto/lastfm/Settings;"
private const val SUB_SETTINGS = "Lօؑ;"
private const val AUDIO_SETTINGS = "Lօֹ;"
private const val SUB_SETTINGS_ITEMS = "$SUB_SETTINGS->a̧()Ljava/util/List;"
private const val FRAGMENT_ARGS = "Landroidx/fragment/app/ǎ;->getArguments()Landroid/os/Bundle;"
private const val SETTINGS_RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val REMOVE_FAVORITE = "Lo֠;->â(ILjava/util/List;)V"
private const val FAVORITE_TRANSACTION = "Lpֲ;->a̟(Lо٘;ZZLi̓;)Ljava/lang/Object;"
private const val STATS = "Lcom/piyush/music/fragments/stats/ListeningStatsFragment;"
private const val STATS_CREATE = "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V"
private const val STATS_SUPER = "Lc͔;->$STATS_CREATE"

@Suppress("unused")
val lastFmPatch = patch(
    name = "Scrobbling Last.fm",
    description = "Collega Last.fm, registra gli ascolti dei brani locali e mostra le statistiche dell’account.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(settingsDialogs)
    extendWith("extensions/lastfm.mpe")
    execute {
        verifyTarget()
        val create = method("avvio servizio", SERVICE, "onCreate()V", "queueState", "PlaybackHandler")
        val destroy = method("arresto servizio", SERVICE, "onDestroy()V", "$SERVICE->a̛()V")
        val event = method("eventi playback", SERVICE, "a̒(Ljava/lang/String;)V",
            "com.piyush.music.metachanged", "com.piyush.music.playstatechanged", "Lpͮ;->UNKNOWN:Lpͮ;")
        val seek = method("seek", SERVICE, "a̮(I)I", "Lo̤;->a̍(I)I")
        method("posizione", SERVICE, "a̐()I", "Lo̤;->position()I")
        method("stato audio", SERVICE, "a̔()Z", "Lo̤;->ǎ()Z")
        method("brano corrente", SERVICE, "a̋()$SONG", "$ROW->getSong()$SONG")
        method("scheda Audio", AUDIO_SETTINGS, "a̧()Ljava/util/List;",
            "title_audio", "eyebrow_replay_gain", "pref_fade_in_fade_out_duration")
        method("lettore icone vettoriali", "Lр͞;", "ȃ(Ljava/lang/String;)Landroid/graphics/Path;", "Error in parsing ")
        method("navigazione impostazioni", "Lo͝;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            "Lі⃪;-><init>(Lcom/piyush/music/models/Feature;)V", "Lі⃪;->ā(Ljava/lang/String;)V", "Ljⷵ;->ǎ(Ljⷾ;Lј̇;)V")
        val settings = method("contenitore pagina Audio", SUB_SETTINGS, "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V",
            "highlightKey", SUB_SETTINGS_ITEMS, FRAGMENT_ARGS, SETTINGS_RENDER)
        val statistics = method("schermata Statistiche", STATS, STATS_CREATE, STATS_SUPER,
            "Lἰ;->a̳:Lcom/piyush/music/widget/stats/SegmentedControlView;")
        val statsEntry = statistics.reference("inizializzazione Statistiche", STATS_SUPER)
        statistics.addInstruction(statsEntry + 1,
            "invoke-static/range {p1 .. p1}, Loto/lastfm/Stats;->attach(Landroid/view/View;)V")
        val render = settings.reference("render scheda Audio", SETTINGS_RENDER)
        val receiver = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        val favorite = method("aggiunta e rimozione dai preferiti", "Lj⃓;", "å(Landroid/content/Context;$SONG)V",
            REMOVE_FAVORITE, "Lo֠;->à(ILjava/util/List;)V", FAVORITE_TRANSACTION)
        val insertFavorite = favorite.reference("commit aggiunta ai preferiti", FAVORITE_TRANSACTION, 1, 2)
        favorite.addInstruction(insertFavorite + 1,
            "invoke-static {p0, p1, v4}, $PLAYBACK->favorite(Landroid/content/Context;Ljava/lang/Object;Z)V")
        val deleteFavorite = favorite.reference("commit rimozione dai preferiti", REMOVE_FAVORITE)
        favorite.addInstruction(deleteFavorite + 1,
            "invoke-static {p0, p1, v7}, $PLAYBACK->favorite(Landroid/content/Context;Ljava/lang/Object;Z)V")
        create.addInstruction(create.uniqueReturn("avvio servizio"), "invoke-static/range {p0 .. p0}, $PLAYBACK->attach(Landroid/app/Service;)V")
        destroy.addInstruction(0, "invoke-static/range {p0 .. p0}, $PLAYBACK->detach(Landroid/app/Service;)V")
        event.addInstruction(0, "invoke-static/range {p0 .. p1}, $PLAYBACK->event(Landroid/app/Service;Ljava/lang/String;)V")
        seek.addInstruction(0, "invoke-static/range {p0 .. p0}, $PLAYBACK->seek(Landroid/app/Service;)V")
        val afterRender = settings.implementation!!.instructions[render + 1]
        settings.addInstructions(render + 1, """
            instance-of v0, p0, $AUDIO_SETTINGS
            if-eqz v0, :after_audio
            invoke-static {v$receiver, p0}, $UI->addLastFmSection(Landroid/widget/LinearLayout;Ljava/lang/Object;)V
        """, ExternalLabel("after_audio", afterRender))

        // The lyrics patch can jump directly to the native item call when its page is inactive.
        // Put this check after that call and its move-result so both page checks run.
        val afterItems = settings.reference("caricamento opzioni Audio", SUB_SETTINGS_ITEMS) + 2
        val nativeItems = settings.implementation!!.instructions[afterItems]
        settings.addInstructions(afterItems, """
            instance-of v0, p0, $AUDIO_SETTINGS
            if-eqz v0, :native_audio
            invoke-virtual {p0}, $FRAGMENT_ARGS
            move-result-object v0
            invoke-static {v$receiver, v0}, $UI->showPage(Landroid/widget/LinearLayout;Landroid/os/Bundle;)Z
            move-result v0
            if-eqz v0, :native_audio
            return-void
        """, ExternalLabel("native_audio", nativeItems))
    }
}
