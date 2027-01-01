package app.voidhack.patches.applemusic.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicQualityExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

private const val SWITCH = "Lapp/voidhack/extension/applemusic/quality/PlaybackQualitySwitch;"
private const val MODEL = "Lcom/apple/android/music/playback/model/"
private const val ATMOS_STATE = "${MODEL}DolbyAtmosState;"
private const val AUDIO_QUALITY = "${MODEL}AudioQuality;"
private const val MEDIA_ITEM = "${MODEL}PlayerMediaItem;"
private const val ASSET_INFO = "${MODEL}MediaAssetInfo;"
private const val PLAYBACK_PREFERENCES =
    "Lcom/apple/android/music/playback/preferences/MediaPlaybackPreferences;"
private const val DEVICE_CAPABILITIES = "Lcom/apple/android/music/util/AudioDeviceCapabilities;"
private const val BASE_CONTEXT = "Lcom/apple/android/music/playback/player/BaseMediaPlayerContext;"
private const val PLAYER_CONTEXT = "Lcom/apple/android/music/playback/player/MediaPlayerContext;"
private const val TRACK_SELECTOR = "Lcom/apple/android/music/playback/player/PlayerTrackSelector;"
private const val ASSET_REQUEST = "Lcom/apple/android/music/playback/player/mediasource/LeaseAssetRequest;"
private const val BASE_REQUEST = "Lcom/apple/android/music/playback/player/mediasource/BaseAssetRequest;"
private const val EXO = "Lcom/google/android/exoplayer2/ExoPlayer;"
private const val EXO_PLAYER_API = "Lcom/google/android/exoplayer2/Player;"
private const val QUEUE = "Lcom/apple/android/music/playback/queue/PlaybackQueueManager;"
private const val QUEUE_UPDATE = "Lcom/apple/android/music/playback/queue/PlaybackQueueUpdate;"
private const val FORMAT = "Lcom/google/android/exoplayer2/Format;"
private const val ASSET_PERIOD = "Lcom/apple/android/music/playback/player/mediasource/PlaybackAssetMediaPeriod;"
private const val PERIOD_ID = "Lcom/google/android/exoplayer2/source/MediaSource\$MediaPeriodId;"
private const val GROUP = "Lcom/google/android/exoplayer2/source/TrackGroup;"
private const val GROUPS = "Lcom/google/android/exoplayer2/source/TrackGroupArray;"
private const val DEFAULT_SELECTOR = "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector;"
private const val PARAMS = "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector\$Parameters;"
private const val SCORE = "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector\$AudioTrackScore;"
private const val TRACK_FILTER = "Lapp/voidhack/extension/applemusic/quality/PlaybackQualityPolicy\$TrackFilter;"
private const val READ_CONFIGURATION = "$SWITCH->configuration()I"
private const val READ_MODE = "$SWITCH->mode()I"
private const val APPLY_MODE = "$EXO_PLAYER->voidhackApplyQualityModeIfNeeded()Z"
private const val MODE_BEST_QUALITY = 1
private const val MODE_ATMOS = 2

