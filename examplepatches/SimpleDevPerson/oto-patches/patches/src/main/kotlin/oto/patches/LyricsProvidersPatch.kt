package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EDITOR = "Lcom/piyush/music/fragments/lyrics/EditLyricsFragment;"
private const val VIEW_MODEL = "Leׇ;"
private const val QUERY = "Lcom/piyush/music/models/TitleAndArtist;"
private const val SETTINGS_BASE = "Lօؑ;"
private const val RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val ITEMS = "$SETTINGS_BASE->a̧()Ljava/util/List;"
private const val LYRICS_UI = "Loto/lyrics/LyricsSettings;"

@Suppress("unused")
val lyricsProvidersPatch = patch(
    name = "Fonti dei testi",
    description = "Aggiunge 14 fonti selezionabili e riordinabili per la ricerca dei testi, anche parola per parola.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(catalogExtension)
    extendWith("extensions/lyrics.mpe")
    execute {
        verifyTarget()
        method("sezione In riproduzione", "Lօؚ;", "a̧()Ljava/util/List;", "pref_now_playing_theme")
        method("navigazione delle impostazioni", "Lo͝;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            "Lі⃪;-><init>(Lcom/piyush/music/models/Feature;)V", "Lі⃪;->ā(Ljava/lang/String;)V",
            "Ljⷵ;->ǎ(Ljⷾ;Lј̇;)V")
        val settings = method("render di In riproduzione", SETTINGS_BASE,
            "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V", RENDER, ITEMS, "highlightKey")
        val render = settings.reference("contenitore di In riproduzione", RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, $LYRICS_UI->attach(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")
        val items = settings.reference("caricamento impostazioni In riproduzione", ITEMS)
        settings.addInstructions(items, """
            invoke-static {v$container, p0}, $LYRICS_UI->showPage(Landroid/widget/LinearLayout;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native
            return-void
        """, ExternalLabel("native", settings.implementation!!.instructions[items]))

        method("metadati della ricerca nativa", QUERY, "getTitle()Ljava/lang/String;")
        method("artista della ricerca nativa", QUERY, "getArtist()Ljava/lang/String;")
        method("durata e stato dell'editor", VIEW_MODEL,
            "<init>(${SONG}Landroid/app/Application;Lо͜;Lօܱ;Lϲ⃔;)V",
            "$VIEW_MODEL->ă:$SONG", "$VIEW_MODEL->å:Lj֞;")
        method("risultato della ricerca dei testi", "Lоׇ;", "<init>(Ljava/lang/Object;)V")
        method("errore della ricerca dei testi", "Lоׂ;", "<init>(Ljava/lang/Throwable;)V")
        method("stato della ricerca dei testi", "Lι͍;", "a̿(Ljava/lang/Object;)V")
        val editor = method("invio e risultato della ricerca nativa", "Leֹ;", "invoke(Ljava/lang/Object;)Ljava/lang/Object;",
            "Ljava/lang/Boolean;->booleanValue()Z", "Leֹ;->ā:$EDITOR", "Lօܱ;->a̎(Lј݂;)V",
            "$EDITOR->a̤()$VIEW_MODEL", "$EDITOR->a̫(Z)V", "Lоׇ;->à:Ljava/lang/Object;")
        val hook = editor.reference("editor della richiesta", "Leֹ;->ā:$EDITOR", count = 3) + 1
        val instructions = editor.implementation!!.instructions
        if (instructions[hook].opcode != Opcode.IF_EQZ) throw PatchException("Fingerprint importazione testi: selezione sorgente assente")
        editor.addInstructions(hook, """
            check-cast p1, $QUERY
            invoke-static {v1, p1}, Loto/lyrics/LyricsImport;->start(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :native
            sget-object p1, Lpׁ;->à:Lpׁ;
            return-object p1
        """, ExternalLabel("native", instructions[hook]))
    }
}
