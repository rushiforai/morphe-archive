package oto.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val GLOW_PLAYER = "Lιۗ;"
private const val SETTINGS_PAGE = "Lօؑ;"
private const val RENDER = "Lc̋;->ạ(Landroid/widget/LinearLayout;Ljava/util/List;Lіⷮ;)V"
private const val VIEW_CREATED = "onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V"
private const val CONTROLS = "Lcom/piyush/music/fragments/player/mainplayer/controls/PlayerControlsMD3Fragment;"
private const val CLASSIC_CONTROLS = "Lcom/piyush/music/fragments/player/mainplayer/controls/PlayerControlsFragment;"
private const val SEEK_BAR = "Lcom/piyush/music/widget/MediaSeekBar;"
private const val TRACK_SEGMENT = "a\u0300(Landroid/graphics/Canvas;FFFFFFLandroid/graphics/Paint;)V"
private const val ELAPSED_PAINT = "$SEEK_BAR->a\u030f:Landroid/graphics/Paint;"
private const val CLASSIC_SEEK = "$CLASSIC_CONTROLS->ȁ:$SEEK_BAR"
private const val WAVE_FACTORY = "Liͧ;->a̕(Lcom/piyush/music/widget/MediaSeekBar;)V"
private const val WAVE = "Lօ̻;"
private const val PLAY_ICON = "Lo̠;"
private const val DRAW = "draw(Landroid/graphics/Canvas;)V"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val PLAYBACK = "Loto/glow/GlowPlayback;"

