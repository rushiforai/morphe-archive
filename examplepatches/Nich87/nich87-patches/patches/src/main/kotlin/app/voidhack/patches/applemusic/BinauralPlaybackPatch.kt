package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BINAURAL = "Lapp/voidhack/extension/applemusic/quality/HeadphoneBinaural;"
private const val SETTINGS = "Lapp/voidhack/extension/applemusic/quality/BinauralSettings;"
private const val PLAYER = "Lcom/apple/android/music/playback/player/"
private const val CONTEXT = "${PLAYER}MediaPlayerContext;"
private const val BASE = "${PLAYER}BaseMediaPlayerContext;"
private const val SELECTOR = "${PLAYER}PlayerTrackSelector;"
private const val STORE = "Lcom/apple/android/music/playback/configurations/PlaybackStoreConfiguration;"
private const val GROUP = "Lcom/google/android/exoplayer2/source/TrackGroup;"
private const val GROUPS = "Lcom/google/android/exoplayer2/source/TrackGroupArray;"
private const val PARAMS = "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector\$Parameters;"
private const val SCORE = "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector\$AudioTrackScore;"
private const val LIST = "Ljava/util/ArrayList;"
private const val SPATIAL = "Lapp/voidhack/extension/applemusic/quality/SpatialRenditions;"
private const val SONG = "Lcom/apple/android/music/playback/model/PlayerMediaItem;"
private const val PREFER_BINAURAL = "$BINAURAL->voidhackPreferBinaural($CONTEXT)Z"

private object MusicAudioSettings : Fingerprint(
    definingClass = "Lcom/apple/android/music/settings2/model/SettingsViewModel;",
    name = "getAudioCategory",
    returnType = "Lcom/apple/android/music/settings2/model/b\$a;",
)

private object SelectMusicTracks : Fingerprint(
    definingClass = SELECTOR,
    name = "selectAudioTrackWithSettings",
    parameters = listOf(GROUPS, "[[I", PARAMS,
        "Lcom/google/android/exoplayer2/source/MediaSource\$MediaPeriodId;"),
    returnType = "Landroid/util/Pair;",
)

internal val binauralStreamsPatch = bytecodePatch {
    dependsOn(audioQualityBasePatch)
    execute {
        reportPlayingRendition()
        requestBinauralStreams()
        selectCachedRendition()
        selectBinauralTracks()
    }
}