private object QualityAppOnCreate : Fingerprint(
    definingClass = APPLE_MUSIC_APP,
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

private object NativeAtmosAvailable : Fingerprint(
    definingClass = SWITCH,
    name = "isDolbyAtmosAvailable",
    parameters = emptyList(),
    returnType = "Z",
)

private object NotifyQualityChange : Fingerprint(
    definingClass = SWITCH,
    name = "notifyAudioQualityChanged",
    parameters = emptyList(),
    returnType = "V",
)

private object PreferencesQualityListener : Fingerprint(
    definingClass = PLAYBACK_PREFERENCES,
    name = "onSharedPreferenceChanged",
    parameters = listOf("Landroid/content/SharedPreferences;", "Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("key_wifi_audio_quality"),
)

private object SubscriptionAsset : Fingerprint(
    definingClass = ASSET_REQUEST,
    name = "requestAsset",
    parameters = emptyList(),
    returnType = ASSET_INFO,
)

private object SelectAudioTrack : Fingerprint(
    definingClass = TRACK_SELECTOR,
    name = "selectAudioTrackWithSettings",
    parameters = listOf(GROUPS, "[[I", PARAMS, PERIOD_ID),
    returnType = "Landroid/util/Pair;",
)

private object ExoPreparePlayer : Fingerprint(
    definingClass = EXO_PLAYER,
    name = "preparePlayer",
    parameters = emptyList(),
    returnType = "V",
)

private object ExoQueueUpdated : Fingerprint(
    definingClass = EXO_PLAYER,
    name = "onPlaybackQueueUpdated",
    parameters = listOf(QUEUE, QUEUE_UPDATE),
    returnType = "V",
)

private object ExoPlayerStateChanged : Fingerprint(
    definingClass = EXO_PLAYER,
    name = "onPlayerStateChanged",
    parameters = listOf("Z", "I"),
    returnType = "V",
)

@Suppress("unused")
val playbackQualitySwitchPatch = appleMusicBytecodePatch(
    name = "Playback quality switch",
    description = "Choose Dolby Atmos, Apple’s binaural mix or the highest available stereo quality in the Now Playing Audio Quality sheet. Streams an alternate format when needed and keeps downloads available offline.",
    default = false,
) {
    category("Audio & Playback")
    dependsOn(appleMusicQualityExtension)

    dependsOn(binauralStreamsPatch)
    compatibleWith(appleMusicCompatibility)

    execute {
        enableAudioQualityFeature("playbackQualitySwitch")

        NativeAtmosAvailable.method.addInstructions(
            0,
            """
                invoke-static {}, $DEVICE_CAPABILITIES->isDolbyAtmosAvailable()Z
                move-result v0
                return v0
            """,
        )
        val appOnCreate = QualityAppOnCreate.method
        val superCall = appOnCreate.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        check(superCall >= 0)
        appOnCreate.addInstruction(
            superCall + 1,
            "invoke-static/range {p0 .. p0}, $SWITCH->initialize(Landroid/content/Context;)V",
        )

        val notify = NotifyQualityChange.method
        val qualityListener = PreferencesQualityListener.method
        val controller = NotifyQualityChange.classDef
        val stereoVariant = controller.methods.single { it.name == "stereoVariant" }
        check(controller.methods.remove(stereoVariant))
        controller.addQualityHelperMethod(
            name = stereoVariant.name,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "I",
            registers = 2,
            accessFlags = stereoVariant.accessFlags,
            body = """
                check-cast p0, $PLAYER_CONTEXT
                const/4 v0, 0x0
                invoke-interface {p0, v0}, $PLAYER_CONTEXT->getPreferredVariant(Z)I
                move-result v0
                return v0
            """,
        )
        check(controller.methods.remove(notify))
        controller.addQualityHelperMethod(
            name = notify.name,
            parameters = emptyList(),
            returnType = "V",
            registers = 3,
            accessFlags = notify.accessFlags,
            body = """
                invoke-static {}, $PLAYBACK_PREFERENCES->getInstance()$PLAYBACK_PREFERENCES
                move-result-object v0
                const/4 v1, 0x0
                const-string v2, "key_wifi_audio_quality"
                invoke-virtual {v0, v1, v2}, $qualityListener
                return-void
            """,
        )

        val playerContext = mutableClassDefBy(BASE_CONTEXT)
        playerContext.addQualityHelperMethod(
            name = "voidhackGetPlaybackAtmosState",
            parameters = listOf(PLAYBACK_PREFERENCES),
            returnType = ATMOS_STATE,
            registers = 3,
            accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            body = """
                invoke-static {}, $READ_MODE
                move-result v0
                if-eqz v0, :native
                const/4 v1, $MODE_ATMOS
                if-ne v0, v1, :stereo
                sget-object v0, $ATMOS_STATE->ALWAYS_ON:$ATMOS_STATE
                return-object v0
                :stereo
                sget-object v0, $ATMOS_STATE->OFF:$ATMOS_STATE
                return-object v0
                :native
                invoke-virtual {p0}, $PLAYBACK_PREFERENCES->getDolbyAtmosState()$ATMOS_STATE
                move-result-object v0
                return-object v0
            """,
        )
        listOf("getDolbyAtmosState", "getHlsVariant", "getPreferredVariant").forEach { name ->
            val method = playerContext.methods.single {
                it.name == name && if (name == "getDolbyAtmosState") {
                    it.parameterTypes.isEmpty() && it.returnType == ATMOS_STATE
                } else {
                    it.parameterTypes == listOf("Z") && it.returnType == "I"
                }
            }
            val index = method.callIndex(PLAYBACK_PREFERENCES, "getDolbyAtmosState", emptyList(), ATMOS_STATE)
            val register = (method.instructions[index] as FiveRegisterInstruction).registerC
            method.replaceInstruction(
                index,
                "invoke-static/range {v$register .. v$register}, " +
                    "$BASE_CONTEXT->voidhackGetPlaybackAtmosState($PLAYBACK_PREFERENCES)$ATMOS_STATE",
            )
        }
        val getQuality = playerContext.methods.single {
            it.name == "getAudioQualitySetting" && it.parameterTypes.isEmpty() && it.returnType == AUDIO_QUALITY
        }
        getQuality.prefixWithDefault("""
            invoke-static {}, $SWITCH->overrideAppQuality()Z
            move-result v0
            if-eqz v0, :native
            sget-object v0, $AUDIO_QUALITY->HIGH_RES_LOSSLESS:$AUDIO_QUALITY
            return-object v0
        """)
        val isLosslessEnabled = playerContext.methods.single {
            it.name == "isLosslessEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        isLosslessEnabled.prefixWithDefault("""
            invoke-static {}, $SWITCH->overrideAppQuality()Z
            move-result v0
            if-eqz v0, :native
            invoke-virtual/range {p0 .. p0}, $BASE_CONTEXT->isEnhancedAudioEnabled()Z
            move-result v0
            return v0
        """)

        installDownloadFallback()
        filterStreamingTracks()
        pinHighestQuality()

        val exoClass = ExoPreparePlayer.classDef
        val preparedMode = ImmutableField(
            EXO_PLAYER, "voidhackPreparedQualityMode", "I", AccessFlags.PRIVATE.value, null, null, null,
        ).toMutable()
        exoClass.instanceFields.add(preparedMode)
        ExoPreparePlayer.method.addInstructions(
            0,
            """
                invoke-static {}, $READ_CONFIGURATION
                move-result v0
                move-object/from16 v1, p0
                iput v0, v1, $preparedMode
            """,
        )

        val queueUpdate = ExoQueueUpdated.method
        val invalidateIndex = queueUpdate.instructions.indices.single { index ->
            val reference = (queueUpdate.instructions[index] as? ReferenceInstruction)
                ?.reference as? MethodReference
            reference?.name == "invalidateMediaPeriodQueue" &&
                reference.definingClass in listOf(EXO, EXO_PLAYER_API) &&
                reference.parameterTypes.isEmpty() && reference.returnType == "V"
        }
        val nativeInvalidate = (queueUpdate.instructions[invalidateIndex] as ReferenceInstruction).reference

        // The native invalidation keeps the prepared playing period, so changing modes needs a new source.
        exoClass.addQualityHelperMethod(
            name = "voidhackApplyQualityModeIfNeeded",
            parameters = emptyList(),
            returnType = "Z",
            registers = 6,
            accessFlags = AccessFlags.PRIVATE.value,
            body = """
                iget v0, p0, $preparedMode
                invoke-static {}, $READ_CONFIGURATION
                move-result v1
                if-eq v0, v1, :unchanged
                iget v0, p0, $EXO_PLAYER->playbackState:I
                const/4 v1, 0x3
                if-ne v0, v1, :unchanged
                invoke-virtual {p0}, $EXO_PLAYER->canSeek()Z
                move-result v0
                if-eqz v0, :unchanged
                invoke-virtual {p0}, $EXO_PLAYER->getCurrentPosition()J
                move-result-wide v0
                const-wide/16 v2, 0x0
                cmp-long v4, v0, v2
                if-ltz v4, :unchanged
                iput-wide v0, p0, $EXO_PLAYER->pendingSeekPosition:J
                iget-object v2, p0, $EXO_PLAYER->player:$EXO
                invoke-interface {v2}, $EXO_PLAYER_API->getPlayWhenReady()Z
                move-result v0
                iput-boolean v0, p0, $EXO_PLAYER->playWhenQueuePrepared:Z
                invoke-direct {p0}, $EXO_PLAYER->preparePlayer()V
                const/4 v0, 0x1
                return v0
                :unchanged
                const/4 v0, 0x0
                return v0
            """,
        )
        exoClass.addQualityHelperMethod(
            name = "voidhackRefreshPlaybackQuality",
            parameters = emptyList(),
            returnType = "V",
            registers = 2,
            accessFlags = AccessFlags.PRIVATE.value,
            body = """
                invoke-direct {p0}, $APPLY_MODE
                move-result v0
                if-eqz v0, :invalidate
                return-void
                :invalidate
                iget-object v0, p0, $EXO_PLAYER->player:$EXO
                invoke-interface {v0}, $nativeInvalidate
                return-void
            """,
        )
        queueUpdate.replaceInstruction(
            invalidateIndex,
            "invoke-direct/range {p0 .. p0}, $EXO_PLAYER->voidhackRefreshPlaybackQuality()V",
        )

        // A change made while the player was preparing is retried once it reaches STATE_READY.
        val stateChanged = ExoPlayerStateChanged.method
        stateChanged.addInstruction(0, "invoke-static/range {p2 .. p2}, $SWITCH->onPlaybackState(I)V")
        val readyCallback = stateChanged.instructions.lastIndex
        check(stateChanged.instructions[readyCallback].opcode == Opcode.RETURN_VOID)
        stateChanged.addInstruction(readyCallback, "invoke-direct/range {p0 .. p0}, $APPLY_MODE")
    }
}

@Suppress("unused")
val binauralPlaybackPatch = appleMusicBytecodePatch(
    name = "Binaural playback",
    description = "Adds the Now Playing quality switch and automatic binaural streaming for headphones and optional speakers on Android 13 or later.",
    default = false,
) {
    category("Audio & Playback")
    dependsOn(appleMusicQualityExtension)

    dependsOn(playbackQualitySwitchPatch)
    compatibleWith(appleMusicCompatibility)
    execute {
        enableSettingsEntry("binaural")
        enableAudioQualityFeature("automaticBinaural")
    }
}

private fun MutableMethod.prefixWithDefault(body: String) {
    check(implementation!!.registerCount > parameterTypes.size + 1)
    addInstructionsWithLabels(0, body, ExternalLabel("native", getInstruction(0)))
}

private fun MutableMethod.callIndex(
    owner: String,
    name: String,
    parameters: List<String>,
    returnType: String,
) = instructions.indices.single { index ->
    val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
    call?.definingClass == owner && call.name == name &&
        call.parameterTypes == parameters && call.returnType == returnType
}

private fun BytecodePatchContext.installDownloadFallback() {
    val request = SubscriptionAsset.method
    val requestClass = SubscriptionAsset.classDef
    val downloadLookup = request.instructions.indices.single { index ->
        val call = (request.instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.name == "assetInfoFromDownload" && call.definingClass in listOf(ASSET_REQUEST, BASE_REQUEST) &&
            call.parameterTypes == listOf(MEDIA_ITEM, "I", "I") && call.returnType == ASSET_INFO
    }
    val nativeLookup = (request.instructions[downloadLookup] as ReferenceInstruction).reference
    val downloadMode = ImmutableField(
        ASSET_REQUEST, "voidhackDownloadLookupState", "I", AccessFlags.PRIVATE.value, null, null, null,
    ).toMutable()
    requestClass.instanceFields.add(downloadMode)

    requestClass.addQualityHelperMethod(
        name = "voidhackFindDownloadedAudio",
        parameters = listOf(MEDIA_ITEM, "I", "I"),
        returnType = ASSET_INFO,
        registers = 7,
        accessFlags = AccessFlags.PRIVATE.value,
        body = """
            iget v0, p0, $downloadMode
            if-nez v0, :native
            invoke-static {}, $READ_MODE
            move-result v0
            if-eqz v0, :native
            const/4 v0, 0x7
            if-eq p3, v0, :check_download
            # Native AAC playback can request a non-HLS asset for a downloaded spatial song.
            invoke-static {}, $SWITCH->respectAppCap()Z
            move-result v0
            if-eqz v0, :native
            invoke-interface {p1}, $MEDIA_ITEM->getType()I
            move-result v0
            const/4 v1, 0x1
            if-ne v0, v1, :native
            :check_download
            iget-object v1, p0, $BASE_REQUEST->playerContext:$PLAYER_CONTEXT
            invoke-interface {v1}, $PLAYER_CONTEXT->canMakeNetworkRequestWithCurrentConditions()Z
            move-result v0
            if-eqz v0, :native
            invoke-interface {p1}, $MEDIA_ITEM->getDownloadMediaAssetType()I
            move-result v0
            if-eqz v0, :native
            # Type 1 is progressive AAC and has no HLS variant metadata.
            const/4 v2, 0x1
            if-ne v0, v2, :hls
            invoke-static {}, $SWITCH->respectAppCap()Z
            move-result v2
            if-nez v2, :decide
            :hls
            invoke-interface {p1}, $MEDIA_ITEM->getDownloadMediaAssetVariant()I
            move-result v0
            :decide
            invoke-static {v0, v1}, $SWITCH->shouldStreamInstead(ILjava/lang/Object;)Z
            move-result v0
            if-eqz v0, :native
            const/4 v0, 0x1
            iput v0, p0, $downloadMode
            const/4 v0, 0x0
            return-object v0
            :native
            invoke-virtual {p0, p1, p2, p3}, $nativeLookup
            move-result-object v0
            return-object v0
        """,
    )
    val registers = request.instructions[downloadLookup] as FiveRegisterInstruction
    val args = listOf(registers.registerC, registers.registerD, registers.registerE, registers.registerF)
        .joinToString(", ") { "v$it" }
    request.replaceInstruction(
        downloadLookup,
        "invoke-direct {$args}, $ASSET_REQUEST->voidhackFindDownloadedAudio(${MEDIA_ITEM}II)$ASSET_INFO",
    )
    request.name = "voidhackRequestSubscriptionAsset"
    requestClass.addQualityHelperMethod(
        name = "requestAsset",
        parameters = emptyList(),
        returnType = ASSET_INFO,
        registers = 3,
        accessFlags = request.accessFlags,
        body = """
            const/4 v0, 0x0
            iput v0, p0, $downloadMode
            :try_stream
            invoke-virtual {p0}, $request
            move-result-object v0
            :end_stream
            return-object v0
            .catch ${MODEL}NetworkConnectionDeniedException; {:try_stream .. :end_stream} :fallback
            .catch ${MODEL}MediaAssetNotFoundException; {:try_stream .. :end_stream} :fallback
            :fallback
            move-exception v0
            iget v1, p0, $downloadMode
            if-eqz v1, :rethrow
            const/4 v1, 0x2
            iput v1, p0, $downloadMode
            invoke-virtual {p0}, $request
            move-result-object v0
            return-object v0
            :rethrow
            throw v0
        """,
    )
}

private fun BytecodePatchContext.filterStreamingTracks() {
    val selector = SelectAudioTrack.classDef
    val select = SelectAudioTrack.method
    val period = mutableClassDefBy(ASSET_PERIOD)

    // Record the resolved asset keyed by MediaPeriodId value equality so MediaPeriodQueue
    // ID replacements during prefetch retain the downloaded vs streamed state.
    val create = period.methods.single {
        it.name == "createPeriodUpstream" && it.parameterTypes == listOf(ASSET_INFO) && it.returnType == "V"
    }
    val periodId = period.fields.single { it.name == "id" && it.type == PERIOD_ID }
    val type = create.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .first { it.definingClass == ASSET_INFO && it.name == "getType" && it.parameterTypes.isEmpty() }
    val assetType = mutableClassDefBy(type.returnType).fields.single { it.name == "DOWNLOADED" }
    check(create.implementation!!.registerCount >= 4)
    create.addInstructionsWithLabels(0, """
        invoke-virtual/range {p1 .. p1}, $type
        move-result-object v0
        sget-object v1, $assetType
        if-ne v0, v1, :stream
        const/4 v0, 1
        goto :record
        :stream
        const/4 v0, 0
        :record
        move-object/from16 v1, p0
        iget-object v1, v1, $periodId
        invoke-static {v1, v0}, $SWITCH->recordPeriodSource(Ljava/lang/Object;Z)V
    """)

    // getCurrentItem overwrites p4. Save the actual source before that call, not the queue metadata.
    val current = select.callIndex(TRACK_SELECTOR, "getCurrentItem", listOf(PERIOD_ID), MEDIA_ITEM)
    val lookup = select.callIndex(MEDIA_ITEM, "getDownloadMediaAssetType", emptyList(), "I")
    val result = select.getInstruction(lookup + 1)
    check(result.opcode == Opcode.MOVE_RESULT && select.implementation!!.registerCount == 14)
    val metadata = (result as OneRegisterInstruction).registerA
    check(select.instructions.subList(current, lookup + 2).none {
        it is OneRegisterInstruction && it.registerA == 8
    })
    select.addInstructions(lookup + 2, """
        invoke-static {v$metadata, v8}, $SWITCH->selectedDownloadType(IZ)I
        move-result v$metadata
    """)
    select.addInstructions(current, """
        invoke-static/range {p4 .. p4}, $SWITCH->isDownloadedPeriod(Ljava/lang/Object;)Z
        move-result v8
    """)

    val entry = selector.methods.single {
        it.name == "selectAudioTrack" && it.returnType == "Landroid/util/Pair;" &&
            it.parameterTypes == listOf(GROUPS, "[[I", "I", PARAMS, "Z", PERIOD_ID)
    }
    check(entry.callIndex(TRACK_SELECTOR, select.name, select.parameterTypes.map { it.toString() }, select.returnType) == 0)
    entry.callIndex(DEFAULT_SELECTOR, entry.name, entry.parameterTypes.map { it.toString() }, entry.returnType)

    // Filter a private support matrix before both the Apple selector and its super fallback.
    // Only count candidates that pass the same renderer and audio constraints as the fallback.
    selector.addQualityHelperMethod(
        "voidhackFilterTracks", listOf(GROUPS, "[[I", PARAMS, PERIOD_ID), "[[I", 16, AccessFlags.PRIVATE.value,
        """
            iget-object v0, p0, $TRACK_SELECTOR->playerContext:$PLAYER_CONTEXT
            invoke-static/range {p4 .. p4}, $SWITCH->isDownloadedPeriod(Ljava/lang/Object;)Z
            move-result v1
            invoke-static {v0, v1, p2}, $SWITCH->trackFilter(Ljava/lang/Object;Z[[I)$TRACK_FILTER
            move-result-object v0
            if-nez v0, :filter
            return-object p2
            :filter
            const/4 v1, 0
            :group
            iget v7, p1, $GROUPS->length:I
            if-ge v1, v7, :done
            invoke-virtual {p1, v1}, $GROUPS->get(I)$GROUP
            move-result-object v7
            aget-object v8, p2, v1
            const/4 v2, 0
            :track
            iget v9, v7, $GROUP->length:I
            if-ge v2, v9, :next_group
            aget v9, v8, v2
            iget-boolean v10, p3, $PARAMS->exceedRendererCapabilitiesIfNecessary:Z
            invoke-static {v9, v10}, $DEFAULT_SELECTOR->isSupported(IZ)Z
            move-result v10
            if-eqz v10, :next
            invoke-virtual {v7, v2}, $GROUP->getFormat(I)$FORMAT
            move-result-object v10
            iget-boolean v3, p3, $PARAMS->exceedAudioConstraintsIfNecessary:Z
            if-nez v3, :consider
            new-instance v3, $SCORE
            invoke-direct {v3, v10, p3, v9}, $SCORE-><init>($FORMAT${PARAMS}I)V
            iget-boolean v3, v3, $SCORE->isWithinConstraints:Z
            if-eqz v3, :next
            :consider
            invoke-static {v10}, $TRACK_SELECTOR->isAlac($FORMAT)Z
            move-result v3
            invoke-static {v10}, $TRACK_SELECTOR->isAac($FORMAT)Z
            move-result v4
            iget v5, v10, $FORMAT->sampleRate:I
            iget v6, v10, $FORMAT->bitrate:I
            invoke-virtual/range {v0 .. v6}, $TRACK_FILTER->consider(IIZZII)V
            :next
            add-int/lit8 v2, v2, 1
            goto :track
            :next_group
            add-int/lit8 v1, v1, 1
            goto :group
            :done
            invoke-virtual {v0}, $TRACK_FILTER->result()[[I
            move-result-object v0
            return-object v0
        """,
    )
    entry.addInstructions(0, """
        invoke-direct {p0, p1, p2, p4, p6}, $TRACK_SELECTOR->voidhackFilterTracks(${GROUPS}[[I$PARAMS$PERIOD_ID)[[I
        move-result-object p2
    """)

    // Apple's selectVariants calls isSupported but discards its result. Skip only masked entries.
    val variants = selector.methods.single {
        it.name == "selectVariants" && it.parameterTypes == listOf(
            GROUP, "[I", PARAMS, "Lcom/google/android/exoplayer2/util/Predicate;",
        )
    }
    val supported = variants.callIndex(DEFAULT_SELECTOR, "isSupported", listOf("I", "Z"), "Z")
    val support = (variants.instructions[supported] as FiveRegisterInstruction).registerC
    val next = variants.instructions.single { it.opcode == Opcode.ADD_INT_LIT8 }
    variants.addInstructionsWithLabels(supported, "if-ltz v$support, :next", ExternalLabel("next", next))
}

private fun BytecodePatchContext.pinHighestQuality() {
    val selector = SelectAudioTrack.classDef
    val select = SelectAudioTrack.method
    val index = select.callIndex(PLAYER_CONTEXT, "isBitStreamSwitchingEnabled", emptyList(), "Z")
    val register = (select.instructions[index] as FiveRegisterInstruction).registerC
    selector.addQualityHelperMethod(
        name = "voidhackAllowAdaptiveQuality",
        parameters = listOf(PLAYER_CONTEXT),
        returnType = "Z",
        registers = 3,
        accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        body = """
            invoke-static {}, $READ_MODE
            move-result v0
            const/4 v1, $MODE_BEST_QUALITY
            if-ne v0, v1, :native
            const/4 v0, 0x0
            return v0
            :native
            invoke-interface {p0}, $PLAYER_CONTEXT->isBitStreamSwitchingEnabled()Z
            move-result v0
            return v0
        """,
    )
    select.replaceInstruction(
        index,
        "invoke-static/range {v$register .. v$register}, $TRACK_SELECTOR->voidhackAllowAdaptiveQuality($PLAYER_CONTEXT)Z",
    )
}