@Suppress("unused")
val nowPlayingGlowPatch = patch(
    name = "Personalizzazione tema Glow",
    description = "Aggiunge una barra ondulata selezionabile e icone arrotondate per il tema Glow di In riproduzione.",
    default = false,
) {
    compatibleWith(otoTarget)
    dependsOn(coverSliding)
    extendWith("extensions/glow.mpe")
    execute {
        verifyTarget()
        method("chiave della preferenza del volume", "Lօؚ;", "<clinit>()V", "pref_show_volume_bar")
        method("impostazioni In riproduzione", "Lօؚ;", "a̧()Ljava/util/List;",
            "pref_now_playing_theme", "title_now_playing", "Loُ;-><init>(Lοֳ;ILjava/lang/Integer;Lι͍;Lj⃛;Li̓;I)V")
        val settings = method("render delle impostazioni In riproduzione", SETTINGS_PAGE, VIEW_CREATED, RENDER,
            "$SETTINGS_PAGE->a̧()Ljava/util/List;", "highlightKey")
        val render = settings.reference("gruppi di In riproduzione", RENDER)
        val container = (settings.implementation!!.instructions[render] as FiveRegisterInstruction).registerC
        settings.addInstruction(render + 1,
            "invoke-static {v$container, p0}, Loto/glow/GlowSettings;->addSection(Landroid/widget/LinearLayout;Ljava/lang/Object;)V")

        method("schermata Glow", GLOW_PLAYER, VIEW_CREATED, "Landroid/view/ViewStub;->inflate()Landroid/view/View;",
            "Li֝;-><init>(Lо֜;Landroid/content/Context;Lіⷦ;Lcom/piyush/music/widget/dynamic/GlowingBackgroundView;)V")
        val controls = method("controlli del player Glow", CONTROLS, VIEW_CREATED, WAVE_FACTORY,
            "Lіޮ;->ḁ:Lcom/piyush/music/widget/MediaSeekBar;", "Lіޮ;->a̝:Landroid/widget/ImageButton;")
        val exit = controls.uniqueReturn("controlli del player Glow")
        controls.addInstructions(exit, """
            move-object/from16 v0, p0
            invoke-virtual {v0}, Landroidx/fragment/app/ǎ;->getParentFragment()Landroidx/fragment/app/ǎ;
            move-result-object v1
            instance-of v1, v1, $GLOW_PLAYER
            if-eqz v1, :done
            invoke-virtual {v0}, Landroidx/fragment/app/ǎ;->getView()Landroid/view/View;
            move-result-object v0
            invoke-static {v0}, $PLAYBACK->attach(Landroid/view/View;)V
        """, ExternalLabel("done", controls.implementation!!.instructions[exit]))

        val classic = method("controlli classici del player Glow", CLASSIC_CONTROLS, VIEW_CREATED, CLASSIC_SEEK,
            "Ljޫ;-><init>(Lcom/piyush/music/activities/base/MusicServiceViewModel;${SEEK_BAR}Loٟ;Lіⷮ;Landroid/widget/TextView;Landroid/widget/TextView;)V",
            "$CLASSIC_CONTROLS->å:Landroid/widget/ImageButton;")
        val classicExit = classic.uniqueReturn("controlli classici del player Glow")
        classic.addInstructions(classicExit, """
            move-object/from16 v0, p0
            invoke-virtual {v0}, Landroidx/fragment/app/ǎ;->getParentFragment()Landroidx/fragment/app/ǎ;
            move-result-object v1
            instance-of v1, v1, $GLOW_PLAYER
            if-eqz v1, :done
            iget-object v1, v0, $CLASSIC_SEEK
            invoke-virtual {v1}, Landroid/widget/SeekBar;->getProgressDrawable()$DRAWABLE
            move-result-object v2
            invoke-static {v1}, $WAVE_FACTORY
            invoke-virtual {v0}, Landroidx/fragment/app/ǎ;->getView()Landroid/view/View;
            move-result-object v0
            invoke-static {v0, v2}, $PLAYBACK->attachClassic(Landroid/view/View;$DRAWABLE)V
        """, ExternalLabel("done", classic.implementation!!.instructions[classicExit]))

        val wave = method("disegno della barra ondulata", WAVE, DRAW, "$WAVE->ȁ:Z",
            "$WAVE->à:Landroid/graphics/Paint;", "$WAVE->á:Landroid/graphics/Paint;")
        wave.addInstructions(0, """
            move-object/from16 v0, p0
            move-object/from16 v1, p1
            iget-object v2, v0, $WAVE->à:Landroid/graphics/Paint;
            iget-object v3, v0, $WAVE->á:Landroid/graphics/Paint;
            invoke-static {v0, v1, v2, v3}, $PLAYBACK->drawTrack(${DRAWABLE}Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/Paint;)Z
            move-result v0
            if-eqz v0, :native
            return-void
        """, ExternalLabel("native", wave.implementation!!.instructions[0]))
        method("colori dei segmenti di MediaSeekBar", SEEK_BAR, "onDraw(Landroid/graphics/Canvas;)V", ELAPSED_PAINT,
            "$SEEK_BAR->a\u0310:Landroid/graphics/Paint;", "$SEEK_BAR->$TRACK_SEGMENT")
        val trackSegment = method("disegno dei segmenti della barra custom MediaSeekBar", SEEK_BAR,
            TRACK_SEGMENT, "Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V",
            "Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;[FLandroid/graphics/Path\$Direction;)V")
        trackSegment.addInstructions(0, """
            iget-object v0, p0, $ELAPSED_PAINT
            if-ne p8, v0, :native
            invoke-static/range {p0 .. p8}, $PLAYBACK->drawSquigglySegment(Landroid/widget/SeekBar;Landroid/graphics/Canvas;FFFFFFLandroid/graphics/Paint;)Z
            move-result v0
            if-eqz v0, :native
            return-void
        """, ExternalLabel("native", trackSegment.implementation!!.instructions[0]))

        val level = method("aggiornamento della barra Glow a player in pausa", WAVE, "onLevelChange(I)Z", "$WAVE->ȁ:Z")
        level.addInstructions(0, """
            invoke-static {p0}, $PLAYBACK->shouldInvalidateLevel($DRAWABLE)Z
            move-result p1
            if-eqz p1, :native
            return p1
        """, ExternalLabel("native", level.implementation!!.instructions[0]))

        val waveState = "$WAVE->ȁ:Z"
        val observer = method("stato di riproduzione della barra MD3", "Lϲ͐;",
            "invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", waveState, "$WAVE->ă:J")
        val stateWrite = observer.implementation!!.instructions.indices.singleOrNull { index ->
            val instruction = observer.implementation!!.instructions[index]
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == waveState
        } ?: throw PatchException("Fingerprint stato della barra MD3: scrittura assente o ambigua")
        val stateRegisters = observer.implementation!!.instructions[stateWrite] as TwoRegisterInstruction
        observer.addInstruction(stateWrite + 1,
            "invoke-static {v${stateRegisters.registerB}, v${stateRegisters.registerA}}, $PLAYBACK->trackState(${DRAWABLE}Z)V")
        val playback = method("stato di Riproduci/Pausa del player classico", PLAY_ICON, "à(ZZ)V",
            "$PLAY_ICON->å:Z", "$PLAY_ICON->á()V")
        playback.addInstruction(0, "invoke-static {p0, p1}, $PLAYBACK->playIconState(${DRAWABLE}Z)V")
    }
}
