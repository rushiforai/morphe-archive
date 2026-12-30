package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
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
private const val READ_MODE = "$SWITCH->mode()I"
// Mode dùng để ép chất lượng: trả về mặc định khi đang dùng dữ liệu di động.
private const val FORMAT = "Lcom/google/android/exoplayer2/Format;"
private const val QUALITY_MODE = "$SWITCH->qualityMode()I"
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
    parameters = listOf(
        "Lcom/google/android/exoplayer2/source/TrackGroupArray;",
        "[[I",
        "Lcom/google/android/exoplayer2/trackselection/DefaultTrackSelector\$Parameters;",
        "Lcom/google/android/exoplayer2/source/MediaSource\$MediaPeriodId;",
    ),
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
val playbackQualitySwitchPatch = bytecodePatch(
    name = "Playback quality switch",
    description = "Choose Dolby Atmos, Apple’s binaural mix or the highest available stereo quality in the Now Playing Audio Quality sheet. Streams an alternate format when needed and keeps downloads available offline.",
    default = false,
) {
    dependsOn(recordApplied("Playback quality switch"))
    category("Audio & Playback")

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
            invoke-static {}, $QUALITY_MODE
            move-result v0
            if-eqz v0, :native
            sget-object v0, $AUDIO_QUALITY->HIGH_RES_LOSSLESS:$AUDIO_QUALITY
            return-object v0
        """)
        val isLosslessEnabled = playerContext.methods.single {
            it.name == "isLosslessEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        isLosslessEnabled.prefixWithDefault("""
            invoke-static {}, $QUALITY_MODE
            move-result v0
            if-eqz v0, :native
            invoke-virtual/range {p0 .. p0}, $BASE_CONTEXT->isEnhancedAudioEnabled()Z
            move-result v0
            return v0
        """)

        // Giảm mẫu: predicate chọn luồng ALAC bỏ qua các luồng vượt khả năng của thiết bị đầu ra.
        val losslessFilter = mutableClassDefBy(TRACK_SELECTOR).methods.single {
            it.name == "lambda\$getLosslessAdaptiveVariants\$3" && it.parameterTypes == listOf("Z", FORMAT)
        }
        losslessFilter.addInstructionsWithLabels(
            0,
            """
                iget v0, p1, $FORMAT->sampleRate:I
                invoke-static {v0}, $SWITCH->exceedsOutput(I)Z
                move-result v0
                if-eqz v0, :native
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("native", losslessFilter.getInstruction(0)),
        )

        installDownloadFallback()
        pinHighestQuality()

        val exoClass = ExoPreparePlayer.classDef
        val preparedMode = ImmutableField(
            EXO_PLAYER, "voidhackPreparedQualityMode", "I", AccessFlags.PRIVATE.value, null, null, null,
        ).toMutable()
        exoClass.instanceFields.add(preparedMode)
        ExoPreparePlayer.method.addInstructions(
            0,
            """
                invoke-static {}, $READ_MODE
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
                invoke-static {}, $READ_MODE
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
        val readyCallback = stateChanged.instructions.lastIndex
        check(stateChanged.instructions[readyCallback].opcode == Opcode.RETURN_VOID)
        stateChanged.addInstruction(readyCallback, "invoke-direct/range {p0 .. p0}, $APPLY_MODE")
    }
}

@Suppress("unused")
val binauralPlaybackPatch = bytecodePatch(
    name = "Binaural playback",
    description = "Adds the Now Playing quality switch and automatic binaural streaming for headphones and optional speakers on Android 13 or later.",
    default = false,
) {
    dependsOn(recordApplied("Binaural playback"))
    category("Audio & Playback")

    dependsOn(playbackQualitySwitchPatch, appleMusicSettingsPatch)
    compatibleWith(appleMusicCompatibility)
    execute {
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
        registers = 6,
        accessFlags = AccessFlags.PRIVATE.value,
        body = """
            iget v0, p0, $downloadMode
            if-nez v0, :native
            invoke-static {}, $READ_MODE
            move-result v0
            if-eqz v0, :native
            const/4 v0, 0x7
            if-ne p3, v0, :native
            iget-object v0, p0, $BASE_REQUEST->playerContext:$PLAYER_CONTEXT
            invoke-interface {v0}, $PLAYER_CONTEXT->canMakeNetworkRequestWithCurrentConditions()Z
            move-result v0
            if-eqz v0, :native
            invoke-interface {p1}, $MEDIA_ITEM->getDownloadMediaAssetType()I
            move-result v0
            if-eqz v0, :native
            invoke-interface {p1}, $MEDIA_ITEM->getDownloadMediaAssetVariant()I
            move-result v0
            invoke-static {v0}, $SWITCH->shouldStreamInstead(I)Z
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
            invoke-static {}, $QUALITY_MODE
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