internal fun BytecodePatchContext.installBinauralSettings() {
    val activity = mutableClassDefBy("Lcom/apple/android/music/common/BaseActivityFragment;").methods.single {
        it.name == "getActivity" && it.parameterTypes.isEmpty() && it.returnType == "Landroid/app/Activity;"
    }
    val created = LibrarySettingsCreated.method
    check(created.implementation!!.registerCount > created.parameterTypes.size + 1)
    created.addInstructions(0, """
        invoke-virtual/range {p0 .. p0}, $activity
        move-result-object v0
        invoke-static {v0}, $SETTINGS->attach(Landroid/app/Activity;)V
    """)
    val audio = MusicAudioSettings.method
    val category = audio.instructions.indices.single { i ->
        val call = (audio.instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == audio.returnType && call.name == "<init>" &&
            call.parameterTypes == listOf("Ljava/lang/String;", "Ljava/util/List;", "Ljava/lang/CharSequence;", "I")
    }
    val rows = (audio.instructions[category] as FiveRegisterInstruction).registerE
    audio.addInstructions(category, """
        invoke-static/range {v$rows .. v$rows}, $SETTINGS->withPreference(Ljava/util/List;)Ljava/util/List;
        move-result-object v$rows
    """)
}

private fun BytecodePatchContext.requestBinauralStreams() {
    val extension = mutableClassDefBy(BINAURAL)
    extension.addQualityHelperMethod(
        "voidhackPreferBinaural", listOf(CONTEXT), "Z", 2, AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        """
            invoke-interface {p0}, $CONTEXT->canMakeNetworkRequestWithCurrentConditions()Z
            move-result v0
            if-eqz v0, :unavailable
            invoke-interface {p0}, $CONTEXT->getPlaybackStoreConfiguration()$STORE
            move-result-object v0
            if-eqz v0, :unavailable
            invoke-interface {v0}, $STORE->isEnhancedAudioEnabled()Z
            move-result v0
            if-eqz v0, :unavailable
            invoke-interface {p0}, $CONTEXT->getApplicationContext()Landroid/content/Context;
            move-result-object v0
            invoke-static {v0}, $BINAURAL->preferForOutput(Landroid/content/Context;)Z
            move-result v0
            return v0
            :unavailable
            const/4 v0, 0
            return v0
        """,
    )
    val base = mutableClassDefBy(BASE)
    val hls = base.methods.single { it.name == "isHlsStreamingEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z" }
    val variant = base.methods.single { it.name == "getHlsVariant" && it.parameterTypes == listOf("Z") && it.returnType == "I" }
    for (method in listOf(hls, variant)) {
        check(method.implementation!!.registerCount > method.parameterTypes.size + 1)
        val streamingVariant = method === variant
        method.addInstructionsWithLabels(0, """
            ${if (streamingVariant) "if-nez p1, :native" else ""}
            invoke-static/range {p0 .. p0}, $PREFER_BINAURAL
            move-result v0
            if-eqz v0, :native
            const/4 v0, ${if (streamingVariant) 4 else 1}
            return v0
        """, ExternalLabel("native", method.getInstruction(0)))
    }
}

private fun BytecodePatchContext.selectCachedRendition() {
    val format = mutableClassDefBy("${PLAYER}HlsFormat;")
    val extensions = mutableClassDefBy(BINAURAL)
    for ((stub, getter) in listOf("cachedAudioGroup" to "getAudioGroupId", "cachedCodecs" to "getCodecs")) {
        val method = format.methods.single {
            it.name == getter && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        }
        extensions.methods.single { it.name == stub }.addInstructions(0, """
            check-cast p0, ${format.type}
            invoke-virtual {p0}, $method
            move-result-object p0
            return-object p0
        """)
    }

    // Apple pins a cache hit to one rendition before the track selector runs. Filter only its
    // online lookup. A cache miss reopens the full streaming manifest, preserving offline playback.
    val cache = mutableClassDefBy("${PLAYER}cache/hls/MediaHlsAssetCache;")
    val preferred = cache.methods.single {
        it.name == "getPlaylistManifestPreferred" && it.parameterTypes == listOf("J", "Ljava/util/Map;", "I") &&
            it.returnType == "Ljava/lang/String;"
    }
    check(preferred.implementation!!.registerCount >= 9)
    preferred.addInstructions(0, """
        move-object/from16 v0, p0
        iget-object v0, v0, ${cache.type}->playerContext:$CONTEXT
        invoke-static {v0}, $PREFER_BINAURAL
        move-result v0
        move-object/from16 v1, p3
        move-wide/from16 v2, p1
        invoke-static {v2, v3, v1, v0}, $BINAURAL->cachedVariants(JLjava/util/Map;Z)Ljava/util/Map;
        move-result-object p3
    """)
}

private fun BytecodePatchContext.selectBinauralTracks() {
    val selector = SelectMusicTracks.classDef
    val isBinaural = selector.methods.single {
        it.name == "isBinaural" && it.parameterTypes == listOf(EXO_FORMAT) && it.returnType == "Z"
    }
    val formatSupport = selector.methods.single {
        it.name == "getFormatSupport" && it.parameterTypes == listOf("I") && it.returnType == "I"
    }
    selector.addQualityHelperMethod(
        "voidhackFindBinauralGroup", listOf(GROUPS, "[[I", PARAMS, LIST), "I", 12, AccessFlags.PRIVATE.value,
        """
            const/4 v4, 0
            :group
            iget v1, p1, $GROUPS->length:I
            if-ge v4, v1, :fallback
            invoke-virtual {p1, v4}, $GROUPS->get(I)$GROUP
            move-result-object v5
            aget-object v6, p2, v4
            const/4 v0, 0
            :next
            iget v1, v5, $GROUP->length:I
            if-ge v0, v1, :end_group
            aget v2, v6, v0
            invoke-static {v2}, $formatSupport
            move-result v1
            const/4 v3, 4
            if-ne v1, v3, :advance
            invoke-virtual {v5, v0}, $GROUP->getFormat(I)$EXO_FORMAT
            move-result-object v1
            invoke-static {v1}, $isBinaural
            move-result v3
            if-eqz v3, :advance
            iget-boolean v3, p3, $PARAMS->exceedAudioConstraintsIfNecessary:Z
            if-nez v3, :add
            new-instance v3, $SCORE
            invoke-direct {v3, v1, p3, v2}, $SCORE-><init>(${EXO_FORMAT}${PARAMS}I)V
            iget-boolean v3, v3, $SCORE->isWithinConstraints:Z
            if-eqz v3, :advance
            :add
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v1
            invoke-virtual {p4, v1}, $LIST->add(Ljava/lang/Object;)Z
            :advance
            add-int/lit8 v0, v0, 1
            goto :next
            :end_group
            invoke-virtual {p4}, $LIST->isEmpty()Z
            move-result v0
            if-eqz v0, :found
            add-int/lit8 v4, v4, 1
            goto :group
            :found
            return v4
            :fallback
            const/4 v0, -1
            return v0
        """,
    )

    selector.addQualityHelperMethod(
        "voidhackChooseBinauralGroup", listOf(SONG, LIST, "I", "Z"), "I", 8, AccessFlags.PRIVATE.value,
        """
            iget-object v0, p0, $SELECTOR->playerContext:$CONTEXT
            invoke-static {v0}, $PREFER_BINAURAL
            move-result v0
            if-eqz p1, :skip_report
            invoke-interface {p1}, $SONG->getPlaybackStoreId()Ljava/lang/String;
            move-result-object v1
            invoke-static {v1, p3, v0}, $SPATIAL->onCandidates(Ljava/lang/String;IZ)V
            :skip_report
            if-eqz v0, :native
            if-eqz p4, :stream
            invoke-static {}, Lapp/voidhack/extension/applemusic/quality/PlaybackQualitySwitch;->mode()I
            move-result v1
            const/4 v2, 3
            if-ne v1, v2, :native
            :stream
            return p3
            :native
            invoke-virtual {p2}, $LIST->clear()V
            const/4 v0, -1
            return v0
        """,
    )

    // Start the native loop at the first group with playable binaural tracks, even when ordinary
    // AAC appears in an earlier group. A negative result resumes the original loop.
    val select = SelectMusicTracks.method
    val currentItem = select.instructions.indices.single { i ->
        val call = (select.instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == SELECTOR && call.name == "getCurrentItem" && call.returnType == SONG
    }
    val itemResult = select.getInstruction(currentItem + 1)
    check(itemResult.opcode == Opcode.MOVE_RESULT_OBJECT)
    val itemRegister = (itemResult as OneRegisterInstruction).registerA
    val download = select.instructions.indices.single { i ->
        val call = (select.instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == SELECTOR && call.name == "getDownloadedAdaptiveVariants" &&
            call.parameterTypes == listOf(GROUP, "[I", PARAMS) && call.returnType == LIST
    }
    val branch = select.getInstruction(download - 1)
    val result = select.getInstruction(download + 1)
    check(branch.opcode == Opcode.IF_EQZ && result.opcode == Opcode.MOVE_RESULT_OBJECT)
    val downloaded = (branch as OneRegisterInstruction).registerA
    val list = (result as OneRegisterInstruction).registerA
    val groupGet = select.instructions.indices.single { i ->
        val call = (select.instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
        i < download && call?.definingClass == GROUPS && call.name == "get" && call.returnType == GROUP
    }
    val loopIndex = (select.instructions[groupGet] as FiveRegisterInstruction).registerD
    val initialize = groupGet - 3
    val start = select.getInstruction(initialize)
    check(start.opcode == Opcode.MOVE && (start as OneRegisterInstruction).registerA == loopIndex)
    check(select.instructions[initialize + 1].opcode == Opcode.IGET && select.instructions[initialize + 2].opcode == Opcode.IF_GE)
    select.addInstructionsWithLabels(initialize, """
        invoke-direct {p0, p1, p2, p3, v$list}, $SELECTOR->voidhackFindBinauralGroup(${GROUPS}[[I$PARAMS$LIST)I
        move-result v$loopIndex
        invoke-direct {p0, v$itemRegister, v$list, v$loopIndex, v$downloaded}, $SELECTOR->voidhackChooseBinauralGroup($SONG${LIST}IZ)I
        move-result v$loopIndex
        if-ltz v$loopIndex, :native
        const/4 v$downloaded, 0
        goto :loop
    """, ExternalLabel("native", start), ExternalLabel("loop", select.getInstruction(initialize + 1)))
}

private fun BytecodePatchContext.reportPlayingRendition() {
    val player = mutableClassDefBy(EXO_PLAYER)
    val item = "Lcom/apple/android/music/playback/model/PlayerQueueItem;"
    val media = "Lcom/apple/android/music/playback/model/PlayerMediaItem;"
    player.addQualityHelperMethod(
        "voidhackReportCurrentItem", emptyList(), "V", 6, AccessFlags.PRIVATE.value,
        """
            const/4 v4, 0
            const-wide/16 v0, -1
            const/4 v2, 0
            invoke-virtual {p0}, $EXO_PLAYER->getCurrentItem()$item
            move-result-object v3
            if-eqz v3, :report
            invoke-interface {v3}, $item->getPlaybackQueueId()J
            move-result-wide v0
            invoke-interface {v3}, $item->getItem()$media
            move-result-object v3
            if-eqz v3, :report
            invoke-interface {v3}, $media->getPlaybackStoreId()Ljava/lang/String;
            move-result-object v4
            invoke-interface {v3}, $media->getAudioTraits()I
            move-result v2
            :report
            invoke-static {v0, v1, v2, v4}, $SPATIAL->onCurrentItem(JILjava/lang/String;)V
            return-void
        """,
    )
    val currentItem = player.methods.single {
        it.name == "getCurrentItem" && it.parameterTypes.isEmpty() && it.returnType == item
    }
    val currentItemField = currentItem.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .single { it.definingClass == player.type && it.type == item }
    // A selection can set the current item before Exo opens its playback window.
    var currentItemWrites = 0
    player.methods.filter { it.name != "<init>" && it.implementation != null }.forEach { method ->
        val instructions = method.instructions
        for (index in instructions.indices.reversed()) {
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.IPUT_OBJECT ||
                (instruction as ReferenceInstruction).reference != currentItemField) continue
            val owner = (instruction as TwoRegisterInstruction).registerB
            method.addInstruction(index + 1, "invoke-direct/range {v$owner .. v$owner}, $EXO_PLAYER->voidhackReportCurrentItem()V")
            currentItemWrites++
        }
    }
    check(currentItemWrites > 0) { "Could not locate playback queue item updates in ExoMediaPlayer." }
    val formatChanged = player.methods.single { it.name == "sendAudioFormatChangeEvent" &&
        it.parameterTypes == listOf("Ljava/lang/Object;", EXO_FORMAT) }
    val getGroup = SelectMusicTracks.classDef.methods.single { it.name == "isBinaural" }.instructions
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .single { it.name == "getAudioGroupIdFromFormat" && it.parameterTypes == listOf(EXO_FORMAT) }
    formatChanged.addInstructionsWithLabels(0, """
        if-eqz p2, :native
        invoke-static/range {p2 .. p2}, $getGroup
        move-result-object v0
        invoke-static {p1, v0}, $SPATIAL->onPlayingGroup(Ljava/lang/Object;Ljava/lang/String;)V
    """, ExternalLabel("native", formatChanged.getInstruction(0)))
}
